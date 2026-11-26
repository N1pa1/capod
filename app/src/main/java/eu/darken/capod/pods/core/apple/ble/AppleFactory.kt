package eu.darken.capod.pods.core.apple.ble

import eu.darken.capod.common.bluetooth.BleScanResult
import eu.darken.capod.common.bluetooth.logSummary
import eu.darken.capod.common.bluetooth.redactedForLogs
import eu.darken.capod.common.debug.logTag
import eu.darken.capod.pods.core.apple.ble.devices.ApplePods
import eu.darken.capod.pods.core.apple.ble.devices.ApplePodsFactory
import eu.darken.capod.pods.core.apple.PodModel
import eu.darken.capod.pods.core.apple.ble.devices.misc.UnknownAppleSnapshotBle
import eu.darken.capod.pods.core.apple.ble.protocol.ContinuityProtocol
import eu.darken.capod.pods.core.apple.ble.protocol.ProximityMessage
import eu.darken.capod.pods.core.apple.ble.protocol.ProximityPairing
import eu.darken.capod.pods.core.apple.ble.protocol.ProximityPayload
import eu.darken.capod.pods.core.apple.ble.protocol.RPAChecker
import eu.darken.capod.profiles.core.AppleDeviceProfile
import eu.darken.capod.profiles.core.DeviceProfilesRepo
import eu.darken.capod.profiles.core.currentProfiles
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppleFactory @Inject constructor(
    private val continuityProtocolDecoder: ContinuityProtocol.Decoder,
    private val proximityPairingDecoder: ProximityPairing.Decoder,
    private val proximityMessageDecrypter: ProximityMessage.Decrypter,
    private val podFactories: @JvmSuppressWildcards Set<ApplePodsFactory>,
    private val unknownAppleFactory: UnknownAppleSnapshotBle.Factory,
    private val rpaChecker: RPAChecker,
    private val profilesRepo: DeviceProfilesRepo,
) {

    private val lock = Mutex()

    private fun getMessage(scanResult: BleScanResult): ProximityMessage? {
        val messages = try {
            continuityProtocolDecoder.decode(scanResult)
        } catch (e: Exception) {
            return null
        }
        if (messages.isEmpty()) {
            return null
        }

        if (messages.size > 1) {
        }

        val proximityMessage = proximityPairingDecoder.decode(messages.first())
        if (proximityMessage == null) {
            return null
        }

        return proximityMessage
    }

    suspend fun create(scanResult: BleScanResult): BlePodSnapshot? = lock.withLock {
        val proximityMessage = getMessage(scanResult) ?: return@withLock null
        val factory = podFactories.firstOrNull { it.isResponsible(proximityMessage) } ?: unknownAppleFactory

        val profiles = profilesRepo.currentProfiles().filterIsInstance<AppleDeviceProfile>()
        val irkMatch = profiles.firstNotNullOfOrNull { candidate ->
            val identityKey = candidate.identityKey ?: return@firstNotNullOfOrNull null
            rpaChecker.resolve(scanResult.address, identityKey)?.let { candidate to it }
        }
        var profile = irkMatch?.first
        val irkOrder = irkMatch?.second

        val isIrkMatch = profile != null
        if (isIrkMatch) {
        }

        var payload = ProximityPayload(
            public = ProximityPayload.Public(
                proximityMessage.data.take(9).toUByteArray()
            ),
            private = null,
        )

        if (profile != null && profile.encryptionKey != null) {
            payload = payload.copy(
                private = run {
                    if (proximityMessage.data.size != ProximityPairing.PAIRING_MESSAGE_LENGTH) return@run null
                    val encKey = profile.encryptionKey
                    val encrypted = proximityMessage.data.takeLast(16).toUByteArray().toByteArray()
                    proximityMessageDecrypter.decrypt(encrypted, encKey)?.let {
                        ProximityPayload.Private(data = it)
                    }
                },
            )
        }

        if (profile == null) {
            val tempDevice = factory.create(
                scanResult = scanResult,
                payload = payload,
                meta = ApplePods.AppleMeta(),
            )
            profile = profiles
                .filter { it.identityKey == null }
                .filter { it.model == PodModel.UNKNOWN || it.model == tempDevice.model }
                .firstOrNull { it.minimumSignalQuality <= tempDevice.signalQuality }

            if (profile == null) {
                val legacyCandidate = profiles
                    .filter { it.identityKey != null && (it.model == PodModel.UNKNOWN || it.model == tempDevice.model) }
                    .firstOrNull { it.minimumSignalQuality <= tempDevice.signalQuality }
                if (legacyCandidate != null) {
                }
            }
        }

        val device = factory.create(
            scanResult = scanResult,
            payload = payload,
            meta = ApplePods.AppleMeta(
                isIRKMatch = isIrkMatch,
                profile = profile,
            ),
        )


        device
    }

    companion object {
        private val TAG = logTag("Pod", "Apple", "Factory")
    }
}

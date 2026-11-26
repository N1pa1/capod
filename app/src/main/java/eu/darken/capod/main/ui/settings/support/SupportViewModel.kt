package eu.darken.capod.main.ui.settings.support

import dagger.hilt.android.lifecycle.HiltViewModel
import eu.darken.capod.common.WebpageTool
import eu.darken.capod.common.coroutine.DispatcherProvider
import eu.darken.capod.common.navigation.Nav
import eu.darken.capod.common.uix.ViewModel4
import javax.inject.Inject

@HiltViewModel
class SupportViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val webpageTool: WebpageTool,
) : ViewModel4(dispatcherProvider) {

    fun openUrl(url: String) {
        webpageTool.open(url)
    }

    fun goToTroubleShooter() {
        navTo(Nav.Main.TroubleShooter)
    }

    fun goToContactSupport() {
        navTo(Nav.Settings.ContactSupport)
    }
}

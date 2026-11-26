package eu.darken.capod.common.upgrade.core.billing

import com.android.billingclient.api.Purchase
import eu.darken.capod.common.upgrade.core.billing.client.redacted

data class PurchasedSku(val sku: Sku, val purchase: Purchase) {
    // Purchase.skus is deprecated; redacted() keeps purchase token and order ID out of toString().
    override fun toString(): String = "PurchasedSku(sku=$sku, purchase=${purchase.redacted()})"
}

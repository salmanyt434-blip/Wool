package com.example.monetization

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.data.GameRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BillingConnectionState {
    CONNECTING,
    CONNECTED,
    UNAVAILABLE,
}

data class StoreProduct(
    val productId: String,
    val title: String,
    val description: String,
    val fallbackPrice: String,
    val formattedPrice: String = fallbackPrice,
    val isConsumable: Boolean,
    val coinReward: Int = 0,
    val grantsAdFree: Boolean = false,
    val grantsExtraSlot: Boolean = false,
    val boosterCountEach: Int = 0,
    val badge: String? = null,
    val isLiveFromPlayStore: Boolean = false,
    val productDetails: ProductDetails? = null,
)

class BillingManager(
    context: Context,
    private val repository: GameRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val catalogDefinitions = listOf(
        StoreProduct(
            productId = "remove_ads",
            title = "Remove Interstitial Ads",
            description = "Disable interstitial ads between levels forever + 500 Bonus Coins",
            fallbackPrice = "$2.99",
            isConsumable = false,
            coinReward = 500,
            grantsAdFree = true,
            badge = "POPULAR",
        ),
        StoreProduct(
            productId = "starter_bundle",
            title = "Master Knitter Pack",
            description = "Remove Ads + Permanent +1 Spool Slot + 1,200 Coins + 3x Boosters",
            fallbackPrice = "$4.99",
            isConsumable = false,
            coinReward = 1200,
            grantsAdFree = true,
            grantsExtraSlot = true,
            boosterCountEach = 3,
            badge = "BEST VALUE",
        ),
        StoreProduct(
            productId = "coins_pack_500",
            title = "Pouch of Yarn Coins",
            description = "500 Coins for boosters & instant continues",
            fallbackPrice = "$0.99",
            isConsumable = true,
            coinReward = 500,
        ),
        StoreProduct(
            productId = "coins_pack_1500",
            title = "Basket of Yarn Coins",
            description = "1,500 Coins + 1x Shuffle, Magnet & Clear Slot",
            fallbackPrice = "$2.49",
            isConsumable = true,
            coinReward = 1500,
            boosterCountEach = 1,
            badge = "+25% BONUS",
        ),
        StoreProduct(
            productId = "coins_pack_4000",
            title = "Loom Vault Coins",
            description = "4,000 Coins + 3x Every Booster",
            fallbackPrice = "$5.99",
            isConsumable = true,
            coinReward = 4000,
            boosterCountEach = 3,
            badge = "MEGA",
        ),
    )

    private val _connectionState = MutableStateFlow(BillingConnectionState.CONNECTING)
    val connectionState: StateFlow<BillingConnectionState> = _connectionState.asStateFlow()

    private val _products = MutableStateFlow(catalogDefinitions)
    val products: StateFlow<List<StoreProduct>> = _products.asStateFlow()

    private val _billingEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val billingEvents: SharedFlow<String> = _billingEvents.asSharedFlow()

    private var retryAttempts = 0

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase -> handlePurchase(purchase) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingEvents.tryEmit("Purchase canceled")
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                _billingEvents.tryEmit("Item already owned — restoring entitlement")
                queryActivePurchases()
            }
            else -> {
                Log.w(TAG, "Purchase update error: ${billingResult.responseCode} ${billingResult.debugMessage}")
                _billingEvents.tryEmit("Billing unavailable: ${billingResult.debugMessage.ifBlank { "Play Store required" }}")
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        _connectionState.value = BillingConnectionState.CONNECTING
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        retryAttempts = 0
                        _connectionState.value = BillingConnectionState.CONNECTED
                        queryCatalogAndPurchases()
                    } else {
                        Log.w(TAG, "Billing setup failed: ${billingResult.responseCode} ${billingResult.debugMessage}")
                        _connectionState.value = BillingConnectionState.UNAVAILABLE
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _connectionState.value = BillingConnectionState.CONNECTING
                    scheduleReconnect()
                }
            },
        )
    }

    private fun scheduleReconnect() {
        if (retryAttempts >= 4) {
            _connectionState.value = BillingConnectionState.UNAVAILABLE
            return
        }
        retryAttempts++
        val delayMs = 1500L * retryAttempts
        scope.launch {
            delay(delayMs)
            startConnection()
        }
    }

    fun queryCatalogAndPurchases() {
        if (!billingClient.isReady) return
        val productList = catalogDefinitions.map { item ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(item.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val byId = productDetailsList.associateBy { it.productId }
                _products.value = catalogDefinitions.map { item ->
                    val details = byId[item.productId]
                    val livePrice = details?.oneTimePurchaseOfferDetails?.formattedPrice
                    if (details != null && livePrice != null) {
                        item.copy(
                            title = details.name.ifBlank { item.title },
                            description = details.description.ifBlank { item.description },
                            formattedPrice = livePrice,
                            isLiveFromPlayStore = true,
                            productDetails = details,
                        )
                    } else {
                        item
                    }
                }
            }
        }
        queryActivePurchases()
    }

    fun queryActivePurchases() {
        if (!billingClient.isReady) {
            _billingEvents.tryEmit("Google Play Billing is not connected on this device.")
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchasesList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                if (purchasesList.isEmpty()) {
                    _billingEvents.tryEmit("Checked Google Play: no active purchases found.")
                } else {
                    purchasesList.forEach { handlePurchase(it) }
                }
            }
        }
    }

    fun launchPurchase(activity: Activity, product: StoreProduct) {
        if (!billingClient.isReady) {
            _billingEvents.tryEmit("Google Play Store billing is unavailable on this device/emulator.")
            return
        }
        val details = product.productDetails
        if (details == null) {
            _billingEvents.tryEmit("Product '${product.productId}' is not yet configured in Google Play Console.")
            return
        }
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _billingEvents.tryEmit("Unable to start purchase flow (${result.debugMessage})")
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) {
            if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
                _billingEvents.tryEmit("Purchase is pending confirmation from Google Play.")
            }
            return
        }

        val token = purchase.purchaseToken
        val orderId = purchase.orderId ?: ""

        scope.launch {
            val alreadyProcessed = repository.hasProcessedPurchase(token)
            purchase.products.forEach { productId ->
                val def = catalogDefinitions.firstOrNull { it.productId == productId } ?: return@forEach
                if (!alreadyProcessed) {
                    val quantity = purchase.quantity.coerceAtLeast(1)
                    if (def.coinReward > 0) {
                        repository.addCoins(def.coinReward * quantity)
                    }
                    if (def.boosterCountEach > 0) {
                        val b = def.boosterCountEach * quantity
                        repository.grantBoosterBundle(shuffle = b, magnet = b, clearSlot = b)
                    }
                }
                if (def.grantsAdFree) {
                    repository.setAdFreeUnlocked(true)
                }
                if (def.grantsExtraSlot) {
                    repository.setPermanentExtraSlotUnlocked(true)
                }

                if (def.isConsumable) {
                    val consumeParams = ConsumeParams.newBuilder()
                        .setPurchaseToken(token)
                        .build()
                    billingClient.consumeAsync(consumeParams) { consumeResult, _ ->
                        if (consumeResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            scope.launch {
                                repository.savePurchaseRecord(token, productId, orderId, acknowledged = true)
                            }
                            _billingEvents.tryEmit("Purchased ${def.title}!")
                        }
                    }
                } else {
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(token)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { ackResult ->
                            if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                                scope.launch {
                                    repository.savePurchaseRecord(token, productId, orderId, acknowledged = true)
                                }
                                _billingEvents.tryEmit("Unlocked ${def.title}!")
                            }
                        }
                    } else {
                        repository.savePurchaseRecord(token, productId, orderId, acknowledged = true)
                    }
                }
            }
        }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }

    companion object {
        private const val TAG = "BillingManager"
    }
}

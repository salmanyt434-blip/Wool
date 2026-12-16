package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerWalletState
import com.example.monetization.BillingConnectionState
import com.example.monetization.StoreProduct
import com.example.ui.theme.CardCream
import com.example.ui.theme.CoralYarnPrimary
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.MintPlusGreen
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftWheat
import com.example.ui.theme.SunGoldTertiary
import com.example.ui.theme.TealStitchSecondary
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.YarnBlue
import com.example.ui.theme.YarnOrange
import com.example.ui.theme.YarnPurple

@Composable
fun ShopScreen(
    wallet: PlayerWalletState,
    products: List<StoreProduct>,
    billingState: BillingConnectionState,
    activity: Activity?,
    onPurchaseProduct: (StoreProduct) -> Unit,
    onRestorePurchases: () -> Unit,
    onWatchRewardedCoins: () -> Unit,
    onBuyBoosterBundleWithCoins: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MaterialTheme.colorScheme.background, WarmLinen),
                ),
            ),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.shop_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepCocoa,
                    )
                    Text(
                        text = stringResource(R.string.shop_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardCream,
                    tonalElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "Coins",
                            tint = SunGoldTertiary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = wallet.coins.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepCocoa,
                        )
                    }
                }
            }
        }

        // Google Play Billing Live Connection Banner
        item {
            val statusColor = when (billingState) {
                BillingConnectionState.CONNECTED -> MintPlusGreen
                BillingConnectionState.CONNECTING -> SunGoldTertiary
                BillingConnectionState.UNAVAILABLE -> CoralYarnPrimary
            }
            val statusText = when (billingState) {
                BillingConnectionState.CONNECTED -> stringResource(R.string.billing_status_connected)
                BillingConnectionState.CONNECTING -> stringResource(R.string.billing_status_connecting)
                BillingConnectionState.UNAVAILABLE -> stringResource(R.string.billing_status_unavailable)
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardCream,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .border(1.5.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepCocoa,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onRestorePurchases,
                        modifier = Modifier.testTag("restore_purchases_button"),
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restore")
                    }
                }
            }
        }

        // Rewarded Video Ad for Free Coins
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardCream,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .border(2.dp, MintPlusGreen.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MintPlusGreen),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VideoLibrary,
                                contentDescription = "Rewarded Video",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.watch_ad_reward_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepCocoa,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(R.string.watch_ad_reward_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedCocoa,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onWatchRewardedCoins,
                        colors = ButtonDefaults.buttonColors(containerColor = MintPlusGreen),
                        modifier = Modifier.testTag("shop_watch_ad_button"),
                    ) {
                        Text(stringResource(R.string.watch_ad_cta))
                    }
                }
            }
        }

        // Play Billing In-App Products
        items(products, key = { it.productId }) { product ->
            val isOwnedNonConsumable =
                (product.productId == "remove_ads" && wallet.adFreeUnlocked) ||
                    (product.productId == "starter_bundle" && wallet.adFreeUnlocked && wallet.permanentExtraSlotUnlocked)

            StoreProductCard(
                product = product,
                isOwned = isOwnedNonConsumable,
                canPurchase = activity != null && !isOwnedNonConsumable,
                onPurchase = { onPurchaseProduct(product) },
            )
        }

        // Coin-to-Booster Craft Pack
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardCream,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .border(2.dp, SoftWheat, RoundedCornerShape(22.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Booster Trio (With Coins)",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepCocoa,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "+1 Shuffle, +1 Magnet, +1 Clear Slot",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedCocoa,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MiniCountChip(Icons.Filled.Shuffle, wallet.shuffleBoosters, YarnBlue)
                            MiniCountChip(Icons.Filled.AutoAwesome, wallet.magnetBoosters, YarnPurple)
                            MiniCountChip(Icons.Filled.CleaningServices, wallet.clearSlotBoosters, YarnOrange)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onBuyBoosterBundleWithCoins,
                        colors = ButtonDefaults.buttonColors(containerColor = TealStitchSecondary),
                        modifier = Modifier.testTag("buy_boosters_coins_button"),
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("220")
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreProductCard(
    product: StoreProduct,
    isOwned: Boolean,
    canPurchase: Boolean,
    onPurchase: () -> Unit,
) {
    val icon = when {
        product.grantsAdFree -> Icons.Filled.Block
        product.coinReward >= 1500 -> Icons.Filled.ShoppingBag
        else -> Icons.Filled.MonetizationOn
    }
    val accent = when {
        product.grantsExtraSlot -> CoralYarnPrimary
        product.grantsAdFree -> YarnPurple
        else -> SunGoldTertiary
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardCream,
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp)
            .border(
                width = if (product.badge != null) 2.dp else 1.5.dp,
                color = if (product.badge != null) accent.copy(alpha = 0.65f) else SoftWheat,
                shape = RoundedCornerShape(22.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = product.title,
                        tint = accent,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepCocoa,
                            fontWeight = FontWeight.Bold,
                        )
                        if (product.badge != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent,
                            ) {
                                Text(
                                    text = product.badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa,
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (isOwned) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MintPlusGreen.copy(alpha = 0.15f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Owned",
                            tint = MintPlusGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Owned",
                            style = MaterialTheme.typography.labelLarge,
                            color = MintPlusGreen,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onPurchase,
                    enabled = canPurchase,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralYarnPrimary),
                    modifier = Modifier.testTag("buy_${product.productId}_button"),
                ) {
                    Text(product.formattedPrice)
                }
            }
        }
    }
}

@Composable
private fun MiniCountChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    color: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = "x$count",
            style = MaterialTheme.typography.labelMedium,
            color = DeepCocoa,
        )
    }
}

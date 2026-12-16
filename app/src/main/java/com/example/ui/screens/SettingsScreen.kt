package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerWalletState
import com.example.monetization.AdMobStatus
import com.example.monetization.BillingConnectionState
import com.example.ui.theme.CardCream
import com.example.ui.theme.CoralYarnPrimary
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.MintPlusGreen
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftWheat
import com.example.ui.theme.TealStitchSecondary
import com.example.ui.theme.WarmLinen

@Composable
fun SettingsScreen(
    wallet: PlayerWalletState,
    adMobStatus: AdMobStatus,
    billingState: BillingConnectionState,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onRestorePurchases: () -> Unit,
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepCocoa,
                )
            }
        }

        // Audio & Tactile Haptics Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardCream,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .border(1.5.dp, SoftWheat, RoundedCornerShape(22.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = CoralYarnPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.sound_effects),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepCocoa,
                            )
                        }
                        Switch(
                            checked = wallet.soundEnabled,
                            onCheckedChange = onToggleSound,
                            modifier = Modifier.testTag("sound_toggle_switch"),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Vibration, contentDescription = null, tint = TealStitchSecondary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.haptic_feedback),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepCocoa,
                            )
                        }
                        Switch(
                            checked = wallet.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            modifier = Modifier.testTag("haptics_toggle_switch"),
                        )
                    }
                }
            }
        }

        // AdMob Integration Status Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardCream,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .border(1.5.dp, SoftWheat, RoundedCornerShape(22.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = MintPlusGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.admob_sdk_status),
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepCocoa,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SDK Initialized: ${if (adMobStatus.isInitialized) "Active" else "Initializing"}\n" +
                            "Interstitial Ad: ${if (wallet.adFreeUnlocked) "Disabled (Ad-Free)" else if (adMobStatus.isInterstitialReady) "Loaded" else "Preloading"}\n" +
                            "Rewarded Video: ${if (adMobStatus.isRewardedReady) "Ready" else "Preloading"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepCocoa,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.privacy_ads_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa,
                    )
                }
            }
        }

        // Google Play Billing Status Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardCream,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .border(1.5.dp, SoftWheat, RoundedCornerShape(22.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Payment, contentDescription = null, tint = CoralYarnPrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.billing_sdk_status),
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepCocoa,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Connection: ${billingState.name}\n" +
                            "Ad-Free Entitlement: ${if (wallet.adFreeUnlocked) "Unlocked" else "Not Purchased"}\n" +
                            "Permanent +1 Slot: ${if (wallet.permanentExtraSlotUnlocked) "Unlocked" else "Not Purchased"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepCocoa,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRestorePurchases,
                        modifier = Modifier.testTag("settings_restore_button"),
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.restore_purchases))
                    }
                }
            }
        }
    }
}

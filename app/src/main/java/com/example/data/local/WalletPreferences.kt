package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.walletDataStore by preferencesDataStore(name = "knit_unravel_wallet")

data class PlayerWalletState(
    val coins: Int = 250,
    val shuffleBoosters: Int = 2,
    val magnetBoosters: Int = 2,
    val clearSlotBoosters: Int = 2,
    val adFreeUnlocked: Boolean = false,
    val permanentExtraSlotUnlocked: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val currentLevel: Int = 1,
)

class WalletPreferences(private val context: Context) {
    private object Keys {
        val COINS = intPreferencesKey("coins")
        val SHUFFLE_BOOSTERS = intPreferencesKey("shuffle_boosters")
        val MAGNET_BOOSTERS = intPreferencesKey("magnet_boosters")
        val CLEAR_SLOT_BOOSTERS = intPreferencesKey("clear_slot_boosters")
        val AD_FREE_UNLOCKED = booleanPreferencesKey("ad_free_unlocked")
        val PERMANENT_EXTRA_SLOT = booleanPreferencesKey("permanent_extra_slot")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val CURRENT_LEVEL = intPreferencesKey("current_level")
    }

    val walletFlow: Flow<PlayerWalletState> = context.walletDataStore.data.map { prefs ->
        PlayerWalletState(
            coins = prefs[Keys.COINS] ?: 250,
            shuffleBoosters = prefs[Keys.SHUFFLE_BOOSTERS] ?: 2,
            magnetBoosters = prefs[Keys.MAGNET_BOOSTERS] ?: 2,
            clearSlotBoosters = prefs[Keys.CLEAR_SLOT_BOOSTERS] ?: 2,
            adFreeUnlocked = prefs[Keys.AD_FREE_UNLOCKED] ?: false,
            permanentExtraSlotUnlocked = prefs[Keys.PERMANENT_EXTRA_SLOT] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            currentLevel = prefs[Keys.CURRENT_LEVEL] ?: 1,
        )
    }

    suspend fun addCoins(delta: Int) {
        context.walletDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 250
            prefs[Keys.COINS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.walletDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 250
            if (current >= amount) {
                prefs[Keys.COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun updateBoosters(shuffleDelta: Int = 0, magnetDelta: Int = 0, clearSlotDelta: Int = 0) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.SHUFFLE_BOOSTERS] = ((prefs[Keys.SHUFFLE_BOOSTERS] ?: 2) + shuffleDelta).coerceAtLeast(0)
            prefs[Keys.MAGNET_BOOSTERS] = ((prefs[Keys.MAGNET_BOOSTERS] ?: 2) + magnetDelta).coerceAtLeast(0)
            prefs[Keys.CLEAR_SLOT_BOOSTERS] = ((prefs[Keys.CLEAR_SLOT_BOOSTERS] ?: 2) + clearSlotDelta).coerceAtLeast(0)
        }
    }

    suspend fun setAdFreeUnlocked(unlocked: Boolean) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.AD_FREE_UNLOCKED] = unlocked
        }
    }

    suspend fun setPermanentExtraSlotUnlocked(unlocked: Boolean) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.PERMANENT_EXTRA_SLOT] = unlocked
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setCurrentLevel(level: Int) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.CURRENT_LEVEL] = level
        }
    }
}

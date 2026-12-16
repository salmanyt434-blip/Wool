package com.example.data

import com.example.data.local.GameDao
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerWalletState
import com.example.data.local.PurchaseRecordEntity
import com.example.data.local.WalletPreferences
import kotlinx.coroutines.flow.Flow

class GameRepository(
    private val gameDao: GameDao,
    private val walletPreferences: WalletPreferences,
) {
    val levelProgressFlow: Flow<List<LevelProgressEntity>> = gameDao.observeAllLevelProgress()
    val walletFlow: Flow<PlayerWalletState> = walletPreferences.walletFlow
    val purchaseRecordsFlow: Flow<List<PurchaseRecordEntity>> = gameDao.observePurchases()

    suspend fun ensureLevelsSeeded(totalLevels: Int) {
        val initial = (1..totalLevels).map { level ->
            LevelProgressEntity(
                levelNumber = level,
                isUnlocked = level <= 5 || level >= 17,
                isCompleted = false,
                starsEarned = 0,
                bestScore = 0,
                completedAtMillis = 0L,
            )
        }
        gameDao.insertAllInitialLevels(initial)
    }

    suspend fun recordLevelComplete(levelNumber: Int, stars: Int, score: Int, totalLevels: Int) {
        val existing = gameDao.getLevelProgress(levelNumber)
        val bestStars = maxOf(existing?.starsEarned ?: 0, stars)
        val bestScore = maxOf(existing?.bestScore ?: 0, score)
        gameDao.upsertLevelProgress(
            LevelProgressEntity(
                levelNumber = levelNumber,
                isUnlocked = true,
                isCompleted = true,
                starsEarned = bestStars,
                bestScore = bestScore,
                completedAtMillis = System.currentTimeMillis(),
            ),
        )
        if (levelNumber < totalLevels) {
            val next = gameDao.getLevelProgress(levelNumber + 1)
            if (next == null || !next.isUnlocked) {
                gameDao.upsertLevelProgress(
                    LevelProgressEntity(
                        levelNumber = levelNumber + 1,
                        isUnlocked = true,
                        isCompleted = next?.isCompleted ?: false,
                        starsEarned = next?.starsEarned ?: 0,
                        bestScore = next?.bestScore ?: 0,
                        completedAtMillis = next?.completedAtMillis ?: 0L,
                    ),
                )
            }
            walletPreferences.setCurrentLevel(levelNumber + 1)
        }
    }

    suspend fun setCurrentLevel(levelNumber: Int) = walletPreferences.setCurrentLevel(levelNumber)
    suspend fun addCoins(delta: Int) = walletPreferences.addCoins(delta)
    suspend fun spendCoins(amount: Int): Boolean = walletPreferences.spendCoins(amount)

    suspend fun useShuffleBooster(): Boolean {
        walletPreferences.updateBoosters(shuffleDelta = -1)
        return true
    }

    suspend fun useMagnetBooster(): Boolean {
        walletPreferences.updateBoosters(magnetDelta = -1)
        return true
    }

    suspend fun useClearSlotBooster(): Boolean {
        walletPreferences.updateBoosters(clearSlotDelta = -1)
        return true
    }

    suspend fun grantBoosterBundle(shuffle: Int = 0, magnet: Int = 0, clearSlot: Int = 0) {
        walletPreferences.updateBoosters(shuffle, magnet, clearSlot)
    }

    suspend fun setAdFreeUnlocked(unlocked: Boolean) = walletPreferences.setAdFreeUnlocked(unlocked)
    suspend fun setPermanentExtraSlotUnlocked(unlocked: Boolean) =
        walletPreferences.setPermanentExtraSlotUnlocked(unlocked)

    suspend fun setSoundEnabled(enabled: Boolean) = walletPreferences.setSoundEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = walletPreferences.setHapticsEnabled(enabled)

    suspend fun hasProcessedPurchase(token: String): Boolean = gameDao.hasProcessedPurchase(token)

    suspend fun savePurchaseRecord(
        purchaseToken: String,
        productId: String,
        orderId: String,
        acknowledged: Boolean,
    ) {
        gameDao.upsertPurchaseRecord(
            PurchaseRecordEntity(
                purchaseToken = purchaseToken,
                productId = productId,
                orderId = orderId,
                purchasedAtMillis = System.currentTimeMillis(),
                acknowledged = acknowledged,
            ),
        )
    }
}

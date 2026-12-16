package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun observeAllLevelProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber")
    suspend fun getLevelProgress(levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(progress: LevelProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllInitialLevels(levels: List<LevelProgressEntity>)

    @Query("SELECT * FROM purchase_records ORDER BY purchasedAtMillis DESC")
    fun observePurchases(): Flow<List<PurchaseRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPurchaseRecord(record: PurchaseRecordEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM purchase_records WHERE purchaseToken = :token)")
    suspend fun hasProcessedPurchase(token: String): Boolean
}

package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val starsEarned: Int,
    val bestScore: Int,
    val completedAtMillis: Long,
)

@Entity(tableName = "purchase_records")
data class PurchaseRecordEntity(
    @PrimaryKey val purchaseToken: String,
    val productId: String,
    val orderId: String,
    val purchasedAtMillis: Long,
    val acknowledged: Boolean,
)

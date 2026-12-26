package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_progress")
data class LearningProgressEntity(
    @PrimaryKey val itemId: String,
    val category: String,
    val stars: Int = 0,
    val traceCompleted: Boolean = false,
    val quizSuccessCount: Int = 0,
    val lastPracticedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val vibrationEnabled: Boolean = true,
    val soundAssistEnabled: Boolean = true,
    val speechRate: Float = 0.72f,
    val useEasternDigits: Boolean = true,
    val showMouthAndSignGuides: Boolean = true
)

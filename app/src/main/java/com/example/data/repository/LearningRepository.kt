package com.example.data.repository

import com.example.data.local.AppSettingsEntity
import com.example.data.local.LearningDao
import com.example.data.local.LearningProgressEntity
import com.example.data.model.LearningCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LearningRepository(private val dao: LearningDao) {

    val progressMap: Flow<Map<String, LearningProgressEntity>> =
        dao.observeAllProgress().map { list -> list.associateBy { it.itemId } }

    val settings: Flow<AppSettingsEntity> =
        dao.observeSettings().map { it ?: AppSettingsEntity() }

    suspend fun recordExploration(itemId: String, category: LearningCategory) {
        val existing = dao.getProgressById(itemId)
        val newStars = maxOf(existing?.stars ?: 0, 1)
        dao.upsertProgress(
            LearningProgressEntity(
                itemId = itemId,
                category = category.name,
                stars = newStars,
                traceCompleted = existing?.traceCompleted ?: false,
                quizSuccessCount = existing?.quizSuccessCount ?: 0,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordTraceCompleted(itemId: String, category: LearningCategory) {
        val existing = dao.getProgressById(itemId)
        val newStars = maxOf(existing?.stars ?: 0, 2)
        dao.upsertProgress(
            LearningProgressEntity(
                itemId = itemId,
                category = category.name,
                stars = newStars,
                traceCompleted = true,
                quizSuccessCount = existing?.quizSuccessCount ?: 0,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordQuizMastery(itemId: String, category: LearningCategory) {
        val existing = dao.getProgressById(itemId)
        val nextCount = (existing?.quizSuccessCount ?: 0) + 1
        dao.upsertProgress(
            LearningProgressEntity(
                itemId = itemId,
                category = category.name,
                stars = 3,
                traceCompleted = existing?.traceCompleted ?: false,
                quizSuccessCount = nextCount,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.upsertSettings(settings)
    }

    suspend fun resetProgress() {
        dao.resetAllProgress()
    }
}

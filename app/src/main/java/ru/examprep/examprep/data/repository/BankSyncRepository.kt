package ru.examprep.examprep.data.repository

import ru.examprep.examprep.data.local.AppDatabase
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.data.local.entity.QuestionEntity
import ru.examprep.examprep.data.local.entity.SubjectEntity
import ru.examprep.examprep.data.local.entity.TopicEntity
import ru.examprep.examprep.data.remote.BankApi
import ru.examprep.examprep.data.remote.BankDto
import kotlinx.coroutines.flow.first

data class BankCheckResult(
    val hasUpdate: Boolean,
    val remoteVersion: Int,
    val localVersion: Int,
    val questionsCount: Int,
    val subjectsCount: Int,
    val topicsCount: Int
)

/**
 * Синхронизация банка заданий с согласия пользователя, из одного статического
 * JSON-файла. Никогда не пишет в Room в checkForUpdates —
 * только applyPending() делает это, и вызывается лишь после явного подтверждения
 * пользователем в диалоге (см. BankSyncViewModel).
 */
class BankSyncRepository(
    private val bankApi: BankApi,
    private val db: AppDatabase,
    private val settingsDataStore: SettingsDataStore
) {
    private var pendingBank: BankDto? = null

    suspend fun checkForUpdates(url: String): BankCheckResult {
        val remote = bankApi.getBank(url)
        val localVersion = settingsDataStore.bankVersion.first()
        pendingBank = remote
        return BankCheckResult(
            hasUpdate = remote.version > localVersion,
            remoteVersion = remote.version,
            localVersion = localVersion,
            questionsCount = remote.questions.size,
            subjectsCount = remote.subjects.size,
            topicsCount = remote.topics.size
        )
    }

    /** Вызывать только после того, как пользователь нажал "Подтвердить". */
    suspend fun applyPending(): Int {
        val bank = pendingBank ?: return 0

        db.subjectDao().upsertAll(bank.subjects.map {
            SubjectEntity(it.id, it.name, it.examType, it.topicsCount, progressPercent = 0)
        })
        db.topicDao().upsertAll(bank.topics.map {
            TopicEntity(it.id, it.subjectId, it.name, it.taskNumberInExam, progressPercent = 0)
        })
        db.questionDao().upsertAll(bank.questions.map { dto ->
            QuestionEntity(
                id = dto.id,
                topicId = dto.topicId,
                examType = dto.examType,
                text = dto.text,
                imageUrl = dto.imageUrl,
                optionIds = dto.optionIds,
                optionTexts = dto.optionTexts,
                correctOptionId = dto.correctOptionId,
                correctShortAnswer = dto.correctShortAnswer,
                explanation = dto.explanation,
                difficulty = dto.difficulty,
                updatedAtMillis = dto.updatedAtMillis
            )
        })
        db.theoryDao().upsertAll(bank.theory.map { dto ->
            ru.examprep.examprep.data.local.entity.TheoryEntity(
                topicId = dto.topicId,
                subjectId = dto.subjectId,
                title = dto.title,
                content = dto.content,
                updatedAtMillis = dto.updatedAtMillis
            )
        })

        settingsDataStore.setBankVersion(bank.version)
        settingsDataStore.setLastSyncMillis(System.currentTimeMillis())
        val count = bank.questions.size
        pendingBank = null
        return count
    }

    fun clearPending() {
        pendingBank = null
    }
}

package ru.examprep.examprep.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Streaming
import retrofit2.http.Url

/**
 * Никакого сервера/бэкенда, приложение просто скачивает обычные JSON-файлы по прямой ссылке.
 */
interface BankApi {

    /** Скачивает весь банк заданий (предметы + темы + задания) одним файлом. */
    @GET
    suspend fun getBank(@Url url: String): BankDto

    /** Скачивает информацию о последней доступной версии приложения (для удалённого обновления APK). */
    @GET
    suspend fun getAppVersionInfo(@Url url: String): AppVersionDto

    /** Потоковая загрузка произвольного файла (используется для скачивания самого APK). */
    @Streaming
    @GET
    suspend fun downloadFile(@Url url: String): ResponseBody
}

data class BankDto(
    val version: Int,
    val subjects: List<SubjectDto>,
    val topics: List<TopicDto>,
    val questions: List<QuestionDto>
)

data class SubjectDto(
    val id: String,
    val name: String,
    val examType: String,
    val topicsCount: Int
)

data class TopicDto(
    val id: String,
    val subjectId: String,
    val name: String,
    val taskNumberInExam: Int
)

data class QuestionDto(
    val id: String,
    val topicId: String,
    val examType: String,
    val text: String,
    val imageUrl: String?,
    val optionIds: List<String>,
    val optionTexts: List<String>,
    val correctOptionId: String?,
    val correctShortAnswer: String?,
    val explanation: String,
    val difficulty: Int,
    val updatedAtMillis: Long
)

/**
 * Формат файла с информацией о версии приложения (например, app-version.json
 * в том же GitHub-репозитории). versionCode сравнивается с BuildConfig.VERSION_CODE
 * установленного приложения — если на сервере больше, считаем, что есть обновление.
 */
data class AppVersionDto(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String? = null
)

package ru.examprep.examprep.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import ru.examprep.examprep.BuildConfig
import ru.examprep.examprep.data.remote.AppVersionDto
import ru.examprep.examprep.data.remote.BankApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AppUpdateCheckResult(
    val hasUpdate: Boolean,
    val info: AppVersionDto,
    val currentVersionName: String,
    val currentVersionCode: Int
)

/**
 * Удалённое обновление приложения без Google Play: версия публикуется как
 * обычный JSON-файл (app-version.json) в GitHub-репозитории, а сам APK —
 * как файл в GitHub Releases. Приложение сравнивает versionCode из файла с
 * BuildConfig.VERSION_CODE, скачивает APK и передаёт его системному
 * установщику — пользователю останется только нажать "Установить".
 * Требует разрешения REQUEST_INSTALL_PACKAGES и FileProvider (res/xml/file_paths.xml) для передачи файла установщику.
 */
class AppUpdateManager(
    private val appContext: Context,
    private val bankApi: BankApi
) {
    suspend fun checkForUpdate(versionUrl: String): AppUpdateCheckResult {
        val info = bankApi.getAppVersionInfo(versionUrl)
        return AppUpdateCheckResult(
            hasUpdate = info.versionCode > BuildConfig.VERSION_CODE,
            info = info,
            currentVersionName = BuildConfig.VERSION_NAME,
            currentVersionCode = BuildConfig.VERSION_CODE
        )
    }

    /** Скачивает APK в приватную папку приложения. Вызывать вне главного потока (уже переключает сама). */
    suspend fun downloadApk(apkUrl: String): File = withContext(Dispatchers.IO) {
        val body = bankApi.downloadFile(apkUrl)
        val file = File(appContext.getExternalFilesDir(null), "update.apk")
        body.byteStream().use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        file
    }

    /** Открывает системный диалог установки APK. */
    fun installApk(file: File) {
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        appContext.startActivity(intent)
    }
}

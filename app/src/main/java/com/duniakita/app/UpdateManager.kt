package com.duniakita.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val versionName: String,
    val downloadUrl: String
)

object UpdateManager {
    private const val RELEASE_API =
        "https://api.github.com/repos/valxa-ganteng/Dunia_kita/releases/latest"
    private const val APK_ASSET_NAME = "Dunia-Kita.apk"

    suspend fun checkForUpdate(context: Context): UpdateInfo? =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "DuniaKita-Android")
                }

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext null
                }

                val json = connection.inputStream.bufferedReader().use { it.readText() }
                val release = JSONObject(json)
                if (release.optBoolean("draft", true) || release.optBoolean("prerelease", true)) {
                    return@withContext null
                }

                val latestVersion = release.optString("tag_name")
                    .removePrefix("v")
                    .trim()
                if (latestVersion.isBlank()) return@withContext null

                val currentVersion = context.packageManager
                    .getPackageInfo(context.packageName, 0)
                    .versionName ?: "1.0.0"

                val assets = release.optJSONArray("assets") ?: return@withContext null
                var apkUrl: String? = null
                for (index in 0 until assets.length()) {
                    val asset = assets.optJSONObject(index) ?: continue
                    if (asset.optString("name") == APK_ASSET_NAME) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }

                val safeUrl = apkUrl?.takeIf {
                    it.startsWith("https://github.com/") ||
                        it.startsWith("https://objects.githubusercontent.com/")
                } ?: return@withContext null

                if (isNewer(latestVersion, currentVersion)) {
                    UpdateInfo(latestVersion, safeUrl)
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    private fun isNewer(latest: String, current: String): Boolean {
        fun versionParts(value: String): List<Int> =
            value.substringBefore("-")
                .split(".")
                .map { it.toIntOrNull() ?: 0 }

        val latestParts = versionParts(latest)
        val currentParts = versionParts(current)
        for (index in 0 until maxOf(latestParts.size, currentParts.size)) {
            val latestPart = latestParts.getOrElse(index) { 0 }
            val currentPart = currentParts.getOrElse(index) { 0 }
            if (latestPart != currentPart) return latestPart > currentPart
        }
        return false
    }

    fun downloadAndInstall(context: Context, downloadUrl: String) {
        if (!downloadUrl.startsWith("https://github.com/") &&
            !downloadUrl.startsWith("https://objects.githubusercontent.com/")
        ) {
            Toast.makeText(context, "Alamat pembaruan tidak valid.", Toast.LENGTH_LONG).show()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            Toast.makeText(
                context,
                "Izinkan pemasangan untuk Dunia Kita, lalu tekan Perbarui lagi.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            var connection: HttpURLConnection? = null
            try {
                val folder = File(context.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(folder, APK_ASSET_NAME)
                connection = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 60_000
                    requestMethod = "GET"
                }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IllegalStateException("Download gagal: HTTP ${connection.responseCode}")
                }
                connection.inputStream.use { input ->
                    apkFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (!apkFile.exists() || apkFile.length() < 100_000L) {
                    apkFile.delete()
                    throw IllegalStateException("File pembaruan tidak lengkap.")
                }

                withContext(Dispatchers.Main) {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        apkFile
                    )
                    val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                        data = uri
                        addFlags(
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_ACTIVITY_NEW_TASK
                        )
                    }
                    context.startActivity(installIntent)
                }
            } catch (error: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        error.message ?: "Gagal mengunduh pembaruan.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } finally {
                connection?.disconnect()
            }
        }
    }
}

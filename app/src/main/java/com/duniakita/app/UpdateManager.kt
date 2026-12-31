package com.duniakita.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(val versionName: String, val downloadUrl: String)

object UpdateManager {
    private const val RELEASE_API = "https://api.github.com/repos/valxa-ganteng/Dunia_kita/releases/latest"

    suspend fun checkForUpdate(context: Context): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "DuniaKita-Android")
            }
            val json = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()
            val release = JSONObject(json)
            val tag = release.optString("tag_name").removePrefix("v")
            val current = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
            val assetList = release.optJSONArray("assets") ?: return@withContext null
            var apkUrl: String? = null
            for (i in 0 until assetList.length()) {
                val asset = assetList.getJSONObject(i)
                if (asset.optString("name") == "Dunia-Kita.apk") {
                    apkUrl = asset.optString("browser_download_url")
                    break
                }
            }
            if (apkUrl != null && isNewer(tag, current)) UpdateInfo(tag, apkUrl) else null
        } catch (_: Exception) {
            null
        }
    }

    private fun isNewer(latest: String, current: String): Boolean {
        fun parts(value: String) = value.split(".").map { it.toIntOrNull() ?: 0 }
        val a = parts(latest)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val av = a.getOrElse(i) { 0 }
            val bv = b.getOrElse(i) { 0 }
            if (av != bv) return av > bv
        }
        return false
    }

    fun downloadAndInstall(context: Context, downloadUrl: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val folder = File(context.cacheDir, "updates").apply { mkdirs() }
                val apk = File(folder, "Dunia-Kita.apk")
                (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    inputStream.use { input -> apk.outputStream().use { output -> input.copyTo(output) } }
                    disconnect()
                }
                withContext(Dispatchers.Main) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                        !context.packageManager.canRequestPackageInstalls()
                    ) {
                        val settingsIntent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(settingsIntent)
                        return@withContext
                    }
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
                    val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                        data = uri
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(installIntent)
                }
            } catch (_: Exception) {
                // Failed downloads leave the installed app untouched.
            }
        }
    }
}

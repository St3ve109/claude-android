package com.claude.android.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.claude.android.BuildConfig
import com.claude.android.data.model.GithubRelease
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

object UpdateChecker {
    private val client = OkHttpClient()
    private val gson = Gson()

    suspend fun checkForUpdate(): GithubRelease? = withContext(Dispatchers.IO) {
        try {
            val repo = BuildConfig.GITHUB_REPO
            val request = Request.Builder()
                .url("https://api.github.com/repos/$repo/releases/latest")
                .header("Accept", "application/vnd.github+json")
                .build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null
            val body = response.body?.string() ?: return@withContext null
            val release = gson.fromJson(body, GithubRelease::class.java)
            val latestVersion = release.tag_name.trimStart('v')
            val currentVersion = BuildConfig.VERSION_NAME.trimEnd('-', 'd', 'e', 'b', 'u', 'g')
            if (isNewer(latestVersion, currentVersion)) release else null
        } catch (e: Exception) {
            null
        }
    }

    private fun isNewer(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
        for (i in 0 until maxOf(latestParts.size, currentParts.size)) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    fun openDownloadPage(context: Context, release: GithubRelease) {
        val apkAsset = release.assets.firstOrNull { it.name.endsWith(".apk") }
        val url = apkAsset?.browser_download_url
            ?: "https://github.com/${BuildConfig.GITHUB_REPO}/releases/latest"
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

package com.claude.android.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.claude.android.BuildConfig
import com.claude.android.data.local.DataStoreManager
import com.claude.android.data.model.GithubRelease
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object UpdateChecker {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    suspend fun checkForUpdate(dataStore: DataStoreManager): GithubRelease? =
        withContext(Dispatchers.IO) {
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

                // Don't show if user already dismissed this version
                val lastSeen = dataStore.lastSeenReleaseFlow.first()
                if (lastSeen == release.tag_name) return@withContext null

                // Show if release tag differs from current version
                val currentTag = "v${BuildConfig.VERSION_NAME}"
                if (release.tag_name != currentTag) release else null
            } catch (e: Exception) {
                null
            }
        }

    fun openDownloadPage(context: Context, release: GithubRelease) {
        val apkUrl = release.assets.firstOrNull { it.name.endsWith(".apk") }
            ?.browser_download_url
            ?: "https://github.com/${BuildConfig.GITHUB_REPO}/releases/latest"
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)))
    }
}

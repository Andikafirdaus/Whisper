package com.example.whisper.utils

import android.content.Context
import okhttp3.OkHttpClient

object UpdateHelper {
    internal val client = OkHttpClient()

    private const val PREFS_NAME = "update_prefs"
    private const val KEY_TARGET_VERSION = "target_version"
    private const val KEY_RELEASE_NOTES = "release_notes"

    fun savePendingUpdate(context: Context, version: String, releaseNotes: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_TARGET_VERSION, version)
            putString(KEY_RELEASE_NOTES, releaseNotes)
            apply()
        }
    }

    fun checkUpdateSuccess(context: Context): Pair<String, String>? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val targetVersion = prefs.getString(KEY_TARGET_VERSION, null) ?: return null
        val releaseNotes = prefs.getString(KEY_RELEASE_NOTES, "") ?: ""

        val currentVersion = try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (_: Exception) {
            ""
        }

        return if (currentVersion == targetVersion) {
            Pair(targetVersion, releaseNotes)
        } else {
            null
        }
    }

    fun clearPendingUpdate(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_TARGET_VERSION).remove(KEY_RELEASE_NOTES).apply()
    }
}

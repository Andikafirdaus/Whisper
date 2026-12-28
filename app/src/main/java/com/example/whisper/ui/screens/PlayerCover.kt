package com.example.whisper.ui.screens

import com.example.whisper.data.remote.YouTubeMusicApi

internal fun urlSampulPemutar(url: String?): String? = YouTubeMusicApi.upgradeThumbnailUrl(url)

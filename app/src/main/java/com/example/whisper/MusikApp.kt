package com.example.whisper

import android.app.Application
import com.example.whisper.akun.AkunRepository
import com.example.whisper.data.remote.AppleMusicToken
import com.example.whisper.data.remote.ArtistArtworkApi
import com.example.whisper.teman.PresenceManager
import java.io.File

class MusikApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val dir = File(cacheDir, "artist-artwork")
        AppleMusicToken.cacheDir = dir
        ArtistArtworkApi.cacheDir = dir
        val akun = AkunRepository.getInstance(this)
        PresenceManager(this, akun).mulai()
    }
}
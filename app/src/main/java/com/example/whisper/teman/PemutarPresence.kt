package com.example.whisper.teman

import android.content.ComponentName
import android.content.Context
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.whisper.playback.MusicService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

internal data class PemutarPresence(
    val sedangDiputar: Boolean = false,
    val judul: String? = null,
    val artis: String? = null
)

internal fun amatiPemutarPresence(context: Context): Flow<PemutarPresence> = callbackFlow {
    var controller: MediaController? = null
    val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            if (events.containsAny(
                    Player.EVENT_IS_PLAYING_CHANGED,
                    Player.EVENT_MEDIA_ITEM_TRANSITION,
                    Player.EVENT_MEDIA_METADATA_CHANGED,
                    Player.EVENT_AVAILABLE_COMMANDS_CHANGED
                )
            ) baca(player)
        }

        fun baca(player: Player) {
            try {
                val sedangDiputar = player.isPlaying
                val metadata = if (sedangDiputar && player.isCommandAvailable(Player.COMMAND_GET_METADATA)) {
                    player.mediaMetadata
                } else null
                trySend(PemutarPresence(sedangDiputar, metadata?.title?.toString(), metadata?.artist?.toString()))
            } catch (e: Exception) {
                Log.w(TAG_PEMUTAR, e.javaClass.simpleName)
                trySend(PemutarPresence())
            }
        }
    }
    val future = try {
        val token = SessionToken(context, ComponentName(context, MusicService::class.java))
        MediaController.Builder(context, token)
            .setApplicationLooper(Looper.getMainLooper())
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    trySend(PemutarPresence())
                }
            }).buildAsync()
    } catch (e: Exception) {
        Log.w(TAG_PEMUTAR, e.javaClass.simpleName)
        close()
        return@callbackFlow
    }
    try {
        future.addListener({
            if (!future.isCancelled) {
                try {
                    val aktif = future.get()
                    controller = aktif
                    aktif.addListener(listener)
                    listener.baca(aktif)
                } catch (e: Exception) {
                    Log.w(TAG_PEMUTAR, e.javaClass.simpleName)
                }
            }
        }, ContextCompat.getMainExecutor(context))
        awaitClose()
    } finally {
        try {
            controller?.removeListener(listener)
        } catch (e: Exception) {
            Log.w(TAG_PEMUTAR, e.javaClass.simpleName)
        }
        try {
            MediaController.releaseFuture(future)
        } catch (e: Exception) {
            Log.w(TAG_PEMUTAR, e.javaClass.simpleName)
        }
    }
}

private const val TAG_PEMUTAR = "PemutarPresence"

package com.radioclasica.playback

import android.content.Intent
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

private const val STREAM_URL = "https://rtvelivestream.rtve.es/rtvesec/rne/rne_r2_main.m3u8"
private const val APP_TITLE = "Radio Clásica"

class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = false
            setMediaItem(createRadioClasicaMediaItem())
        }
        mediaSession = MediaSession.Builder(this, player!!)
            .setCallback(SessionCallback())
            .build()
    }

    private fun createRadioClasicaMediaItem(): MediaItem =
        MediaItem.Builder()
            .setUri(STREAM_URL)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(APP_TITLE)
                    .build()
            )
            .build()

    private inner class SessionCallback : MediaSession.Callback {

        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>
        ): ListenableFuture<MutableList<MediaItem>> {
            val query = mediaItems.firstOrNull()?.requestMetadata?.searchQuery?.lowercase() ?: ""
            if (query.contains("radio") && query.contains("clasica")) {
                return Futures.immediateFuture(mutableListOf(createRadioClasicaMediaItem()))
            }
            return super.onAddMediaItems(mediaSession, controller, mediaItems)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run {
            player?.release()
            release()
        }
        mediaSession = null
        player = null
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (player?.playWhenReady != true) {
            stopSelf()
        }
    }
}

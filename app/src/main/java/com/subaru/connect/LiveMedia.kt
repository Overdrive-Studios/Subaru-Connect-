package com.subaru.connect

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

data class LiveMediaState(
    val title: String = "No media playing",
    val artist: String = "Select a music source",
    val album: String = "",
    val artwork: Bitmap? = null,
    val playing: Boolean = false,
    val position: Long = 0L,
    val duration: Long = 0L,
    val packageName: String = "",
    val connected: Boolean = false
)

class LiveMediaManager(
    private val context: Context
) {
    private val manager =
        context.getSystemService(
            Context.MEDIA_SESSION_SERVICE
        ) as MediaSessionManager

    private var controller: MediaController? = null

    var state by mutableStateOf(LiveMediaState())
        private set

    fun refresh() {
        try {
            val sessions = manager.getActiveSessions(
                ComponentName(
                    context,
                    MediaMonitor::class.java
                )
            )

            controller = sessions.firstOrNull {
                it.playbackState?.state ==
                    PlaybackState.STATE_PLAYING
            } ?: sessions.firstOrNull {
                it.sessionToken == controller?.sessionToken
            } ?: sessions.firstOrNull()

            val active = controller

            if (active == null) {
                state = LiveMediaState()
                return
            }

            val metadata = active.metadata
            val playback = active.playbackState

            val duration = metadata?.getLong(
                MediaMetadata.METADATA_KEY_DURATION
            ) ?: 0L

            val playing = playback?.state ==
                PlaybackState.STATE_PLAYING

            var position = playback?.position ?: 0L

            if (
                playing &&
                playback != null &&
                playback.lastPositionUpdateTime > 0
            ) {
                val elapsed =
                    SystemClock.elapsedRealtime() -
                        playback.lastPositionUpdateTime

                position += (
                    elapsed * playback.playbackSpeed
                ).toLong()
            }

            position = if (duration > 0) {
                position.coerceIn(0L, duration)
            } else {
                position.coerceAtLeast(0L)
            }

            state = LiveMediaState(
                title = metadata?.getString(
                    MediaMetadata.METADATA_KEY_TITLE
                ) ?: "Unknown track",

                artist = metadata?.getString(
                    MediaMetadata.METADATA_KEY_ARTIST
                ) ?: "Unknown artist",

                album = metadata?.getString(
                    MediaMetadata.METADATA_KEY_ALBUM
                ) ?: "",

                artwork = metadata?.getBitmap(
                    MediaMetadata.METADATA_KEY_ALBUM_ART
                ) ?: metadata?.getBitmap(
                    MediaMetadata.METADATA_KEY_ART
                ) ?: metadata?.getBitmap(
                    MediaMetadata.METADATA_KEY_DISPLAY_ICON
                ),

                playing = playing,
                position = position,
                duration = duration,
                packageName = active.packageName,
                connected = true
            )

        } catch (_: SecurityException) {
            controller = null
            state = LiveMediaState(
                title = "Media access required",
                artist = "Enable notification access"
            )
        }
    }

    fun togglePlayback() {
        val active = controller ?: return

        if (state.playing) {
            active.transportControls.pause()
        } else {
            active.transportControls.play()
        }
    }

    fun next() {
        controller?.transportControls?.skipToNext()
    }

    fun previous() {
        controller?.transportControls?.skipToPrevious()
    }

    fun seekTo(position: Long) {
        controller?.transportControls?.seekTo(position)
    }
}

@Composable
fun rememberLiveMedia(): LiveMediaManager {
    val context = LocalContext.current

    val manager = remember {
        LiveMediaManager(context.applicationContext)
    }

    LaunchedEffect(manager) {
        while (true) {
            manager.refresh()
            delay(500)
        }
    }

    return manager
}

fun formatMediaTime(milliseconds: Long): String {
    val seconds = milliseconds.coerceAtLeast(0L) / 1000

    return "%d:%02d".format(
        seconds / 60,
        seconds % 60
    )
}

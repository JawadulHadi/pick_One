package com.example

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Lightweight MediaPlayer wrapper for subtle UI sound effects (shuffle tick and reveal chime).
 * Uses two alternating tick players so rapid shuffle ticks never clip or cut each other off.
 */
class SoundEffectsPlayer(context: Context) {

    private val appContext = context.applicationContext

    private val sonificationAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val tickPlayers: List<MediaPlayer?> = listOf(
        createPreparedPlayer(R.raw.sfx_shuffle_tick, volume = 0.42f),
        createPreparedPlayer(R.raw.sfx_shuffle_tick, volume = 0.42f),
    )

    private val revealPlayer: MediaPlayer? =
        createPreparedPlayer(R.raw.sfx_pick_reveal, volume = 0.65f)

    private var nextTickIndex = 0
    private var released = false

    fun playShuffleTick() {
        if (released || tickPlayers.isEmpty()) return
        val player = tickPlayers[nextTickIndex]
        nextTickIndex = (nextTickIndex + 1) % tickPlayers.size
        playFromStart(player)
    }

    fun playRevealChime() {
        if (released) return
        playFromStart(revealPlayer)
    }

    fun release() {
        if (released) return
        released = true
        tickPlayers.forEach { player ->
            runCatching { player?.release() }
        }
        runCatching { revealPlayer?.release() }
    }

    private fun playFromStart(player: MediaPlayer?) {
        player ?: return
        runCatching {
            if (player.isPlaying) {
                player.seekTo(0)
            } else {
                player.seekTo(0)
                player.start()
            }
        }
    }

    private fun createPreparedPlayer(
        @RawRes resId: Int,
        volume: Float,
    ): MediaPlayer? = runCatching {
        val afd = appContext.resources.openRawResourceFd(resId) ?: return null
        afd.use { descriptor ->
            MediaPlayer().apply {
                setAudioAttributes(sonificationAttributes)
                setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                setVolume(volume, volume)
                prepare()
            }
        }
    }.getOrNull()
}

@Composable
fun rememberSoundEffectsPlayer(): SoundEffectsPlayer {
    val context = LocalContext.current
    val player = remember(context.applicationContext) { SoundEffectsPlayer(context) }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    return player
}

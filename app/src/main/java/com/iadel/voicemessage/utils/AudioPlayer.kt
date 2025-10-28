package com.iadel.voicemessage.utils

import android.media.MediaPlayer
import java.io.File

interface AudioPlayer {
    fun startPlaying(file: File, onComplete: () -> Unit)
    fun pause()
    fun resume()
    fun stopPlaying()
    fun seekTo(position: Int)
    fun getCurrentPosition(): Int
    fun release()
}

class AudioPlayerImpl : AudioPlayer {

    private var mediaPlayer: MediaPlayer? = null

    override fun startPlaying(file: File, onComplete: () -> Unit) {
        stopPlaying()

        mediaPlayer = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            prepare()
            setOnCompletionListener {
                onComplete()
            }
            start()
        }
    }

    override fun pause() {
        mediaPlayer?.pause()
    }

    override fun resume() {
        mediaPlayer?.start()
    }

    override fun stopPlaying() {
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            reset()
            release()
        }
        mediaPlayer = null
    }

    override fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
    }

    override fun getCurrentPosition(): Int {
        return mediaPlayer?.currentPosition ?: 0
    }

    override fun release() {
        stopPlaying()
    }
}

package com.iadel.voicemessage.utils

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import com.iadel.voicemessage.data.local.VoiceRecordingEntity
import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface AudioRecorder {
    fun startRecording(): File?
    fun stopRecording(): VoiceRecordingEntity?
    fun getMaxAmplitude(): Int
    fun captureAmplitude()
    fun release()
}

@OptIn(ExperimentalUuidApi::class)
class AudioRecorderImpl(
    private val context: Context
) : AudioRecorder {

    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null

    private var startTime: Long = 0
    private val amplitudes = mutableListOf<Int>()

    override fun startRecording(): File? {
        return try {
            val file = File(context.cacheDir, "recording_${Uuid.random()}.m4a")
            outputFile = file
            amplitudes.clear()

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setupRecorder(file)
            }

            startTime = System.currentTimeMillis()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun stopRecording(): VoiceRecordingEntity? {
        return try {
            mediaRecorder?.apply {
                stop()
                reset()
            }

            val duration = System.currentTimeMillis() - startTime
            val file = outputFile ?: return null

            VoiceRecordingEntity(
                id = Uuid.random().toString(),
                name = "Recording ${System.currentTimeMillis()}",
                filePath = file.absolutePath,
                durationMs = duration,
                timestamp = System.currentTimeMillis(),
                amplitudes = amplitudes.toList()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun getMaxAmplitude(): Int {
        return try {
            mediaRecorder?.maxAmplitude ?: 0
        } catch (e: Exception) {
            0
        }
    }

    override fun captureAmplitude() {
        val amplitude = getMaxAmplitude()
        amplitudes.add(amplitude)
    }

    override fun release() {
        mediaRecorder?.release()
        mediaRecorder = null
    }

    private fun MediaRecorder.setupRecorder(file: File) {
        setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setAudioSamplingRate(48000)      // Studio quality
        setAudioEncodingBitRate(192000)  // Near-lossless
        setAudioChannels(1)
        setOutputFile(file.absolutePath)
        prepare()
        start()
    }

}

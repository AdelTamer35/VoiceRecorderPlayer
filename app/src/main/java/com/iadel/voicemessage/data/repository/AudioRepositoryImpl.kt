package com.iadel.voicemessage.data.repository

import com.iadel.voicemessage.data.local.VoiceRecordingDao
import com.iadel.voicemessage.data.local.VoiceRecordingEntity
import com.iadel.voicemessage.utils.AudioPlayer
import com.iadel.voicemessage.utils.AudioRecorder
import kotlinx.coroutines.flow.Flow
import java.io.File

class AudioRepositoryImpl(
    private val audioRecorder: AudioRecorder,
    private val audioPlayer: AudioPlayer,
    private val recordingDao: VoiceRecordingDao
) : AudioRepository {

    override fun getAllRecordings(): Flow<List<VoiceRecordingEntity>> {
        return recordingDao.getAllRecordings()
    }

    override suspend fun saveRecording(recording: VoiceRecordingEntity) {
        recordingDao.insertRecording(recording)
    }

    override suspend fun deleteRecording(recording: VoiceRecordingEntity) {
        val file = File(recording.filePath)
        if (file.exists()) {
            file.delete()
        }
        recordingDao.deleteRecording(recording)
    }

    override fun release() {
        audioRecorder.release()
        audioPlayer.release()
    }
}

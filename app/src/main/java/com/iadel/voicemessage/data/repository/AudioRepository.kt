package com.iadel.voicemessage.data.repository

import com.iadel.voicemessage.data.local.VoiceRecordingEntity
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    fun getAllRecordings(): Flow<List<VoiceRecordingEntity>>
    suspend fun saveRecording(recording: VoiceRecordingEntity)
    suspend fun deleteRecording(recording: VoiceRecordingEntity)
    fun release()
}
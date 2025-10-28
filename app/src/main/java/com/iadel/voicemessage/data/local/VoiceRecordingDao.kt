package com.iadel.voicemessage.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceRecordingDao {
    @Query("SELECT * FROM voice_recordings ORDER BY timestamp DESC")
    fun getAllRecordings(): Flow<List<VoiceRecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecording(recording: VoiceRecordingEntity)

    @Delete
    suspend fun deleteRecording(recording: VoiceRecordingEntity)

    @Query("SELECT * FROM voice_recordings WHERE id = :id")
    suspend fun getRecordingById(id: String): VoiceRecordingEntity?
}
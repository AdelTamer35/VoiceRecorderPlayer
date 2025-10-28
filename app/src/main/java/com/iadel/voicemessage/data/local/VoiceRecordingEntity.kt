package com.iadel.voicemessage.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voice_recordings")
data class VoiceRecordingEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val filePath: String,
    val durationMs: Long,
    val timestamp: Long,
    val amplitudes: List<Int> = emptyList()
)
package com.iadel.voicemessage.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [VoiceRecordingEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class VoiceRecordingDatabase : RoomDatabase() {
    abstract fun voiceRecordingDao(): VoiceRecordingDao
}
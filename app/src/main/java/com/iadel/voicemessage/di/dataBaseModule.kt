package com.iadel.voicemessage.di

import androidx.room.Room
import com.iadel.voicemessage.data.local.VoiceRecordingDatabase
import org.koin.dsl.module

val dataBaseModule = module {
    single {
        Room.databaseBuilder(
            get(),
            VoiceRecordingDatabase::class.java,
            "voice_recording_database"
        ).build()
    }

    single { get<VoiceRecordingDatabase>().voiceRecordingDao() }
}
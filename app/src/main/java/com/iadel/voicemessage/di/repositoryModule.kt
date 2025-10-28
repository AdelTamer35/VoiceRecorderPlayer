package com.iadel.voicemessage.di

import com.iadel.voicemessage.data.repository.AudioRepository
import com.iadel.voicemessage.data.repository.AudioRepositoryImpl
import org.koin.dsl.module

val repositoryModule = module {
    single<AudioRepository> {
        AudioRepositoryImpl(
            audioRecorder = get(),
            audioPlayer = get(),
            recordingDao = get()
        )
    }
}
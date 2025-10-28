package com.iadel.voicemessage.di

import com.iadel.voicemessage.utils.AudioPlayerImpl
import com.iadel.voicemessage.utils.AudioRecorderImpl
import com.iadel.voicemessage.utils.AudioPlayer
import com.iadel.voicemessage.utils.AudioRecorder
import org.koin.dsl.module

val mediaModule = module {
    single<AudioRecorder> { AudioRecorderImpl(get()) }

    single<AudioPlayer> { AudioPlayerImpl() }
}
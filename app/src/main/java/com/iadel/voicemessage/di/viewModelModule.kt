package com.iadel.voicemessage.di

import com.iadel.voicemessage.ui.screen.RecordingViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel {
        RecordingViewModel(
            repository = get(),
            audioPlayer = get(),
            audioRecorder = get()
        )
    }
}
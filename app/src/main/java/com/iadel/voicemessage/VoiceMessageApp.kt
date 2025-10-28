package com.iadel.voicemessage

import android.app.Application
import com.iadel.voicemessage.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class VoiceMessageApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@VoiceMessageApp)
            modules(appModule)
        }
    }
}
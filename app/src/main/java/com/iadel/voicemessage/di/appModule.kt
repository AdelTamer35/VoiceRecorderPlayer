package com.iadel.voicemessage.di

import org.koin.dsl.module

val appModule = module {
    includes(dataBaseModule, mediaModule, repositoryModule, viewModelModule)
}
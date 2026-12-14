package com.example.footballdigest

import android.app.Application
import com.example.footballdigest.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class FootballDigestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@FootballDigestApplication)
            modules(appModule)
        }
    }
}
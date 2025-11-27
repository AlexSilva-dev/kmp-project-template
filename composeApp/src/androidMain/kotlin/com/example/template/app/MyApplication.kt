package com.example.template.app

import android.app.Application
import com.example.template.app.initializations.KoinInit
import org.koin.android.ext.koin.androidContext

class MyApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        KoinInit.execute {
            androidContext(this@MyApplication)
        }
    }
}
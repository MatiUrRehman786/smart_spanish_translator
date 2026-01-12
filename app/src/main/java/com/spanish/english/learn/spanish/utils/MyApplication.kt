package com.spanish.english.learn.spanish.utils

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        instance = this@MyApplication
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }
    companion object {
        private var instance: MyApplication? = null
        fun getContext(): MyApplication {
            return instance!!
        }
    }
}
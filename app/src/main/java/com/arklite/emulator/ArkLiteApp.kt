package com.arklite.emulator

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ArkLiteApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any application-wide components here
    }
}

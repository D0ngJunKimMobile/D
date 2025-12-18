package com.daangn.app

import android.app.Application
import com.daangn.dilo.Dilo
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DaangnProjectApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        Dilo.initialize(this)
    }
}
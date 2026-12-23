package com.phantom.shadowvoice

import android.app.Application

class ShadowApp : Application() {
    companion object {
        lateinit var instance: ShadowApp
            private set
    }
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}

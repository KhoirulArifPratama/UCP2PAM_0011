package com.example.ternakku

import android.app.Application
import com.example.ternakku.di.ServiceLocator

class TernakKuApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}

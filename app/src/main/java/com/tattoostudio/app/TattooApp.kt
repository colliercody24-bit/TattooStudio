package com.tattoostudio.app

import android.app.Application
import com.tattoostudio.app.data.db.AppDatabase

class TattooApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: TattooApp
            private set
    }
}

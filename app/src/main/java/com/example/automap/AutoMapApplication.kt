package com.example.automap

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class AutoMapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MapKitFactory.setApiKey(BuildConfig.MAPKIT_API_KEY)
    }
}
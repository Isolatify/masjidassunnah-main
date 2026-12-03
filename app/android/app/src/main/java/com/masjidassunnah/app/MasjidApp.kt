package com.masjidassunnah.app

import android.app.Application
import com.masjidassunnah.app.data.DiskCache

/** Application entry point: opens the on-disk cache before any screen asks for it. */
class MasjidApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DiskCache.init(this)
    }
}

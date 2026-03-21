package com.example.skeleton

import android.app.Application
import com.example.skeleton.Model.Room.NoteDatabase
import timber.log.Timber

class RoomApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Using "lazy" means the database is only created when it's first needed.
        val database: NoteDatabase by lazy { NoteDatabase.Companion.getDatabase(this) }

        // This is the "Professional" way:
        // Only plant the DebugTree if the app is in Debug mode.
        // This ensures your logs NEVER show up in the Play Store version.
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}

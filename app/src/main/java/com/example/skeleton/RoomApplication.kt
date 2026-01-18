package com.example.skeleton

import android.app.Application
import com.example.skeleton.Model.Room.NoteDatabase

class RoomApplication : Application() {
    // Using "lazy" means the database is only created when it's first needed.
    val database: NoteDatabase by lazy { NoteDatabase.Companion.getDatabase(this) }
}

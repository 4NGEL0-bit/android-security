package com.student.securenotes

import android.app.Application
import com.student.securenotes.data.database.NoteDatabase

class MyApp : Application() {

    val database: NoteDatabase by lazy {
        NoteDatabase.getDatabase(this)
    }

    val repository: NotesRepository by lazy {
        NotesRepository(database.noteDao())
    }
}
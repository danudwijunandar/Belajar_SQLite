package com.example.belajarsqlite.helper

import android.database.Cursor
import com.example.belajarsqlite.db.DatabaseContract.NoteColumns.Companion.CONTENT
import com.example.belajarsqlite.db.DatabaseContract.NoteColumns.Companion.DATE
import com.example.belajarsqlite.db.DatabaseContract.NoteColumns.Companion.TITLE
import com.example.belajarsqlite.db.DatabaseContract.NoteColumns.Companion._ID
import com.example.belajarsqlite.entity.Note

object MappingHelper {
    fun mapCursorToArrayList(notesCursor: Cursor?): ArrayList<Note> {
        val notesList = ArrayList<Note>()
        notesCursor?.apply {
            while (moveToNext()) {
                val id = getInt(getColumnIndexOrThrow(_ID))
                val title = getString(getColumnIndexOrThrow(TITLE))
                val description = getString(getColumnIndexOrThrow(CONTENT))
                val date = getString(getColumnIndexOrThrow(DATE))
                notesList.add(Note(id, title, description, date))
            }
        }
        return notesList
    }
}


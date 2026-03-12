package com.example.belajarsqlite.db

import android.provider.BaseColumns

internal class DatabaseContract {
    class NoteColumns : BaseColumns {
        companion object {
            const val TABLE_NAME = "note"
            const val _ID = "_id"
            const val TITLE = "title"
            const val CONTENT = "content"
            const val DATE = "date"
        }
    }
}
package com.example.belajarsqlite.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Note(
    var id: Int = 0,
    var title: String? = null,
    var content: String? = null,
    var date: String? = null
) : Parcelable {
}
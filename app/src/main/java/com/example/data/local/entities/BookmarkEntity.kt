package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val snippet: String,
    val fullContent: String,
    val category: String, // Exam, Clinical, Viva, Textbook
    val sourceCitation: String,
    val timestamp: Long = System.currentTimeMillis()
)

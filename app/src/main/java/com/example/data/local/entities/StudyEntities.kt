package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_history")
data class StudyHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prompt: String,
    val response: String,
    val mode: String, // Chat, Exam, Clinical, Viva, Revision
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val question: String,
    val answer: String,
    val category: String, // Anatomy, Pathology, Pharmacology, Prosthodontics, Endodontics, Orthodontics, Periodontics
    val mnemonic: String = "",
    val highYield: Boolean = true,
    val intervalDays: Int = 1,
    val isMastered: Boolean = false
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,
    val tags: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topic: String,
    val score: Int,
    val totalQuestions: Int,
    val xpEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_kb")
data class CustomKbEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val title: String,
    val contentSnippet: String,
    val author: String,
    val pageCount: Int,
    val isIndexed: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_streak")
data class UserStreakEntity(
    @PrimaryKey val id: Int = 1,
    val currentStreakDays: Int = 7,
    val totalXp: Int = 1250,
    val levelTitle: String = "MDS Scholar",
    val lastActiveTimestamp: Long = System.currentTimeMillis()
)

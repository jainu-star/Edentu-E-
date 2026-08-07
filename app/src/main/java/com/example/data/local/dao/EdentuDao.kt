package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.BookmarkEntity
import com.example.data.local.entities.CustomKbEntity
import com.example.data.local.entities.FlashcardEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.QuizResultEntity
import com.example.data.local.entities.StudyHistoryEntity
import com.example.data.local.entities.UserStreakEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EdentuDao {

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkEntity)

    // History
    @Query("SELECT * FROM study_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<StudyHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: StudyHistoryEntity)

    @Query("DELETE FROM study_history")
    suspend fun clearHistory()

    // Flashcards
    @Query("SELECT * FROM flashcards ORDER BY isMastered ASC, id DESC")
    fun getAllFlashcards(): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(flashcard: FlashcardEntity)

    @Update
    suspend fun updateFlashcard(flashcard: FlashcardEntity)

    // Notes
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    // Quiz Results
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun getAllQuizResults(): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)

    // Custom KB (Admin uploaded documents)
    @Query("SELECT * FROM custom_kb ORDER BY timestamp DESC")
    fun getAllCustomKb(): Flow<List<CustomKbEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomKb(kb: CustomKbEntity)

    @Delete
    suspend fun deleteCustomKb(kb: CustomKbEntity)

    // Streak & XP
    @Query("SELECT * FROM user_streak WHERE id = 1")
    fun getUserStreak(): Flow<UserStreakEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserStreak(streak: UserStreakEntity)
}

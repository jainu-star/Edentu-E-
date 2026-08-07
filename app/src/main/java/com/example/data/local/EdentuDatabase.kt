package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.EdentuDao
import com.example.data.local.entities.BookmarkEntity
import com.example.data.local.entities.CustomKbEntity
import com.example.data.local.entities.FlashcardEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.QuizResultEntity
import com.example.data.local.entities.StudyHistoryEntity
import com.example.data.local.entities.UserStreakEntity

@Database(
    entities = [
        BookmarkEntity::class,
        StudyHistoryEntity::class,
        FlashcardEntity::class,
        NoteEntity::class,
        QuizResultEntity::class,
        CustomKbEntity::class,
        UserStreakEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EdentuDatabase : RoomDatabase() {

    abstract fun edentuDao(): EdentuDao

    companion object {
        @Volatile
        private var INSTANCE: EdentuDatabase? = null

        fun getDatabase(context: Context): EdentuDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EdentuDatabase::class.java,
                    "edentu_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

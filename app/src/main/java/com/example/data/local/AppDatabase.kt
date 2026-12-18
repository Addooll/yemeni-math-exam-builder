package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BankQuestionEntity::class,
        SavedDocumentEntity::class,
        LessonPrepEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bankQuestionDao(): BankQuestionDao
    abstract fun savedDocumentDao(): SavedDocumentDao
    abstract fun lessonPrepDao(): LessonPrepDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "yemeni_math_exam_builder.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

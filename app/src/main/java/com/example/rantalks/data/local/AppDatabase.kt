package com.example.rantalks.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.rantalks.data.model.Question

@Database(entities = [Question::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
}

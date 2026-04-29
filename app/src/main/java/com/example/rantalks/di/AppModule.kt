package com.example.rantalks.di

import android.content.Context
import androidx.room.Room
import com.example.rantalks.data.local.AppDatabase
import com.example.rantalks.data.local.QuestionDao
import com.example.rantalks.data.repository.QuestionRepository
import com.example.rantalks.data.repository.QuestionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindQuestionRepository(
        questionRepositoryImpl: QuestionRepositoryImpl
    ): QuestionRepository

    companion object {
        @Provides
        @Singleton
        fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "jenga_database"
            ).fallbackToDestructiveMigration().build()
        }

        @Provides
        fun provideQuestionDao(database: AppDatabase): QuestionDao {
            return database.questionDao()
        }
    }
}

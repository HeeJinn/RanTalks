package com.example.rantalks.data.local

import androidx.room.*
import com.example.rantalks.data.model.Question
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE number = :number")
    suspend fun getQuestion(number: Int): Question?

    @Query("SELECT * FROM questions ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomQuestion(): Question?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    @Query("SELECT * FROM questions ORDER BY number ASC")
    fun getAllQuestions(): Flow<List<Question>>

    @Query("DELETE FROM questions")
    suspend fun deleteAllQuestions()

    @Delete
    suspend fun deleteQuestion(question: Question)
}

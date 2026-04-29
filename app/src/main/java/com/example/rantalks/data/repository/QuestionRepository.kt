package com.example.rantalks.data.repository

import com.example.rantalks.data.local.QuestionDao
import com.example.rantalks.data.model.Question
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface QuestionRepository {
    suspend fun getQuestion(number: Int): Question?
    suspend fun getRandomQuestion(): Question?
    suspend fun insertQuestion(question: Question)
    suspend fun insertQuestions(questions: List<Question>)
    fun getAllQuestions(): Flow<List<Question>>
    suspend fun deleteAllQuestions()
    suspend fun deleteQuestion(question: Question)
}

@Singleton
class QuestionRepositoryImpl @Inject constructor(
    private val questionDao: QuestionDao
) : QuestionRepository {

    override suspend fun getQuestion(number: Int): Question? {
        return questionDao.getQuestion(number)
    }

    override suspend fun getRandomQuestion(): Question? {
        return questionDao.getRandomQuestion()
    }

    override suspend fun insertQuestion(question: Question) {
        questionDao.insertQuestion(question)
    }

    override suspend fun insertQuestions(questions: List<Question>) {
        questionDao.insertQuestions(questions)
    }

    override fun getAllQuestions(): Flow<List<Question>> {
        return questionDao.getAllQuestions()
    }

    override suspend fun deleteAllQuestions() {
        questionDao.deleteAllQuestions()
    }

    override suspend fun deleteQuestion(question: Question) {
        questionDao.deleteQuestion(question)
    }
}

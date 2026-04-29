package com.example.rantalks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rantalks.data.model.Question
import com.example.rantalks.data.model.QuestionCategory
import com.example.rantalks.data.repository.QuestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JengaUiState(
    val currentQuestion: Question? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val allQuestions: List<Question> = emptyList(),
    val filteredQuestions: List<Question> = emptyList(),
    val searchQuery: String = "",
    val selectedNumbers: Set<Int> = emptySet()
)

@HiltViewModel
class JengaViewModel @Inject constructor(
    private val repository: QuestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JengaUiState())
    val uiState: StateFlow<JengaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllQuestions().collect { questions ->
                _uiState.update { it.copy(allQuestions = questions) }
                filterQuestions()
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        filterQuestions()
    }

    private fun filterQuestions() {
        val state = _uiState.value
        val filtered = if (state.searchQuery.isBlank()) {
            state.allQuestions
        } else {
            state.allQuestions.filter {
                it.text.contains(state.searchQuery, ignoreCase = true) ||
                it.number.toString().contains(state.searchQuery) ||
                it.category.contains(state.searchQuery, ignoreCase = true)
            }
        }
        _uiState.update { it.copy(filteredQuestions = filtered) }
    }

    fun loadQuestion(number: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val question = repository.getQuestion(number)
            if (question != null) {
                _uiState.update { it.copy(currentQuestion = question, isLoading = false) }
            } else {
                val randomQuestion = repository.getRandomQuestion()
                if (randomQuestion != null) {
                    _uiState.update { it.copy(
                        currentQuestion = randomQuestion.copy(text = "Number $number not found. Here's a random one: ${randomQuestion.text}"),
                        isLoading = false
                    ) }
                } else {
                    _uiState.update { it.copy(
                        currentQuestion = Question(0, "No questions available. Please add some in settings!"),
                        isLoading = false
                    ) }
                }
            }
        }
    }

    fun addQuestion(number: Int, text: String, category: String = QuestionCategory.UNKNOWN.displayName) {
        viewModelScope.launch {
            repository.insertQuestion(Question(number, text, category))
        }
    }

    fun bulkImport(pastedText: String) {
        viewModelScope.launch {
            val lines = pastedText.split("\n").filter { it.isNotBlank() }
            val newQuestions = mutableListOf<Question>()
            
            val currentMax = _uiState.value.allQuestions.maxOfOrNull { it.number } ?: 0
            var nextNumber = currentMax + 1

            lines.forEach { line ->
                val categoryRegex = """^\[(.*?)]\s*(.*)$""".toRegex()
                val numberRegex = """^(\d+)[\s.:]+(.*)$""".toRegex()
                
                var workingLine = line.trim()
                var category = QuestionCategory.UNKNOWN.displayName
                
                val catMatch = categoryRegex.find(workingLine)
                if (catMatch != null) {
                    category = catMatch.groupValues[1].trim()
                    workingLine = catMatch.groupValues[2].trim()
                }

                val numMatch = numberRegex.find(workingLine)
                if (numMatch != null) {
                    val number = numMatch.groupValues[1].toInt()
                    val text = numMatch.groupValues[2].trim()
                    newQuestions.add(Question(number, text, category))
                } else {
                    newQuestions.add(Question(nextNumber++, workingLine, category))
                }
            }
            
            if (newQuestions.isNotEmpty()) {
                repository.insertQuestions(newQuestions)
            }
        }
    }

    fun toggleSelection(number: Int) {
        _uiState.update { state ->
            val newSelected = if (state.selectedNumbers.contains(number)) {
                state.selectedNumbers - number
            } else {
                state.selectedNumbers + number
            }
            state.copy(selectedNumbers = newSelected)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedNumbers = emptySet()) }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            val selected = _uiState.value.selectedNumbers
            _uiState.value.allQuestions.filter { it.number in selected }.forEach {
                repository.deleteQuestion(it)
            }
            clearSelection()
        }
    }
    
    fun deleteQuestion(question: Question) {
        viewModelScope.launch {
            repository.deleteQuestion(question)
        }
    }

    fun clearAllQuestions() {
        viewModelScope.launch {
            repository.deleteAllQuestions()
        }
    }

    fun clearQuestion() {
        _uiState.update { it.copy(currentQuestion = null) }
    }
}

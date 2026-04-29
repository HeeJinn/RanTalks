package com.example.rantalks.data.model

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QuestionCategory(val displayName: String, val color: Color) {
    FUNNY("Funny", Color(0xFFFFD54F)), // Amber
    DEEP("Deep", Color(0xFF81C784)),  // Green
    DARE("Dare", Color(0xFFE57373)),  // Red
    RANDOM("Random", Color(0xFF64B5F6)), // Blue
    UNKNOWN("Unknown", Color(0xFFBDBDBD)); // Grey

    companion object {
        fun fromString(value: String): QuestionCategory {
            return entries.find { it.displayName.equals(value, ignoreCase = true) } ?: UNKNOWN
        }
    }
}

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey val number: Int,
    val text: String,
    val category: String = QuestionCategory.UNKNOWN.displayName
)

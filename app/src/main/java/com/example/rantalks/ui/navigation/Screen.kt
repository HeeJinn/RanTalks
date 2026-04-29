package com.example.rantalks.ui.navigation

sealed class Screen(val route: String) {
    object Input : Screen("input_screen")
    object Manage : Screen("manage_screen")
    object List : Screen("questions_list_screen")
    object Question : Screen("question_screen/{number}") {
        fun createRoute(number: Int) = "question_screen/$number"
    }
}

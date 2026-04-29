package com.example.rantalks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.rantalks.ui.navigation.NavGraph
import com.example.rantalks.ui.theme.RanTalksTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RanTalksTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}

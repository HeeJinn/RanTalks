package com.example.rantalks.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rantalks.data.model.QuestionCategory
import com.example.rantalks.ui.viewmodel.JengaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionScreen(
    number: Int,
    viewModel: JengaViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(number) {
        viewModel.loadQuestion(number)
    }

    val category = uiState.currentQuestion?.let { QuestionCategory.fromString(it.category) } ?: QuestionCategory.UNKNOWN
    val surfaceColor by animateColorAsState(
        category.color.copy(alpha = 0.9f),
        label = "CardColor"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Question #$number") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = uiState.currentQuestion,
                transitionSpec = {
                    (fadeIn() + scaleIn()).togetherWith(fadeOut() + scaleOut())
                },
                label = "QuestionAnimation"
            ) { question ->
                if (question != null) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .aspectRatio(1f),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.elevatedCardColors(containerColor = surfaceColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(32.dp)
                                .fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = category.displayName.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Black.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Text(
                                text = question.text,
                                style = MaterialTheme.typography.displaySmall,
                                textAlign = TextAlign.Center,
                                color = Color.Black,
                                lineHeight = 40.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else if (uiState.isLoading) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

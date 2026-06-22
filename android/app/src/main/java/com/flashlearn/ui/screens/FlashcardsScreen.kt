package com.flashlearn.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.ReviewDifficulty
import com.flashlearn.ui.common.UiState
import com.flashlearn.viewmodel.FlashcardsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FlashcardsScreen(
    category: Category,
    viewModel: FlashcardsViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var isFlipped by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        tts = TextToSpeech(context) { }
        onDispose {
            tts?.stop()
            tts?.shutdown()
            viewModel.flushSession()
        }
    }

    LaunchedEffect(category) {
        viewModel.loadFlashcards(category)
        isFlipped = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category.displayName) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.flushSession()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val uiState = state) {
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> Text(uiState.message, color = MaterialTheme.colorScheme.error)
                is UiState.Success -> {
                    val data = uiState.data
                    if (data.cards.isEmpty()) {
                        Text("No flashcards available for this category")
                    } else {
                        val card = data.cards[data.currentIndex]
                        val isFavorite = data.favoriteIds.contains(card.wordId)
                        val displayText = if (isFlipped) card.backText else card.frontText

                        LaunchedEffect(data.currentIndex) {
                            isFlipped = false
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${data.currentIndex + 1} / ${data.cards.size}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                AssistChip(
                                    onClick = {},
                                    label = { Text(card.masteryLevel) }
                                )
                            }

                            FlipCard(
                                frontText = card.frontText,
                                backText = card.backText,
                                isFlipped = isFlipped,
                                onFlip = { isFlipped = !isFlipped }
                            )

                            IconButton(onClick = {
                                tts?.speak(displayText, TextToSpeech.QUEUE_FLUSH, null, null)
                            }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Speak")
                            }

                            if (isFlipped) {
                                Text(
                                    text = "How well did you know it?",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(onClick = {
                                        viewModel.submitReview(ReviewDifficulty.HARD)
                                        isFlipped = false
                                    }) { Text("Hard") }
                                    Button(onClick = {
                                        viewModel.submitReview(ReviewDifficulty.GOOD)
                                        isFlipped = false
                                    }) { Text("Good") }
                                    Button(onClick = {
                                        viewModel.submitReview(ReviewDifficulty.EASY)
                                        isFlipped = false
                                    }) { Text("Easy") }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = {
                                    isFlipped = false
                                    viewModel.previousCard()
                                }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Previous")
                                }

                                IconButton(onClick = { viewModel.toggleFavorite() }) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                IconButton(onClick = {
                                    isFlipped = false
                                    viewModel.nextCard()
                                }) {
                                    Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                                }
                            }

                            Text(
                                text = if (isFlipped) "Rate then continue" else "Tap card to flip",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlipCard(
    frontText: String,
    backText: String,
    isFlipped: Boolean,
    onFlip: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "flip"
    )

    Card(
        onClick = onFlip,
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 8f * density
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (rotation <= 90f) {
                FlashcardFace(text = frontText)
            } else {
                FlashcardFace(
                    text = backText,
                    modifier = Modifier.graphicsLayer { rotationY = 180f }
                )
            }
        }
    }
}

@Composable
private fun FlashcardFace(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp
        ),
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp)
    )
}

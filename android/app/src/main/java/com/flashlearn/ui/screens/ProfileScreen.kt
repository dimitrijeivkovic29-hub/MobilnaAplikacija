package com.flashlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.flashlearn.domain.model.Language
import com.flashlearn.ui.common.UiState
import com.flashlearn.ui.components.ActivityBarChart
import com.flashlearn.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val userState by viewModel.userState.collectAsState()
    val statsState by viewModel.statsState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val logoutComplete by viewModel.logoutComplete.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(logoutComplete) {
        if (logoutComplete) onLogout()
    }

    LaunchedEffect(saveState) {
        when (val state = saveState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar("Profile saved")
                viewModel.clearSaveState()
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearSaveState()
            }
            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = userState) {
            is UiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Text(state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(24.dp))
            }
            is UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val statsSuccess = statsState as? UiState.Success<com.flashlearn.domain.model.UserStats>
                    if (statsSuccess != null) {
                        val stats = statsSuccess.data
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Statistics", style = MaterialTheme.typography.titleMedium)
                                Text("Current streak: ${stats.currentStreak} days")
                                Text("Best streak: ${stats.longestStreak} days")
                                Text("Total reviewed: ${stats.totalCardsReviewed}")
                                Text("Mastered: ${stats.wordsMastered} · Learning: ${stats.wordsLearning}")
                                Text("Due today: ${stats.dueCardsToday}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Last 7 days", style = MaterialTheme.typography.labelLarge)
                                ActivityBarChart(activities = stats.last7Days)
                            }
                        }
                    }

                    Text("Edit profile", style = MaterialTheme.typography.titleLarge)

                    OutlinedTextField(
                        value = formState.username,
                        onValueChange = viewModel::updateUsername,
                        label = { Text("Username") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = saveState !is UiState.Loading
                    )
                    OutlinedTextField(
                        value = formState.email,
                        onValueChange = viewModel::updateEmail,
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        enabled = saveState !is UiState.Loading
                    )
                    OutlinedTextField(
                        value = formState.newPassword,
                        onValueChange = viewModel::updateNewPassword,
                        label = { Text("New password") },
                        placeholder = { Text("Leave empty to keep current") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        enabled = saveState !is UiState.Loading
                    )

                    Text("Learning language (flashcards)", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Language.entries.forEach { language ->
                            FilterChip(
                                selected = formState.language == language,
                                onClick = { viewModel.updateLanguage(language) },
                                label = { Text(language.displayName) },
                                enabled = saveState !is UiState.Loading
                            )
                        }
                    }

                    Text("Daily goal: ${formState.dailyGoal} cards", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = formState.dailyGoal.toFloat(),
                        onValueChange = { viewModel.updateDailyGoal(it.toInt()) },
                        valueRange = 5f..50f,
                        steps = 8,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Favorites: ${formState.favoriteCount}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (saveState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        Button(
                            onClick = { viewModel.saveProfile() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save changes")
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}

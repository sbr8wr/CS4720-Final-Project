package edu.virginia.cs4720.finalproject.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    viewModel: CreatePostViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    var restaurantName by remember { mutableStateOf("") }
    var reviewText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("The Corner") }
    var rating by remember { mutableStateOf(4f) }

    val categories =
        listOf("The Corner", "Elliewood", "Downtown Mall", "On-Grounds", "North Grounds")
    val uiState by viewModel.uiState.collectAsState()

    // Automatically Go to Home When Post Is Created
    LaunchedEffect(uiState) {
        if (uiState is CreatePostUIState.Success) {
            onBackClick()
        }
    }

    // UI
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New UVA Food Review") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Restaurant Name Input Text Field
            OutlinedTextField(
                value = restaurantName,
                onValueChange = { restaurantName = it },
                label = { Text("Restaurant Name (e.g., Boylan Heights)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Location Input Text Field
            Text("Location Area", style = MaterialTheme.typography.bodyMedium)
            // Changed From Row to FlowRow, allows categories to wrap onto a second line if there are a lot.
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            // Review Input Text Field
            OutlinedTextField(
                value = reviewText,
                onValueChange = { reviewText = it },
                label = { Text("What did you order? How was it?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            // Rating Text Slider
            Text(
                "Overall Rating: ${rating.toInt()} / 5 Stars",
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = rating,
                onValueChange = { rating = it },
                valueRange = 1f..5f,
                steps = 3
            )

            // Error Display
            if (uiState is CreatePostUIState.Error) {
                Text(
                    text = (uiState as CreatePostUIState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Publish Button
            Button(
                onClick = {
                    viewModel.createPost(restaurantName, reviewText, selectedCategory, rating)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState !is CreatePostUIState.Loading
            ) {
                if (uiState is CreatePostUIState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Publish Review")
                }
            }
        }
    }
}
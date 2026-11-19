package edu.virginia.cs4720.finalproject.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel


// OptIn is to help prevent errors during the basic set up, once ViewModel and Event Flow is properly built, will be removed.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    // Screen Switch Events
    viewModel: HomeViewModel = viewModel(),
    onCreatePostClick: () -> Unit,
    onSearchClick: () -> Unit,
    onPostClick: (String) -> Unit
) {
//    // Placeholder
//    val mockPostIds = listOf("post_101", "post_102", "post_103")
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UVA Restaurant Feed") },
                actions = {
                    // Search Bar
                    TextButton(onClick = onSearchClick) {
                        Text("Search")
                    }
                }
            )
        },
        floatingActionButton = {
            // Create Post Button
            FloatingActionButton(onClick = onCreatePostClick) {
                Text("+")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            when (val state = uiState) {
                is HomeUIState.Loading -> {
                    // Loading Indicator While Updating
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is HomeUIState.Error -> {
                    Text(
                        text = "Error loading posts: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is HomeUIState.Success -> {
                    if (state.posts.isEmpty()) {
                        // Empty State
                        Text(
                            text = "No reviews yet! Tap + to add the first UVA spot.",
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.posts) { post ->
                                Card(
                                    onClick = { onPostClick(post.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = post.restaurantName,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = post.reviewText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
package edu.virginia.cs4720.finalproject.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// OptIn is to help prevent errors during the basic set up, once ViewModel and Event Flow is properly built, will be removed.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    // Screen Switch Events
    onCreatePostClick: () -> Unit,
    onSearchClick: () -> Unit,
    onPostClick: (String) -> Unit
) {
    // Placeholder
    val mockPostIds = listOf("post_101", "post_102", "post_103")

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Recent Community Recommendations",
                style = MaterialTheme.typography.titleMedium
            )

            // LazyColumn acting as Feed Container Placeholder
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mockPostIds) { postId ->
                    Card(
                        onClick = { onPostClick(postId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Restaurant Review ($postId)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap to view full details and comments...",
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
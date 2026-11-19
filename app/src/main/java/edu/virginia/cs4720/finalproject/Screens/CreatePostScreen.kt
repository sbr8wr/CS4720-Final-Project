package edu.virginia.cs4720.finalproject.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    // Create Post Event
    onPostUploaded: () -> Unit
) {
    // Placeholder
    var restaurantName by remember { mutableStateOf("") }
    var reviewText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Recommendation") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Share a UVA Spot",
                style = MaterialTheme.typography.headlineSmall
            )

            // Restaurant Name Input Text Field
            OutlinedTextField(
                value = restaurantName,
                onValueChange = { restaurantName = it },
                label = { Text("Restaurant Name") },
                modifier = Modifier.fillMaxWidth()
            )

            // Review / Description Input Text Field
            OutlinedTextField(
                value = reviewText,
                onValueChange = { reviewText = it },
                label = { Text("Your Review / Thoughts") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Submit Button (Triggers Navigation to Home)
            Button(
                onClick = onPostUploaded,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Post")
            }
        }
    }

}
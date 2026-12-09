package edu.virginia.cs4720.finalproject.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import edu.virginia.cs4720.finalproject.DataStorage.Post
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToDetails: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    val currentUserId = viewModel.currentUserId ?: ""

    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val defaultRadius by viewModel.defaultRadiusMiles.collectAsState()
    val showMapByDefault by viewModel.showMapByDefault.collectAsState()

    var showPreferencesDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HoosHungry Feed", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(Icons.Default.Search, contentDescription = "Search Restaurants")
                    }
                    IconButton(onClick = { showPreferencesDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Preferences")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreate) {
                Icon(Icons.Default.Add, contentDescription = "Create Review")
            }
        }
    ) { paddingValues ->
        if (showPreferencesDialog) {
            PreferencesDialog(
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = { viewModel.toggleDarkTheme(it) },
                showMapByDefault = showMapByDefault,
                onToggleShowMapByDefault = { viewModel.setShowMapByDefault(it) },
                defaultRadiusMiles = defaultRadius,
                onRadiusChangeFinished = { viewModel.setDefaultRadiusMiles(it) },
                onDismiss = { showPreferencesDialog = false }
            )
        }

        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No reviews yet. Tap + to post the first one!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(posts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        currentUserId = currentUserId,
                        onLikeClick = { viewModel.toggleLike(post.id) },
                        onDislikeClick = { viewModel.toggleDislike(post.id) },
                        onCardClick = { onNavigateToDetails(post.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferencesDialog(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    showMapByDefault: Boolean,
    onToggleShowMapByDefault: (Boolean) -> Unit,
    defaultRadiusMiles: Float,
    onRadiusChangeFinished: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var draftRadius by remember(defaultRadiusMiles) { mutableStateOf(defaultRadiusMiles) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Preferences", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onToggleDarkTheme
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Map by Default", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = showMapByDefault,
                        onCheckedChange = onToggleShowMapByDefault
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Default Search Radius: ${draftRadius.roundToInt()} miles",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Slider(
                        value = draftRadius,
                        onValueChange = { draftRadius = it.roundToInt().toFloat() },
                        onValueChangeFinished = { onRadiusChangeFinished(draftRadius) },
                        valueRange = 1f..20f,
                        steps = 19
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
fun PostCard(
    post: Post,
    currentUserId: String,
    onLikeClick: () -> Unit,
    onDislikeClick: () -> Unit,
    onCardClick: () -> Unit
) {
    val isLiked = post.likedBy.contains(currentUserId)
    val isDisliked = post.dislikedBy.contains(currentUserId)
    val decodedBitmap = remember(post.imageBase64) {
        ImageUtils.base64ToBitmap(post.imageBase64)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.restaurantName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (post.cuisine.isNotBlank()) {
                        Text(
                            text = post.cuisine,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "★".repeat(post.rating) + "☆".repeat(5 - post.rating),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap.asImageBitmap(),
                    contentDescription = "Food Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = post.reviewText,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "By ${post.authorEmail.substringBefore("@")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onLikeClick) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = "Like",
                            tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = "${post.likedBy.size}", style = MaterialTheme.typography.labelMedium)

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = onDislikeClick) {
                        Icon(
                            imageVector = Icons.Default.ThumbDown,
                            contentDescription = "Dislike",
                            tint = if (isDisliked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = "${post.dislikedBy.size}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
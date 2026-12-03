package edu.virginia.cs4720.finalproject.Screens

import android.location.Location
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: AppViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit
) {
    val context = LocalContext.current
    val posts by viewModel.posts.collectAsState()
    val currentUserId = viewModel.currentUserId ?: ""

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var maxDistanceMiles by rememberSaveable { mutableStateOf(5.0f) }

    // Toggle to show/hide the interactive map search picker
    var showMapPicker by rememberSaveable { mutableStateOf(false) }

    // Custom search center coordinates (defaults to user's live location or UVA Lawn)
    var searchLatitude by remember { mutableStateOf<Double?>(null) }
    var searchLongitude by remember { mutableStateOf<Double?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchUserLocation(context)
    }

    // Effective center coordinates for filtering
    val centerLat = searchLatitude ?: viewModel.userLatitude
    val centerLon = searchLongitude ?: viewModel.userLongitude

    // Filter posts by search query, keywords, and proximity from centerLat/centerLon
    val filteredPosts = remember(posts, searchQuery, maxDistanceMiles, centerLat, centerLon) {
        posts.filter { post ->
            val matchesQuery = post.restaurantName.contains(searchQuery, ignoreCase = true) ||
                    post.cuisine.contains(searchQuery, ignoreCase = true) ||
                    post.reviewText.contains(searchQuery, ignoreCase = true)

            // Calculate distance in miles using Android's Location class
            val results = FloatArray(1)
            Location.distanceBetween(
                centerLat, centerLon,
                post.latitude, post.longitude,
                results
            )
            val distanceInMiles = results[0] / 1609.34f
            val matchesProximity = post.latitude == 0.0 || distanceInMiles <= maxDistanceMiles

            matchesQuery && matchesProximity
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search & Proximity Filter", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showMapPicker = !showMapPicker }) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Toggle Map Pin",
                            tint = if (showMapPicker) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search restaurants, cuisine, keywords...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Optional Interactive Map Picker for Custom Search Center
            if (showMapPicker) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "Tap map to set search center location:",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                        LocationPickerMap(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            initialLatitude = centerLat,
                            initialLongitude = centerLon,
                            onLocationSelected = { lat, lon ->
                                searchLatitude = lat
                                searchLongitude = lon
                            }
                        )
                    }
                }
            }

            // Proximity Filter Slider
            Column {
                Text(
                    text = "Max Distance: ${maxDistanceMiles.toInt()} miles from search center",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = maxDistanceMiles,
                    onValueChange = { maxDistanceMiles = it },
                    valueRange = 1f..20f,
                    steps = 19
                )
            }

            HorizontalDivider()

            if (filteredPosts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No reviews match your search or distance filter.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredPosts, key = { it.id }) { post ->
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
}
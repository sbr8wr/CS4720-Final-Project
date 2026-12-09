package edu.virginia.cs4720.finalproject.Screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    viewModel: AppViewModel,
    editPostId: String?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditing = editPostId != null
    val coroutineScope = rememberCoroutineScope()

    var restaurantName by rememberSaveable { mutableStateOf("") }
    var cuisine by rememberSaveable { mutableStateOf("") }
    var reviewText by rememberSaveable { mutableStateOf("") }
    var rating by rememberSaveable { mutableStateOf(5) }
    var imageBase64 by rememberSaveable { mutableStateOf("") }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var showDropdown by remember { mutableStateOf(false) }

    // Location runtime permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.fetchUserLocation(context)
        } else {
            Toast.makeText(context, "Location permission is required to tag restaurants", Toast.LENGTH_SHORT).show()
        }
    }

    // Request location permissions on launch and load existing post if editing
    LaunchedEffect(Unit) {
        val fineLocationCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocationCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fineLocationCheck == PackageManager.PERMISSION_GRANTED || coarseLocationCheck == PackageManager.PERMISSION_GRANTED) {
            viewModel.fetchUserLocation(context)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        if (isEditing && editPostId != null) {
            val post = viewModel.posts.first().find { it.id == editPostId }
            if (post != null) {
                restaurantName = post.restaurantName
                cuisine = post.cuisine
                reviewText = post.reviewText
                rating = post.rating
                imageBase64 = post.imageBase64
                capturedBitmap = ImageUtils.base64ToBitmap(post.imageBase64)
            }
        }
    }

    // Camera launcher contract
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            imageBase64 = ImageUtils.bitmapToBase64(bitmap)
        }
    }

    // Gallery picker launcher contract (no extra permission needed for GetContent)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                capturedBitmap = bitmap
                imageBase64 = ImageUtils.bitmapToBase64(bitmap)
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Camera runtime permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission is required to take food photos", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Review" else "New UVA Food Review", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Tap map to tag review location:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LocationPickerMap(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            initialLatitude = viewModel.currentLatitude ?: 38.0293,
                            initialLongitude = viewModel.currentLongitude ?: -78.4767,
                            onLocationSelected = { lat, lon ->
                                viewModel.updateSelectedLocation(lat, lon)
                            }
                        )
                    }
                }
            }

            // Restaurant Name with non-blocking autocomplete suggestions
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = restaurantName,
                        onValueChange = { newValue ->
                            restaurantName = newValue
                            showDropdown = newValue.length >= 2
                            viewModel.searchRestaurants(newValue)
                        },
                        label = { Text("Restaurant Name (Charlottesville)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        trailingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = "GPS Tagged")
                        }
                    )

                    if (showDropdown && viewModel.restaurantSuggestions.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                viewModel.restaurantSuggestions.forEach { element ->
                                    val name = element.tags?.get("name") ?: "Unknown Restaurant"
                                    val type = element.tags?.get("cuisine") ?: "Restaurant"
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                restaurantName = name
                                                if (cuisine.isBlank() && type != "Restaurant") {
                                                    cuisine = type
                                                }
                                                showDropdown = false
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = type,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            }

            // Cuisine Tag
            item {
                OutlinedTextField(
                    value = cuisine,
                    onValueChange = { cuisine = it },
                    label = { Text("Cuisine / Category (e.g., Burgers, Thai)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Rating Selector (1 to 5 Stars)
            item {
                Column {
                    Text("Rating: $rating / 5 Stars", style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (i in 1..5) {
                            TextButton(onClick = { rating = i }) {
                                Text(
                                    text = if (i <= rating) "★" else "☆",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Camera capture & gallery upload buttons with preview
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (capturedBitmap != null) {
                        Image(
                            bitmap = capturedBitmap!!.asImageBitmap(),
                            contentDescription = "Selected Food Photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val permissionCheck = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                )
                                if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                                    cameraLauncher.launch(null)
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (capturedBitmap == null) "Take Photo" else "Retake")
                        }

                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Upload Photo")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload")
                        }
                    }
                }
            }

            // Review Text
            item {
                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    label = { Text("Write your review...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 5
                )
            }

            // Submit Button
            item {
                Button(
                    onClick = {
                        if (restaurantName.isBlank() || reviewText.isBlank()) {
                            Toast.makeText(context, "Please fill in the restaurant name and review", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        coroutineScope.launch {
                            if (isEditing && editPostId != null) {
                                viewModel.updatePost(
                                    postId = editPostId,
                                    restaurantName = restaurantName,
                                    cuisine = cuisine,
                                    reviewText = reviewText,
                                    rating = rating,
                                    imageBase64 = imageBase64,
                                    onSuccess = onNavigateBack
                                )
                            } else {
                                viewModel.createPost(
                                    restaurantName = restaurantName,
                                    cuisine = cuisine,
                                    reviewText = reviewText,
                                    rating = rating,
                                    imageBase64 = imageBase64,
                                    onSuccess = onNavigateBack
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isEditing) "Save Changes" else "Post Review")
                }
            }
        }
    }
}
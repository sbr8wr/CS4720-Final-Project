package edu.virginia.cs4720.finalproject.Screens

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import edu.virginia.cs4720.finalproject.DataStorage.FirestoreRepository
import edu.virginia.cs4720.finalproject.DataStorage.PhotonApiService
import edu.virginia.cs4720.finalproject.DataStorage.Post
import edu.virginia.cs4720.finalproject.DataStorage.RestaurantElement
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import edu.virginia.cs4720.finalproject.DataStorage.ThemePreferences

class AppViewModel( val themePreferences: ThemePreferences) : ViewModel() {
    private val repository = FirestoreRepository()

    // Auth states
    val currentUserId: String? get() = repository.currentUserId
    val currentUserEmail: String? get() = repository.currentUserEmail

    // Real-time posts stream from Firestore
    val posts: StateFlow<List<Post>> = repository.getPostsStream()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Restaurant search results from Overpass API
    var restaurantSuggestions by mutableStateOf<List<RestaurantElement>>(emptyList())
        private set

    var isSearchingRestaurants by mutableStateOf(false)
        private set

    // 1. Declare latitude and longitude state variables here
    var currentLatitude by mutableStateOf<Double?>(null)
        private set
    var currentLongitude by mutableStateOf<Double?>(null)
        private set

    // 2. Function to fetch GPS location using Android Location Services
    @SuppressLint("MissingPermission")
    fun fetchUserLocation(context: Context) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                currentLatitude = location.latitude
                currentLongitude = location.longitude
            }
        }
    }

    // User GPS location state
    var userLatitude by mutableStateOf(38.0336) // Default to UVA Lawn
        private set
    var userLongitude by mutableStateOf(-78.5080)
        private set

    // Helper function to update location from the map picker
    fun updateSelectedLocation(lat: Double, lon: Double) {
        currentLatitude = lat
        currentLongitude = lon
    }

    // Search Charlottesville restaurants via OpenStreetMap Overpass API
    private var searchJob: kotlinx.coroutines.Job? = null

    fun searchRestaurants(query: String) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            restaurantSuggestions = emptyList()
            isSearchingRestaurants = false
            return
        }

        searchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(300) // Wait briefly so typing stays smooth
            isSearchingRestaurants = true
            try {
                val response = PhotonApiService.instance.searchPlaces(
                    query = trimmed,
                    lat = currentLatitude ?: 38.0336,
                    lon = currentLongitude ?: -78.5080,
                    limit = 6
                )

                val foodCategories = setOf("restaurant", "cafe", "fast_food", "bar", "pub", "bakery", "ice_cream")

                restaurantSuggestions = response.features
                    .filter { feature ->
                        val name = feature.properties.name
                        val category = feature.properties.osm_value?.lowercase()
                        !name.isNullOrBlank() && (category in foodCategories || feature.properties.osm_key == "amenity")
                    }
                    .take(5)
                    .mapIndexed { index, feature ->
                        RestaurantElement(
                            id = index.toLong(),
                            lat = feature.geometry.coordinates.getOrNull(1),
                            lon = feature.geometry.coordinates.getOrNull(0),
                            tags = mapOf(
                                "name" to (feature.properties.name ?: ""),
                                "cuisine" to (feature.properties.osm_value ?: "Restaurant")
                            )
                        )
                    }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Search failed: ${e.localizedMessage}", e)
                restaurantSuggestions = emptyList()
            } finally {
                isSearchingRestaurants = false
            }
        }
    }

    // Post creation wrapper
    fun createPost(
        restaurantName: String,
        cuisine: String,
        reviewText: String,
        rating: Int,
        imageBase64: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                val lat = currentLatitude ?: 38.0293
                val lng = currentLongitude ?: -78.4767

                repository.createPost(
                    restaurantName = restaurantName,
                    cuisine = cuisine,
                    reviewText = reviewText,
                    rating = rating,
                    imageBase64 = imageBase64,
                    latitude = lat,
                    longitude = lng
                )
                onSuccess()
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Failed to create post: ${e.localizedMessage}", e)
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            repository.toggleLike(postId)
        }
    }

    fun toggleDislike(postId: String) {
        viewModelScope.launch {
            repository.toggleDislike(postId)
        }
    }

    fun getComments(postId: String) = repository.getCommentsStream(postId)

    fun addComment(postId: String, text: String) {
        viewModelScope.launch {
            repository.addComment(postId, text)
        }
    }

    fun updatePost(
        postId: String,
        restaurantName: String,
        cuisine: String,
        reviewText: String,
        rating: Int,
        imageBase64: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.updatePost(
                    postId = postId,
                    restaurantName = restaurantName,
                    cuisine = cuisine,
                    reviewText = reviewText,
                    rating = rating,
                    imageBase64 = imageBase64
                )
                onSuccess()
            } catch (e: Exception) { }
        }
    }

    val isDarkTheme: StateFlow<Boolean> = themePreferences.isDarkTheme
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setDarkTheme(enabled)
        }
    }

    val defaultRadiusMiles: StateFlow<Float> = themePreferences.defaultRadiusMiles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 5.0f
        )

    val showMapByDefault: StateFlow<Boolean> = themePreferences.showMapByDefault
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun setDefaultRadiusMiles(radius: Float) {
        viewModelScope.launch {
            themePreferences.setDefaultRadiusMiles(radius)
        }
    }

    fun setShowMapByDefault(showMap: Boolean) {
        viewModelScope.launch {
            themePreferences.setShowMapByDefault(showMap)
        }
    }
}
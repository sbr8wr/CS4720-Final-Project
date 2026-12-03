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
import edu.virginia.cs4720.finalproject.DataStorage.OverpassApiService
import edu.virginia.cs4720.finalproject.DataStorage.Post
import edu.virginia.cs4720.finalproject.DataStorage.RestaurantElement
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AppViewModel : ViewModel() {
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
    fun searchRestaurants(query: String) {
        viewModelScope.launch {
            isSearchingRestaurants = true
            try {
                val response = OverpassApiService.instance.getCharlottesvilleRestaurants()
                // Filter elements that have a name matching the query
                restaurantSuggestions = response.elements.filter { element ->
                    val name = element.tags?.get("name") ?: ""
                    name.contains(query, ignoreCase = true)
                }
            } catch (e: Exception) {
                android.util.Log.e("OverpassError", "Failed to fetch restaurants: ${e.message}", e)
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
                // This will print the exact reason to your Logcat clearly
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
            } catch (e: Exception) {
                // Fill in if issues. Not Needed?
            }
        }
    }
}
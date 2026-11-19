package edu.virginia.cs4720.finalproject.Screens

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CreatePostViewModel : ViewModel() {

    // Creating Flows
    private val _uiState = MutableStateFlow<CreatePostUIState>(CreatePostUIState.Idle)
    val uiState: StateFlow<CreatePostUIState> = _uiState.asStateFlow()

    // Create A Post
    fun createPost(
        restaurantName: String,
        reviewText: String,
        category: String,
        rating: Float
    ) {
        if (restaurantName.isBlank() || reviewText.isBlank()) {
            _uiState.value = CreatePostUIState.Error("Restaurant name and review text cannot be blank.")
            return
        }

        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            _uiState.value = CreatePostUIState.Error("You must be logged in to create a post.")
            return
        }

        _uiState.value = CreatePostUIState.Loading

        // Matching variables to fields of document in Firestore
        val postMap = hashMapOf(
            "restaurantName" to restaurantName,
            "reviewText" to reviewText,
            "category" to category,
            "rating" to rating,
            "author" to currentUser.uid,
            "likes" to 0,
            "dislikes" to 0
        )

        // Making the post in FireStore
        Firebase.firestore.collection("posts")
            .add(postMap)
            .addOnSuccessListener {
                _uiState.value = CreatePostUIState.Success
            }
            .addOnFailureListener { e ->
                _uiState.value = CreatePostUIState.Error(e.localizedMessage ?: "Failed to create post.")
            }
    }
}
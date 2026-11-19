package edu.virginia.cs4720.finalproject.Screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import edu.virginia.cs4720.finalproject.DataStorage.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    // Getting UI States and Creating Flows
    private val _uiState = MutableStateFlow<HomeUIState>(HomeUIState.Loading)
    val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

    // Setting up Function to Get Posts
    init {
        fetchPostsLive()
    }

    // Get Posts
    private fun fetchPostsLive() {
        val db = Firebase.firestore
        // Listens to Real-Time Updates from Firestore
        db.collection("posts")
            // Snapshot Listener: Updates when Something Changes Automatically.
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _uiState.value = HomeUIState.Error(error.localizedMessage ?: "Unknown error")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val postList = snapshot.documents.map { doc ->
                        val post = doc.toObject(Post::class.java) ?: Post()
                        // Ensures Document ID is captured
                        post.copy(id = doc.id)
                    }
                    _uiState.value = HomeUIState.Success(postList)
                }
            }
    }
}
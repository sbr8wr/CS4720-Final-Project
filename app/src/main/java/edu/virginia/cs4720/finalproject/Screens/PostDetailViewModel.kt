package edu.virginia.cs4720.finalproject.Screens

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import edu.virginia.cs4720.finalproject.DataStorage.Comment
import edu.virginia.cs4720.finalproject.DataStorage.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PostDetailViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<PostDetailUIState>(PostDetailUIState.Loading)
    val uiState: StateFlow<PostDetailUIState> = _uiState.asStateFlow()

    private val _isSubmittingComment = MutableStateFlow(false)
    val isSubmittingComment: StateFlow<Boolean> = _isSubmittingComment.asStateFlow()

    private val _commentError = MutableStateFlow<String?>(null)
    val commentError: StateFlow<String?> = _commentError.asStateFlow()

    private var currentPost: Post? = null
    private var currentComments: List<Comment> = emptyList()

    fun loadPostDetails(postId: String) {
        val postRef = Firebase.firestore.collection("posts").document(postId)

        // Listen to the Main Post Document for Changes
        postRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                _uiState.value = PostDetailUIState.Error(error.localizedMessage ?: "Failed to load post.")
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val post = snapshot.toObject(Post::class.java)?.copy(id = snapshot.id)
                if (post != null) {
                    currentPost = post
                    updateSuccessState()
                }
            } else {
                _uiState.value = PostDetailUIState.Error("Post not found.")
            }
        }

        // Listen to Subcollection Comments
        postRef.collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Keep showing post even if comments fail to load
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    currentComments = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Comment::class.java)?.copy(id = doc.id)
                    }
                    updateSuccessState()
                }
            }
    }

    private fun updateSuccessState() {
        currentPost?.let { post ->
            _uiState.value = PostDetailUIState.Success(
                post = post,
                comments = currentComments
            )
        }
    }

    // Create Comment
    fun addComment(postId: String, commentText: String, onSuccess: () -> Unit) {
        if (commentText.isBlank()) {
            _commentError.value = "Comment cannot be empty."
            return
        }

        // Security Rules
        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            _commentError.value = "You must be logged in to comment."
            return
        }

        _isSubmittingComment.value = true
        _commentError.value = null

        // Matching to FireStore fields
        val commentMap = hashMapOf(
            "commentText" to commentText.trim(),
            "author" to currentUser.uid,
            "timestamp" to Timestamp.now()
        )

        // Creating it on FireStore
        Firebase.firestore.collection("posts")
            .document(postId)
            .collection("comments")
            .add(commentMap)
            .addOnSuccessListener {
                _isSubmittingComment.value = false
                onSuccess()
            }
            .addOnFailureListener { e ->
                _isSubmittingComment.value = false
                _commentError.value = e.localizedMessage ?: "Failed to post comment."
            }
    }

    // Increase Like Count in Firestore
    fun likePost(postId: String) {
        Firebase.firestore.collection("posts")
            .document(postId)
            .update("likes", com.google.firebase.firestore.FieldValue.increment(1))
            .addOnFailureListener { e ->
                // Optional: handle or log error if update fails
            }
    }

    // Increase Dislike Count in Firestore
    fun dislikePost(postId: String) {
        Firebase.firestore.collection("posts")
            .document(postId)
            .update("dislikes", com.google.firebase.firestore.FieldValue.increment(1))
            .addOnFailureListener { e ->
                // Optional: handle or log error if update fails
            }
    }
}
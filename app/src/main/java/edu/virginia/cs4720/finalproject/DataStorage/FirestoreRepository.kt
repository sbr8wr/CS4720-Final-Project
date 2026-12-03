package edu.virginia.cs4720.finalproject.DataStorage

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val currentUserId: String? get() = auth.currentUser?.uid
    val currentUserEmail: String? get() = auth.currentUser?.email

    // Fetch all posts in real-time sorted by newest first
    fun getPostsStream(): Flow<List<Post>> = callbackFlow {
        val listener = firestore.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val posts = snapshot.toObjects(Post::class.java)
                    trySend(posts)
                }
            }
        awaitClose { listener.remove() }
    }

    // Create a new post in Firestore
    suspend fun createPost(
        restaurantName: String,
        cuisine: String,
        reviewText: String,
        rating: Int,
        imageBase64: String,
        latitude: Double,
        longitude: Double
    ) {
        val uid = currentUserId ?: throw Exception("User not logged in")
        val email = currentUserEmail ?: "Unknown"

        val post = Post(
            authorId = uid,
            authorEmail = email,
            restaurantName = restaurantName,
            cuisine = cuisine,
            reviewText = reviewText,
            rating = rating,
            imageBase64 = imageBase64,
            latitude = latitude,
            longitude = longitude,
            timestamp = System.currentTimeMillis()
        )

        firestore.collection("posts").add(post).await()
    }

    // Delete a post (only allowed for the author based on security rules)
    suspend fun deletePost(postId: String) {
        firestore.collection("posts").document(postId).delete().await()
    }

    // Like toggle transaction
    suspend fun toggleLike(postId: String) {
        val uid = currentUserId ?: return
        val docRef = firestore.collection("posts").document(postId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val post = snapshot.toObject(Post::class.java) ?: return@runTransaction

            val likedBy = post.likedBy.toMutableList()
            val dislikedBy = post.dislikedBy.toMutableList()

            if (likedBy.contains(uid)) {
                likedBy.remove(uid)
            } else {
                likedBy.add(uid)
                dislikedBy.remove(uid) // Remove dislike if switching
            }
            transaction.update(docRef, mapOf("likedBy" to likedBy, "dislikedBy" to dislikedBy))
        }.await()
    }

    // Dislike toggle transaction
    suspend fun toggleDislike(postId: String) {
        val uid = currentUserId ?: return
        val docRef = firestore.collection("posts").document(postId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val post = snapshot.toObject(Post::class.java) ?: return@runTransaction

            val likedBy = post.likedBy.toMutableList()
            val dislikedBy = post.dislikedBy.toMutableList()

            if (dislikedBy.contains(uid)) {
                dislikedBy.remove(uid)
            } else {
                dislikedBy.add(uid)
                likedBy.remove(uid) // Remove like if switching
            }
            transaction.update(docRef, mapOf("likedBy" to likedBy, "dislikedBy" to dislikedBy))
        }.await()
    }

    // Real-time comments stream for a specific post
    fun getCommentsStream(postId: String): Flow<List<Comment>> = callbackFlow {
        val listener = firestore.collection("posts").document(postId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val comments = snapshot.toObjects(Comment::class.java)
                    trySend(comments)
                }
            }
        awaitClose { listener.remove() }
    }

    // Add a comment to a post
    suspend fun addComment(postId: String, text: String) {
        val uid = currentUserId ?: throw Exception("User not logged in")
        val email = currentUserEmail ?: "Unknown"
        val comment = Comment(
            authorId = uid,
            authorEmail = email,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        firestore.collection("posts").document(postId)
            .collection("comments")
            .add(comment)
            .await()
    }

    // Update an existing post (allowed only for the author per security rules)
    suspend fun updatePost(
        postId: String,
        restaurantName: String,
        cuisine: String,
        reviewText: String,
        rating: Int,
        imageBase64: String
    ) {
        val updates = mapOf(
            "restaurantName" to restaurantName,
            "cuisine" to cuisine,
            "reviewText" to reviewText,
            "rating" to rating,
            "imageBase64" to imageBase64
        )
        firestore.collection("posts").document(postId).update(updates).await()
    }
}
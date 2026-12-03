package edu.virginia.cs4720.finalproject.DataStorage

import com.google.firebase.firestore.DocumentId

data class Post(
    @DocumentId
    val id: String = "",
    val authorId: String = "",
    val authorEmail: String = "",
    val restaurantName: String = "",
    val cuisine: String = "",
    val reviewText: String = "",
    val rating: Int = 5,
    val imageBase64: String = "", // Base64 compressed image storage (bypasses Cloud Storage billing)
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val likedBy: List<String> = emptyList(),     // List of user IDs who liked
    val dislikedBy: List<String> = emptyList()  // List of user IDs who disliked
)
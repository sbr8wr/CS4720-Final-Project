package edu.virginia.cs4720.finalproject.DataStorage

import com.google.firebase.firestore.DocumentId

data class Comment(
    @DocumentId
    val id: String = "",
    val authorId: String = "",
    val authorEmail: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
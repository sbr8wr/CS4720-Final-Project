package edu.virginia.cs4720.finalproject.DataStorage

import com.google.firebase.Timestamp

data class Comment(
    val id: String = "",
    val commentText: String = "",
    val author: String = "",
    val timestamp: Timestamp? = null
)
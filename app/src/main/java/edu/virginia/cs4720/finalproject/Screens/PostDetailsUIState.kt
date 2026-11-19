package edu.virginia.cs4720.finalproject.Screens

import edu.virginia.cs4720.finalproject.DataStorage.Comment
import edu.virginia.cs4720.finalproject.DataStorage.Post

// Sealed Interface - Locked Finite List of Implementations.
// When called, required to handle every case. (Loading, Success, Error)
sealed interface PostDetailUIState {
    object Loading : PostDetailUIState
    data class Success(
        val post: Post,
        val comments: List<Comment>
    ) : PostDetailUIState
    data class Error(val message: String) : PostDetailUIState
}
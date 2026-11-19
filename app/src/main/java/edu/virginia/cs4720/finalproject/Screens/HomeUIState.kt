package edu.virginia.cs4720.finalproject.Screens

import edu.virginia.cs4720.finalproject.DataStorage.Post

// Sealed Interface - Locked Finite List of Implementations.
// When called, required to handle every case. (Loading, Success, Error)
sealed interface HomeUIState {
    object Loading: HomeUIState
    data class Success(val posts: List<Post>) : HomeUIState
    data class Error(val message: String) : HomeUIState
}
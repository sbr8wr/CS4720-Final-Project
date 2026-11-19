package edu.virginia.cs4720.finalproject.Screens

// Sealed Interface - Locked Finite List of Implementations.
// When called, required to handle every case. (Idle, Loading, Success, Error)
sealed interface CreatePostUIState {
    object Idle : CreatePostUIState
    object Loading : CreatePostUIState
    object Success : CreatePostUIState
    data class Error(val message: String) : CreatePostUIState
}
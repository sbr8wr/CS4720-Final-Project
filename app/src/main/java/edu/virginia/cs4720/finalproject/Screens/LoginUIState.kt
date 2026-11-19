package edu.virginia.cs4720.finalproject.Screens

// Sealed Interface: Locked Finite List of Implementations.
// When called, required to handle every case. (Idle, Loading, Success, Error)
sealed interface LoginUIState {
    object Idle : LoginUIState
    object Loading : LoginUIState
    object Success : LoginUIState
    data class Error(val message: String) : LoginUIState
}

package edu.virginia.cs4720.finalproject.Screens

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginViewModel : ViewModel() {

    // Getting UI States and Creating Flows
    private val _uiState = MutableStateFlow< LoginUIState>(LoginUIState.Idle)
    val uiState: StateFlow<LoginUIState> = _uiState.asStateFlow()

    // Login
    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = LoginUIState.Error("Email and password cannot be blank.")
            return
        }

        _uiState.value = LoginUIState.Loading

        Firebase.auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = LoginUIState.Success
                } else {
                    _uiState.value = LoginUIState.Error(
                        task.exception?.localizedMessage ?: "Authentication failed."
                    )
                }
            }
    }

    // Sign Up / Create Account
    fun signUp(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = LoginUIState.Error("Email and password cannot be blank.")
            return
        }

        _uiState.value = LoginUIState.Loading

        Firebase.auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = LoginUIState.Success
                } else {
                    _uiState.value = LoginUIState.Error(
                        task.exception?.localizedMessage ?: "Sign up failed."
                    )
                }
            }
    }
}
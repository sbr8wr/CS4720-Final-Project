package edu.virginia.cs4720.finalproject.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    // ViewModel Setup
    viewModel: LoginViewModel = viewModel(),
    // Login Events
    onLoginSuccess: () -> Unit,
    onGoogleSignInClick: () -> Unit = {}
) {
    // UI State
    val uiState by viewModel.uiState.collectAsState()

    var email by remember {mutableStateOf("")}
    var password by remember {mutableStateOf("")}

    // Navigate to Home Automatically when Success state is reached
    LaunchedEffect(uiState) {
        if (uiState is LoginUIState.Success) {
            onLoginSuccess()
        }
    }

    // UI (What Screen Looks Like)
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("UVA Restaurant App") })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome!",
                    style = MaterialTheme.typography.headlineMedium
                )

                // Email Input Text Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (e.g., abc1z@virginia.edu)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Password Input Text Field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                // Error Message
                if (uiState is LoginUIState.Error) {
                    Text(
                        text = (uiState as LoginUIState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Login Button
                Button(
                    onClick = { viewModel.login(email, password) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState !is LoginUIState.Loading
                ) {
                    // Loading Indicator
                    if (uiState is LoginUIState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Log In")
                    }
                }

                // Sign Up Alternative Button
                TextButton(
                    onClick = { viewModel.signUp(email, password) },
                    enabled = uiState !is LoginUIState.Loading
                ) {
                    Text("Don't have an account? Sign Up")
                }
            }
        }
    }
}
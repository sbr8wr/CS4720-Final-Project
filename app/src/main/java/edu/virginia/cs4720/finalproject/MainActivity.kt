package edu.virginia.cs4720.finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.virginia.cs4720.finalproject.AppNavigation.AppNavGraph
import edu.virginia.cs4720.finalproject.DataStorage.ThemePreferences
import edu.virginia.cs4720.finalproject.Screens.AppViewModel
import edu.virginia.cs4720.finalproject.ui.theme.FinalProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themePreferences = remember { ThemePreferences(applicationContext) }
            val appViewModel: AppViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return AppViewModel(themePreferences) as T
                    }
                }
            )

            val darkTheme by appViewModel.isDarkTheme.collectAsState()

            FinalProjectTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(appViewModel = appViewModel)
                }
            }
        }
    }
}
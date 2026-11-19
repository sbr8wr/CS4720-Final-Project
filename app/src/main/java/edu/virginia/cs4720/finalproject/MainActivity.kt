package edu.virginia.cs4720.finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import edu.virginia.cs4720.finalproject.AppNavigation.AppNavGraph
import edu.virginia.cs4720.finalproject.ui.theme.FinalProjectTheme // Replace with your actual Theme name

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinalProjectTheme {
                AppNavGraph()
            }
        }
    }
}
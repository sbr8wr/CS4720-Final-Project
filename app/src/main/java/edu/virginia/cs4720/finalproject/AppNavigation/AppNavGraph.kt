package edu.virginia.cs4720.finalproject.AppNavigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import edu.virginia.cs4720.finalproject.Screens.*

@Composable
fun AppNavGraph(appViewModel: AppViewModel = viewModel()) {
    val navController = rememberNavController()

    // Rubric requirement: App starts at login screen
    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                viewModel = appViewModel,
                onNavigateToCreate = { navController.navigate("create_post") },
                onNavigateToSearch = { navController.navigate("search") },
                onNavigateToDetails = { postId -> navController.navigate("details/$postId") },
                onSignOut = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("create_post") {
            CreatePostScreen(
                viewModel = appViewModel,
                editPostId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "edit_post/{postId}",
            arguments = listOf(navArgument("postId") { type = NavType.StringType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId")
            CreatePostScreen(
                viewModel = appViewModel,
                editPostId = postId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "details/{postId}",
            arguments = listOf(navArgument("postId") { type = NavType.StringType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId") ?: ""
            PostDetailsScreen(
                postId = postId,
                viewModel = appViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate("edit_post/$id") }
            )
        }

        composable("search") {
            SearchScreen(
                viewModel = appViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetails = { postId -> navController.navigate("details/$postId") }
            )
        }
    }
}
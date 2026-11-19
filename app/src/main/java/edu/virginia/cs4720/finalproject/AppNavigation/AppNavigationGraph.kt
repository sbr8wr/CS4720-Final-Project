package edu.virginia.cs4720.finalproject.AppNavigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import edu.virginia.cs4720.finalproject.Screens.LoginScreen
import edu.virginia.cs4720.finalproject.Screens.HomeScreen
import edu.virginia.cs4720.finalproject.Screens.CreatePostScreen
import edu.virginia.cs4720.finalproject.Screens.PostDetailScreen
import edu.virginia.cs4720.finalproject.Screens.SearchScreen

object AppScreens {
    const val LOGIN = "login"
    const val HOME = "home"
    const val CREATE_POST = "create_post"
    const val SEARCH = "search"
    const val POST_DETAIL = "post_detail"

    fun postDetailRoute(postId: String) = "$POST_DETAIL/$postId"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = AppScreens.LOGIN
    ) {
        // 1. Login Screen
        composable(AppScreens.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    // Navigate to Home and clear Login from the back stack
                    navController.navigate(AppScreens.HOME) {
                        popUpTo(AppScreens.LOGIN) { inclusive = true }
                    }
                },
                onGoogleSignInClick = {
                    // Temporary stub behavior: treat Google Sign-In click as a successful login
                    navController.navigate(AppScreens.HOME) {
                        popUpTo(AppScreens.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // 2. Home / Feed Screen
        composable(AppScreens.HOME) {
            // Explicitly close the app when pressing Back on the Home screen
            BackHandler {
                (context as? Activity)?.finish()
            }

            HomeScreen(
                onCreatePostClick = {
                    navController.navigate(AppScreens.CREATE_POST)
                },
                onSearchClick = {
                    navController.navigate(AppScreens.SEARCH)
                },
                onPostClick = { postId ->
                    navController.navigate(AppScreens.postDetailRoute(postId))
                }
            )
        }

        // 3. Create Post Screen
        composable(AppScreens.CREATE_POST) {
            CreatePostScreen(
                onPostUploaded = {
                    navController.popBackStack()
                }
            )
        }

        // 4. Search Screen
        composable(AppScreens.SEARCH) {
            SearchScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onPostClick = { postId ->
                    navController.navigate(AppScreens.postDetailRoute(postId))
                }
            )
        }

        // 5. Post Details Screen
        composable(
            route = "${AppScreens.POST_DETAIL}/{postId}",
            arguments = listOf(navArgument("postId") { type = NavType.StringType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId") ?: "unknown"
            PostDetailScreen(
                postId = postId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
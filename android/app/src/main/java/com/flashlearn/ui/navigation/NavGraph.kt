package com.flashlearn.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flashlearn.AppContainer
import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.User
import com.flashlearn.ui.screens.FavoritesScreen
import com.flashlearn.ui.screens.MarkedWordsScreen
import com.flashlearn.ui.screens.FlashcardsScreen
import com.flashlearn.ui.screens.HomeScreen
import com.flashlearn.ui.screens.LanguageSelectionScreen
import com.flashlearn.ui.screens.LoginScreen
import com.flashlearn.ui.screens.ProfileScreen
import com.flashlearn.ui.screens.RegisterScreen
import com.flashlearn.ui.screens.SearchScreen
import com.flashlearn.ui.screens.SplashScreen
import com.flashlearn.viewmodel.AuthViewModel
import com.flashlearn.viewmodel.FavoritesViewModel
import com.flashlearn.viewmodel.MarkedWordsViewModel
import com.flashlearn.viewmodel.FlashcardsViewModel
import com.flashlearn.viewmodel.HomeViewModel
import com.flashlearn.viewmodel.LanguageViewModel
import com.flashlearn.viewmodel.ProfileViewModel
import com.flashlearn.viewmodel.SearchViewModel
import com.flashlearn.viewmodel.SplashDestination
import com.flashlearn.viewmodel.SplashViewModel
import com.flashlearn.viewmodel.ViewModelFactory

@Composable
fun FlashLearnNavGraph(container: AppContainer) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(container)

    fun navigateAfterAuth(user: User) {
        val destination = if (user.selectedLanguage == null) {
            Routes.LANGUAGE_SELECTION
        } else {
            Routes.HOME
        }
        navController.navigate(destination) {
            popUpTo(navController.graph.startDestinationId) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            val viewModel: SplashViewModel = viewModel(factory = factory)
            SplashScreen(
                viewModel = viewModel,
                onNavigate = { destination ->
                    val route = when (destination) {
                        SplashDestination.Login -> Routes.LOGIN
                        SplashDestination.LanguageSelection -> Routes.LANGUAGE_SELECTION
                        SplashDestination.Home -> Routes.HOME
                    }
                    navController.navigate(route) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            val viewModel: AuthViewModel = viewModel(factory = factory)
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { navigateAfterAuth(it) },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            val viewModel: AuthViewModel = viewModel(factory = factory)
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = { navigateAfterAuth(it) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LANGUAGE_SELECTION) {
            val viewModel: LanguageViewModel = viewModel(factory = factory)
            LanguageSelectionScreen(
                viewModel = viewModel,
                onLanguageSelected = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LANGUAGE_SELECTION) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = viewModel,
                onCategoryClick = { category ->
                    navController.navigate(Routes.flashcards(category.name))
                },
                onNavigateToFavorites = { navController.navigate(Routes.FAVORITES) },
                onNavigateToMarkedWords = { navController.navigate(Routes.MARKED_WORDS) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToSearch = { navController.navigate(Routes.SEARCH) }
            )
        }

        composable(Routes.SEARCH) {
            val viewModel: SearchViewModel = viewModel(factory = factory)
            SearchScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FLASHCARDS,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("category") ?: Category.FOOD.name
            val category = Category.valueOf(categoryName)
            val viewModel: FlashcardsViewModel = viewModel(factory = factory)
            FlashcardsScreen(
                category = category,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.FAVORITES) {
            val viewModel: FavoritesViewModel = viewModel(factory = factory)
            FavoritesScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MARKED_WORDS) {
            val viewModel: MarkedWordsViewModel = viewModel(factory = factory)
            MarkedWordsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            val viewModel: ProfileViewModel = viewModel(factory = factory)
            ProfileScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

package com.example.practice.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.practice.feature.common.PlaceholderScreen
import com.example.practice.feature.detail.DetailScreen
import com.example.practice.feature.home.HomeScreen
import com.example.practice.feature.home.ItemsViewModel
import com.example.practice.feature.home.HomeUiState
import com.example.practice.feature.home.MoviesFilter
import com.example.practice.navigation.Screen

@Composable
fun PracticeApp() {
    val navController = rememberNavController()
    val itemsViewModel: ItemsViewModel = viewModel()
    val uiState by itemsViewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomDestinations = listOf(Screen.Home, Screen.Favorites, Screen.Profile)

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar(currentDestination, bottomDestinations)) {
                BottomBar(
                    destinations = bottomDestinations,
                    currentDestination = currentDestination,
                    onNavigate = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    state = uiState,
                    onItemClick = { item ->
                        navController.navigate(Screen.Detail.createRoute(item.id))
                    },
                    onRetry = { itemsViewModel.load() },
                    onFilterSelected = { filter -> itemsViewModel.onFilterSelected(filter) }
                )
            }
            composable(Screen.Favorites.route) {
                PlaceholderScreen(title = Screen.Favorites.label)
            }
            composable(Screen.Profile.route) {
                PlaceholderScreen(title = Screen.Profile.label)
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument(Screen.Detail.ITEM_ID) { type = NavType.StringType })
            ) { entry ->
                val itemId = entry.arguments?.getString(Screen.Detail.ITEM_ID)
                val item = itemId?.let { itemsViewModel.findById(it) }
                DetailScreen(
                    item = item,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    destinations: List<Screen>,
    currentDestination: NavDestination?,
    onNavigate: (Screen) -> Unit
) {
    NavigationBar {
        destinations.forEach { destination ->
            val selected = currentDestination
                ?.hierarchy
                ?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                label = { Text(destination.label) },
                icon = {
                    Icon(
                        imageVector = destination.icon(),
                        contentDescription = destination.label
                    )
                }
            )
        }
    }
}

private fun shouldShowBottomBar(
    currentDestination: NavDestination?,
    bottomDestinations: List<Screen>
): Boolean {
    return bottomDestinations.any { bottom ->
        currentDestination?.hierarchy?.any { it.route == bottom.route } == true
    }
}

private fun Screen.icon() = when (this) {
    Screen.Home -> Icons.Filled.Home
    Screen.Favorites -> Icons.Filled.Favorite
    Screen.Profile -> Icons.Filled.Person
    is Screen.Detail -> Icons.Filled.Home
}


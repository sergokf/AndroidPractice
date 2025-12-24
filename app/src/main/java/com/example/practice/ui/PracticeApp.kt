package com.example.practice.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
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
import com.example.practice.feature.filters.FilterScreen
import com.example.practice.feature.filters.FilterViewModel
import com.example.practice.feature.favorites.FavoritesScreen
import com.example.practice.feature.favorites.FavoritesViewModel
import com.example.practice.feature.profile.ProfileScreen
import com.example.practice.feature.profile.ProfileViewModel
import com.example.practice.feature.profile.EditProfileScreen
import com.example.practice.di.AppContainer
import com.example.practice.navigation.Screen

@Composable
fun PracticeApp() {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val navController = rememberNavController()
    val itemsViewModel: ItemsViewModel = viewModel()
    val uiState by itemsViewModel.uiState.collectAsStateWithLifecycle()
    val filterViewModel: FilterViewModel = viewModel(factory = viewModelFactory {
        initializer {
            FilterViewModel(
                prefs = com.example.practice.feature.filters.FilterPreferencesDataSource(AppContainer.filtersDataStore),
                badgeCache = AppContainer.badgeCache
            )
        }
    })
    val filterBadgeVisible by AppContainer.badgeCache.isBadgeVisible.collectAsStateWithLifecycle()
    val favoritesViewModel: FavoritesViewModel = viewModel(factory = viewModelFactory {
        initializer { FavoritesViewModel(AppContainer.favoritesRepository) }
    })
    val favoritesUiState by favoritesViewModel.uiState.collectAsStateWithLifecycle()
    val profileViewModel: ProfileViewModel = viewModel(factory = viewModelFactory {
        initializer { ProfileViewModel(application, AppContainer.profileDataSource) }
    })
    val profileUiState by profileViewModel.uiState.collectAsStateWithLifecycle()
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
                    onOpenFilters = { navController.navigate(Screen.Filters.route) },
                    showBadge = filterBadgeVisible,
                    onQueryChange = { itemsViewModel.updateQuery(it) },
                    onToggleFavorite = { itemsViewModel.toggleFavorite(it) }
                )
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    state = favoritesUiState,
                    onItemClick = { item -> navController.navigate(Screen.Detail.createRoute(item.id)) },
                    onToggleFavorite = { itemsViewModel.toggleFavorite(it) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    state = profileUiState,
                    onEditClick = { navController.navigate(Screen.EditProfile.route) },
                    onResumeClick = {}
                )
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    initialProfile = profileUiState.profile,
                    onSave = { profileViewModel.saveProfile(it) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Filters.route) {
                val filterState by filterViewModel.state.collectAsStateWithLifecycle()
                FilterScreen(
                    state = filterState,
                    onGenreChange = filterViewModel::updateGenre,
                    onTypeChange = filterViewModel::updateType,
                    onMinRatingChange = filterViewModel::updateMinRating,
                    onMinRatingImdbChange = filterViewModel::updateMinRatingImdb,
                    onYearFromChange = filterViewModel::updateYearFrom,
                    onApply = { filterViewModel.save { navController.popBackStack() } },
                    onReset = { filterViewModel.reset() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument(Screen.Detail.ITEM_ID) { type = NavType.StringType })
            ) { entry ->
                val itemId = entry.arguments?.getString(Screen.Detail.ITEM_ID)
                var item by remember(itemId) { mutableStateOf<com.example.practice.model.MediaItem?>(null) }
                LaunchedEffect(itemId) {
                    item = itemId?.let { itemsViewModel.findById(it) }
                }
                DetailScreen(
                    item = item,
                    onBackClick = { navController.popBackStack() },
                    onToggleFavorite = {
                        item?.let { itemsViewModel.toggleFavorite(it) }
                    },
                    isFavorite = item?.let { uiState.favorites.contains(it.id) } ?: false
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
    Screen.EditProfile -> Icons.Filled.Person
    Screen.Filters -> Icons.Filled.FilterList
    is Screen.Detail -> Icons.Filled.Home
}


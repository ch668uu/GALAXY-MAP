package com.galaxymap.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.galaxymap.app.AppContainer
import com.galaxymap.app.GalaxyApplication
import com.galaxymap.app.GalaxyViewModelFactory
import com.galaxymap.app.data.model.GalaxyUniverse
import com.galaxymap.app.data.repository.UniverseLoadState
import com.galaxymap.app.navigation.GalaxyBottomBar
import com.galaxymap.app.navigation.Routes
import com.galaxymap.app.ui.components.LoadingScreen
import com.galaxymap.app.ui.components.PrimaryGlowButton
import com.galaxymap.app.ui.components.StarfieldBackground
import com.galaxymap.app.ui.detail.DestinationDetailScreen
import com.galaxymap.app.ui.detail.DestinationDetailViewModel
import com.galaxymap.app.ui.map.MapScreen
import com.galaxymap.app.ui.map.MapViewModel
import com.galaxymap.app.ui.navigation.NavigationScreen
import com.galaxymap.app.ui.navigation.NavigationViewModel
import com.galaxymap.app.ui.profile.FavoritesScreen
import com.galaxymap.app.ui.profile.HistoryScreen
import com.galaxymap.app.ui.profile.ProfileScreen
import com.galaxymap.app.ui.profile.ProfileViewModel
import com.galaxymap.app.ui.profile.RadioScreen
import com.galaxymap.app.ui.profile.RecentSearchesScreen
import com.galaxymap.app.ui.profile.SettingsScreen
import com.galaxymap.app.ui.profile.ShipScreen
import com.galaxymap.app.ui.profile.StatsScreen
import com.galaxymap.app.ui.profile.WeatherScreen
import com.galaxymap.app.ui.route.RouteScreen
import com.galaxymap.app.ui.route.RouteViewModel
import com.galaxymap.app.ui.search.SearchScreen
import com.galaxymap.app.ui.search.SearchViewModel
import com.galaxymap.app.ui.services.ServicesScreen
import com.galaxymap.app.ui.services.ServicesViewModel
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.Panel
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.TextSecondary

private val primaryRoutes = setOf(
    Routes.MAP,
    Routes.SEARCH,
    Routes.ROUTE,
    Routes.SERVICES,
    Routes.PROFILE,
)

@Composable
fun GalaxyApp() {
    val context = LocalContext.current
    val application = context.applicationContext as GalaxyApplication
    val container = remember(application) { application.container }
    val loadState by container.repository.state.collectAsStateWithLifecycle()

    when (val state = loadState) {
        UniverseLoadState.Loading -> LoadingScreen(message = "正在校准星际导航阵列…")
        is UniverseLoadState.Error -> ErrorScreen(
            message = state.message,
            onRetry = container::reload,
        )
        is UniverseLoadState.Ready -> GalaxyNavHost(
            container = container,
            universe = state.universe,
        )
    }
}

@Composable
private fun ErrorScreen(message: String, onRetry: () -> Unit) {
    StarfieldBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .statusBarsPadding()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Panel)
                    .padding(2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = Cyan,
                    modifier = Modifier.size(32.dp),
                )
            }
            Text(
                text = "星图同步中断",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                text = "$message\n请检查本地星图文件是否完整，或重新同步。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
            )
            Box(modifier = Modifier.padding(horizontal = 30.dp)) {
                PrimaryGlowButton(
                    text = "重新同步星图",
                    onClick = onRetry,
                    icon = Icons.Rounded.Refresh,
                )
            }
            Text(
                "GALAXY MAP 使用离线星图，不需要网络连接",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(top = 14.dp),
            )
        }
    }
}

@Composable
private fun GalaxyNavHost(
    container: AppContainer,
    universe: GalaxyUniverse,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == null || currentRoute in primaryRoutes
    val baseFactory = remember(container) { GalaxyViewModelFactory(container) }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun planTrip(destinationId: String) {
        val originId = if (destinationId == "earth") "ring-station" else "earth"
        container.journeyStore.setTrip(originId = originId, destinationId = destinationId)
        navController.navigate(Routes.ROUTE) {
            launchSingleTop = true
        }
    }

    fun openDestination(destinationId: String) {
        navController.navigate(Routes.destination(destinationId))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepSpace,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                GalaxyBottomBar(
                    currentRoute = currentRoute,
                    onSelect = ::navigateTab,
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.MAP,
            modifier = Modifier.padding(
                bottom = if (showBottomBar) padding.calculateBottomPadding() else 0.dp,
            ),
        ) {
            composable(Routes.MAP) {
                val mapViewModel: MapViewModel = viewModel(factory = baseFactory)
                MapScreen(
                    viewModel = mapViewModel,
                    destinations = universe.destinations,
                    regions = universe.regions,
                    lanes = universe.lanes,
                    onOpenSearch = { navigateTab(Routes.SEARCH) },
                    onOpenDestination = ::openDestination,
                    onPlanRoute = ::planTrip,
                )
            }

            composable(Routes.SEARCH) {
                val searchViewModel: SearchViewModel = viewModel(factory = baseFactory)
                SearchScreen(
                    viewModel = searchViewModel,
                    onOpenDestination = ::openDestination,
                )
            }

            composable(Routes.ROUTE) {
                val routeViewModel: RouteViewModel = viewModel(factory = baseFactory)
                RouteScreen(
                    viewModel = routeViewModel,
                    onStartNavigation = {
                        navController.navigate(Routes.NAVIGATION) {
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(Routes.SERVICES) {
                val servicesViewModel: ServicesViewModel = viewModel(factory = baseFactory)
                ServicesScreen(
                    viewModel = servicesViewModel,
                    onOpenDestination = ::openDestination,
                    onOpenRadio = { navController.navigate(Routes.RADIO) },
                    onOpenWeather = { navController.navigate(Routes.WEATHER) },
                )
            }

            composable(Routes.PROFILE) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                ProfileScreen(
                    viewModel = profileViewModel,
                    onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                    onOpenHistory = { navController.navigate(Routes.HISTORY) },
                    onOpenRecentSearches = { navController.navigate(Routes.RECENT_SEARCHES) },
                    onOpenShip = { navController.navigate(Routes.SHIP) },
                    onOpenRadio = { navController.navigate(Routes.RADIO) },
                    onOpenStats = { navController.navigate(Routes.STATS) },
                    onOpenWeather = { navController.navigate(Routes.WEATHER) },
                    onOpenServices = { navigateTab(Routes.SERVICES) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                )
            }

            composable(
                route = Routes.DESTINATION,
                arguments = listOf(
                    navArgument(Routes.ARG_DESTINATION_ID) { type = NavType.StringType },
                ),
            ) { entry ->
                val destinationId = entry.arguments?.getString(Routes.ARG_DESTINATION_ID).orEmpty()
                val factory = remember(destinationId, container) {
                    GalaxyViewModelFactory(container, destinationId)
                }
                val detailViewModel: DestinationDetailViewModel = viewModel(factory = factory)
                DestinationDetailScreen(
                    viewModel = detailViewModel,
                    onBack = { navController.popBackStack() },
                    onPlanRoute = ::planTrip,
                    onOpenDestination = ::openDestination,
                )
            }

            composable(Routes.NAVIGATION) {
                val navigationViewModel: NavigationViewModel = viewModel(factory = baseFactory)
                NavigationScreen(
                    viewModel = navigationViewModel,
                    onFinished = {
                        val returnedToRoute = navController.popBackStack(Routes.ROUTE, false)
                        if (!returnedToRoute) {
                            navController.popBackStack()
                        }
                    },
                )
            }

            composable(Routes.FAVORITES) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                FavoritesScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenDestination = ::openDestination,
                )
            }

            composable(Routes.HISTORY) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                HistoryScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenDestination = ::openDestination,
                    onPlanRoute = ::planTrip,
                )
            }

            composable(Routes.RECENT_SEARCHES) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                RecentSearchesScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenDestination = ::openDestination,
                    onOpenSearch = {
                        navController.popBackStack()
                        navigateTab(Routes.SEARCH)
                    },
                )
            }

            composable(Routes.RADIO) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                RadioScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.WEATHER) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                WeatherScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.STATS) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                StatsScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.SETTINGS) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                SettingsScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.SHIP) {
                val profileViewModel: ProfileViewModel = viewModel(factory = baseFactory)
                ShipScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

package com.totalpower.anatomy

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.totalpower.anatomy.ui.DayDetailScreen
import com.totalpower.anatomy.ui.HomeScreen
import com.totalpower.anatomy.ui.PlayerScreen
import com.totalpower.anatomy.ui.ProgramScreen
import com.totalpower.anatomy.ui.VideosScreen

/** Route table for the five destinations of the app. */
object Routes {
    const val HOME = "home"
    const val PROGRAM = "program"
    const val VIDEOS = "videos"
    const val DAY_DETAIL = "day/{dayId}?week={week}"
    const val VIDEO_PLAYER = "video/{assetName}?muscle={muscle}"

    fun dayDetail(dayId: String, week: Int): String = "day/$dayId?week=$week"

    fun videoPlayer(assetName: String, muscleKey: String? = null): String =
        "video/$assetName?muscle=${muscleKey.orEmpty()}"

    val topLevel = listOf(HOME, PROGRAM, VIDEOS)
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
)

private val bottomDestinations = listOf(
    TopLevelDestination(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
    TopLevelDestination(Routes.PROGRAM, R.string.nav_program, Icons.AutoMirrored.Filled.List),
    TopLevelDestination(Routes.VIDEOS, R.string.nav_videos, Icons.Filled.PlayArrow),
)

/**
 * Root of the UI: a Scaffold with a bottom navigation bar shown only on the
 * three top-level screens (home / program / videos); the day-detail and
 * video-player screens cover the whole surface.
 */
@Composable
fun AppRoot(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.topLevel

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                AppNavigationBar(currentRoute = currentRoute) { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        },
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}

@Composable
private fun AppNavigationBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    NavigationBar {
        bottomDestinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onDayClick = { dayId, week ->
                    navController.navigate(Routes.dayDetail(dayId, week))
                },
                onVideosClick = { navController.navigate(Routes.VIDEOS) },
            )
        }
        composable(Routes.PROGRAM) {
            ProgramScreen(
                onDayClick = { dayId, week ->
                    navController.navigate(Routes.dayDetail(dayId, week))
                },
            )
        }
        composable(
            route = Routes.DAY_DETAIL,
            arguments = listOf(
                navArgument("dayId") { type = NavType.StringType },
                navArgument("week") { type = NavType.IntType; defaultValue = 1 },
            ),
        ) { entry ->
            val dayId = requireNotNull(entry.arguments?.getString("dayId")) {
                "dayId nav argument missing"
            }
            val week = entry.arguments?.getInt("week") ?: 1
            DayDetailScreen(
                dayId = dayId,
                week = week,
                onBack = { navController.popBackStack() },
                onPlayVideo = { assetName ->
                    navController.navigate(Routes.videoPlayer(assetName))
                },
            )
        }
        composable(Routes.VIDEOS) {
            VideosScreen(
                onVideoClick = { assetName, muscleKey ->
                    navController.navigate(Routes.videoPlayer(assetName, muscleKey))
                },
            )
        }
        composable(
            route = Routes.VIDEO_PLAYER,
            arguments = listOf(
                navArgument("assetName") { type = NavType.StringType },
                navArgument("muscle") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val assetName = requireNotNull(entry.arguments?.getString("assetName")) {
                "assetName nav argument missing"
            }
            val muscleKey = entry.arguments?.getString("muscle").orEmpty().ifEmpty { null }
            PlayerScreen(
                assetName = assetName,
                muscleKey = muscleKey,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

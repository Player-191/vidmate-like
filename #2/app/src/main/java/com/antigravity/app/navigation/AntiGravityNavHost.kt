package com.antigravity.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.antigravity.app.navigation.components.AntiGravityBottomBar
import com.antigravity.app.navigation.components.ClipboardBanner
import com.antigravity.feature.browser.BrowserScreen
import com.antigravity.feature.discover.DiscoverScreen
import com.antigravity.feature.downloads.DownloadsScreen
import com.antigravity.feature.feed.FeedScreen
import com.antigravity.feature.library.LibraryScreen
import com.antigravity.feature.player.PlayerScreen
import com.antigravity.feature.profile.ProfileScreen
import com.antigravity.feature.shorts.ShortsScreen
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Navigation routes for the app.
 */
sealed class Screen(val route: String) {
    data object Feed : Screen("feed")
    data object Discover : Screen("discover")
    data object Browser : Screen("browser?url={url}") {
        fun createRoute(url: String? = null): String {
            return if (url != null) {
                val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
                "browser?url=$encodedUrl"
            } else {
                "browser"
            }
        }
    }
    data object Player : Screen("player/{videoId}") {
        fun createRoute(videoId: String): String = "player/$videoId"
    }
    data object Downloads : Screen("downloads")
    data object Library : Screen("library")
    data object Shorts : Screen("shorts")
    data object Profile : Screen("profile")
}

/**
 * Bottom navigation items.
 */
val bottomNavItems = listOf(
    Screen.Feed,
    Screen.Discover,
    Screen.Browser,
    Screen.Downloads,
    Screen.Profile
)

/**
 * Main navigation host for the app.
 */
@Composable
fun AntiGravityNavHost(
    sharedUrl: String? = null,
    clipboardUrl: String? = null,
    onClipboardUrlHandled: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Determine if bottom bar should be visible
    val showBottomBar = currentRoute in listOf(
        Screen.Feed.route,
        Screen.Discover.route,
        Screen.Browser.route,
        Screen.Downloads.route,
        Screen.Profile.route,
        "browser",
        "browser?url={url}"
    )

    // Handle shared URL - navigate to player
    LaunchedEffect(sharedUrl) {
        sharedUrl?.let { url ->
            navController.navigate(Screen.Browser.createRoute(url))
        }
    }

    // Show clipboard banner state
    var showClipboardBanner by remember { mutableStateOf(clipboardUrl != null) }
    
    LaunchedEffect(clipboardUrl) {
        showClipboardBanner = clipboardUrl != null
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AntiGravityBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(Screen.Feed.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Screen.Feed.route,
                modifier = Modifier.padding(paddingValues),
                enterTransition = {
                    fadeIn(animationSpec = tween(300)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(300))
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(300))
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(300)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(300)
                    )
                }
            ) {
                // Feed Screen (Home)
                composable(Screen.Feed.route) {
                    FeedScreen(
                        onVideoClick = { videoId ->
                            navController.navigate(Screen.Player.createRoute(videoId))
                        },
                        onSeeAllClick = {
                            navController.navigate(Screen.Discover.route)
                        }
                    )
                }

                // Discover Screen (Search)
                composable(Screen.Discover.route) {
                    DiscoverScreen(
                        onVideoClick = { videoId ->
                            navController.navigate(Screen.Player.createRoute(videoId))
                        }
                    )
                }

                // Browser Screen
                composable(
                    route = Screen.Browser.route,
                    arguments = listOf(
                        navArgument("url") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val url = backStackEntry.arguments?.getString("url")
                    BrowserScreen(
                        initialUrl = url,
                        onVideoDetected = { videoId ->
                            navController.navigate(Screen.Player.createRoute(videoId))
                        }
                    )
                }

                // Video Player Screen
                composable(
                    route = Screen.Player.route,
                    arguments = listOf(
                        navArgument("videoId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val videoId = backStackEntry.arguments?.getString("videoId") ?: ""
                    PlayerScreen(
                        videoId = videoId,
                        onBackClick = { navController.popBackStack() },
                        onRelatedVideoClick = { relatedId ->
                            navController.navigate(Screen.Player.createRoute(relatedId))
                        }
                    )
                }

                // Downloads Screen
                composable(Screen.Downloads.route) {
                    DownloadsScreen(
                        onVideoClick = { videoId ->
                            navController.navigate(Screen.Player.createRoute(videoId))
                        }
                    )
                }

                // Library Screen
                composable(Screen.Library.route) {
                    LibraryScreen(
                        onVideoClick = { videoId ->
                            navController.navigate(Screen.Player.createRoute(videoId))
                        }
                    )
                }

                // Shorts Screen
                composable(Screen.Shorts.route) {
                    ShortsScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Profile Screen
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onNavigateToLibrary = {
                            navController.navigate(Screen.Library.route)
                        },
                        onNavigateToShorts = {
                            navController.navigate(Screen.Shorts.route)
                        }
                    )
                }
            }

            // Clipboard detection banner
            if (showClipboardBanner && clipboardUrl != null) {
                ClipboardBanner(
                    url = clipboardUrl,
                    onDownloadClick = {
                        navController.navigate(Screen.Browser.createRoute(clipboardUrl))
                        onClipboardUrlHandled()
                        showClipboardBanner = false
                    },
                    onDismiss = {
                        onClipboardUrlHandled()
                        showClipboardBanner = false
                    }
                )
            }
        }
    }
}

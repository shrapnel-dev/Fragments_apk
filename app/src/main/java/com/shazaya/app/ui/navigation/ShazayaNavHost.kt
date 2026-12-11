package com.shazaya.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shazaya.app.MainActivity
import com.shazaya.app.ui.screens.about.AboutScreen
import com.shazaya.app.ui.screens.analyze.AnalyzeScreen
import com.shazaya.app.ui.screens.browser.PrivateBrowserScreen
import com.shazaya.app.ui.screens.cookies.CookiesScreen
import com.shazaya.app.ui.screens.history.HistoryScreen
import com.shazaya.app.ui.screens.home.HomeScreen
import com.shazaya.app.ui.screens.player.PlayerScreen
import com.shazaya.app.ui.screens.queue.QueueScreen
import com.shazaya.app.ui.screens.settings.SettingsScreen
import com.shazaya.app.ui.screens.torrent.TorrentScreen
import com.shazaya.app.vault.VaultLockScreen
import com.shazaya.app.vault.VaultScreen

@Composable
fun ShazayaNavHost(
    sharedUrl: String?,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    activity: MainActivity? = null
) {
    LaunchedEffect(sharedUrl) {
        if (!sharedUrl.isNullOrBlank()) {
            navController.navigate(Routes.analyze(sharedUrl)) {
                launchSingleTop = true
            }
            activity?.consumeSharedUrl()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigate = { route -> navController.navigate(route) },
                onAnalyze = { url ->
                    navController.navigate(Routes.analyze(url)) { launchSingleTop = true }
                }
            )
        }
        composable(
            Routes.ANALYZE,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val url = entry.arguments?.getString("url") ?: ""
            AnalyzeScreen(
                url = url,
                onBack = { navController.popBackStack() },
                onOpenBrowser = { navController.navigate(Routes.browser(url)) },
                onPlayFile = { path ->
                    navController.navigate(Routes.player(path)) { launchSingleTop = true }
                }
            )
        }
        composable(Routes.QUEUE) {
            QueueScreen(
                onBack = { navController.popBackStack() },
                onPlayFile = { path -> navController.navigate(Routes.player(path)) }
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onPlayFile = { path -> navController.navigate(Routes.player(path)) }
            )
        }
        composable(Routes.VAULT) {
            VaultScreen(
                onBack = { navController.popBackStack() },
                onPlayFile = { path -> navController.navigate(Routes.player(path)) }
            )
        }
        composable(Routes.VAULT_LOCK) {
            VaultLockScreen(
                onUnlocked = { navController.navigate(Routes.VAULT) { popUpTo(Routes.HOME) } },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            Routes.BROWSER,
            arguments = listOf(navArgument("url") { type = NavType.StringType; defaultValue = "" })
        ) { entry ->
            val url = entry.arguments?.getString("url") ?: ""
            PrivateBrowserScreen(
                initialUrl = url,
                onBack = { navController.popBackStack() },
                onStreamSelected = { streamUrl ->
                    navController.navigate(Routes.analyze(streamUrl)) { launchSingleTop = true }
                }
            )
        }
        composable(Routes.TORRENT) {
            TorrentScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenCookies = { navController.navigate(Routes.COOKIES) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) }
            )
        }
        composable(Routes.COOKIES) {
            CookiesScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
        composable(
            Routes.PLAYER,
            arguments = listOf(navArgument("path") { type = NavType.StringType })
        ) { entry ->
            val path = entry.arguments?.getString("path") ?: ""
            PlayerScreen(
                filePath = path,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

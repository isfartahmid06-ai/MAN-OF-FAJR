package com.manoffajr.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.ui.screens.AdminScreen
import com.manoffajr.app.ui.screens.AnnouncementsScreen
import com.manoffajr.app.ui.screens.HomeScreen
import com.manoffajr.app.ui.screens.PrayersScreen
import com.manoffajr.app.ui.screens.ProfileScreen
import com.manoffajr.app.ui.screens.SplashScreen
import com.manoffajr.app.ui.theme.DarkNavy
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.MutedSlate
import com.manoffajr.app.ui.theme.NavySurface
import com.manoffajr.app.ui.viewmodel.MainViewModel

@Composable
fun AppNavigation(
    viewModel: MainViewModel,
    onRequestLocationPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val settings by viewModel.settings.collectAsState()
    val isBn = settings.language == AppLanguage.BENGALI

    val showBottomBar = currentRoute in listOf("home", "prayers", "announcements", "profile")

    Scaffold(
        containerColor = DarkNavy,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = NavySurface) {
                    val items = listOf(
                        Triple("home", if (isBn) "হোম" else "Home", Icons.Default.Home),
                        Triple("prayers", if (isBn) "নামাজ" else "Prayers", Icons.Default.AccessTime),
                        Triple("announcements", if (isBn) "ঘোষণা" else "Notices", Icons.Default.Campaign),
                        Triple("profile", if (isBn) "প্রোফাইল" else "Profile", Icons.Default.Person)
                    )
                    items.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldAccent,
                                selectedTextColor = GoldAccent,
                                unselectedIconColor = MutedSlate,
                                unselectedTextColor = MutedSlate,
                                indicatorColor = DarkNavy
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable("splash") {
                SplashScreen(onFinished = {
                    navController.navigate("home") {
                        popUpTo("splash") { inclusive = true }
                    }
                })
            }
            composable("home") { HomeScreen(viewModel) }
            composable("prayers") {
                PrayersScreen(
                    viewModel = viewModel,
                    onRequestLocationPermission = onRequestLocationPermission
                )
            }
            composable("announcements") { AnnouncementsScreen(viewModel) }
            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                    onOpenAdminPanel = { navController.navigate("admin") }
                )
            }
            composable("admin") {
                AdminScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

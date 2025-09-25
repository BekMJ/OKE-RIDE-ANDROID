package com.okeride.android.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.okeride.android.ui.navigation.Routes
import com.okeride.android.ui.screens.MapScreen
import com.okeride.android.ui.screens.SettingsScreen
import com.google.maps.android.compose.MapType

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun MainScreen(onScanClick: () -> Unit) {
    val childNavController = rememberNavController()
    val items = listOf(
        NavItem(Routes.HOME, "Home", Icons.Filled.Home),
        NavItem(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
    )

    var mapType by remember { mutableStateOf(MapType.NORMAL) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val geoJson = remember {
        runCatching {
            context.resources.openRawResource(com.okeride.android.R.raw.golf_course_border)
                .bufferedReader()
                .use { it.readText() }
        }.getOrNull()
    }
    val restrictionsGeoJson = remember {
        runCatching {
            val id = context.resources.getIdentifier("restriction_zones", "raw", context.packageName)
            if (id != 0) context.resources.openRawResource(id).bufferedReader().use { it.readText() } else null
        }.getOrNull()
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by childNavController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                childNavController.navigate(item.route) {
                                    popUpTo(childNavController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = childNavController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.HOME) { MapScreen(onScanClick = onScanClick, mapType = mapType, geoJson = geoJson, restrictionsGeoJson = restrictionsGeoJson) }
            composable(Routes.SETTINGS) { SettingsScreen(mapType = mapType, onMapTypeChange = { mapType = it }) }
        }
    }
}

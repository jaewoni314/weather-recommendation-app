package com.example.project

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.annotation.DrawableRes
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.project.ui.Hairline
import com.example.project.ui.HourlyScreen
import com.example.project.ui.LineIcon
import com.example.project.ui.MainScreen
import com.example.project.ui.SettingsScreen
import com.example.project.ui.WeeklyScreen
import com.example.project.ui.theme.AppColors
import com.example.project.ui.theme.WearCastTheme
class MainActivity : ComponentActivity() {

    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 흰 화면이 상태 표시줄까지 이어지고, 시계·배터리는 어둡게 보이도록
        val bars = SystemBarStyle.light(
            android.graphics.Color.TRANSPARENT,
            android.graphics.Color.TRANSPARENT
        )
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            WearCastTheme {
                AppRoot(viewModel)
            }
        }
    }
}

data class NavItem(val route: String, val label: String, @DrawableRes val icon: Int)

@Composable
fun AppRoot(viewModel: WeatherViewModel) {
    val nav = rememberNavController()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.loadWeather()
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val items = listOf(
        NavItem("main", "오늘", R.drawable.ic_ui_home),
        NavItem("hourly", "시간별", R.drawable.ic_ui_clock),
        NavItem("weekly", "주간", R.drawable.ic_ui_calendar),
        NavItem("settings", "설정", R.drawable.ic_ui_sliders),
    )

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            Column {
                Hairline()
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    val current by nav.currentBackStackEntryAsState()
                    val route = current?.destination?.route
                    items.forEach { item ->
                        val selected = route == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(item.route) {
                                    launchSingleTop = true
                                    popUpTo("main")
                                }
                            },
                            icon = {
                                LineIcon(
                                    item.icon,
                                    contentDescription = null,
                                    size = 24.dp,
                                    tint = if (selected) AppColors.Ink else AppColors.Gray
                                )
                            },
                            label = {
                                Text(
                                    item.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedTextColor = AppColors.Ink,
                                unselectedTextColor = AppColors.Gray,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "main",
            modifier = Modifier.padding(padding)
        ) {
            composable("main") {
                MainScreen(
                    state = state,
                    onRefresh = { viewModel.loadWeather() },
                    onSearchLocation = { location ->
                        viewModel.loadWeatherForLocation(location)
                    }
                )
            }
            composable("hourly") { HourlyScreen(state) }
            composable("weekly") { WeeklyScreen(state) }
            composable("settings") {
                SettingsScreen(state) { viewModel.loadWeather() }
            }
        }
    }
}
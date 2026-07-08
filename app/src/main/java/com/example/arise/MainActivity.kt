package com.example.arise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.arise.ui.theme.QuestLogScreen
import com.example.arise.ui.OnboardingScreen
import com.example.arise.ui.theme.AriseTheme
import com.example.arise.viewmodel.MainViewModel
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import com.example.arise.ui.theme.StatsScreen
import com.example.arise.ui.theme.SystemLavender
import com.example.arise.ui.theme.SystemSurface
import androidx.compose.ui.unit.sp
import com.example.arise.ui.theme.LevelUpPopup
import com.example.arise.ui.theme.QuoteLoadingScreen
import com.example.arise.ui.theme.SplashScreen
import com.example.arise.ui.theme.SystemCyan
import android.os.Build
import com.example.arise.notification.NotificationScheduler
import com.example.arise.ui.theme.PenaltyPopup
import androidx.core.content.ContextCompat
import com.example.arise.network.WeatherData


class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            NotificationScheduler.scheduleDailyReminder(this)
        }
    }
    private val locationPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fetchWeatherForCurrentLocation()
    }

    private fun fetchWeatherForCurrentLocation() {
        val fusedClient = com.google.android.gms.location.LocationServices
            .getFusedLocationProviderClient(this)

        if (androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            android.util.Log.d("WEATHER_DEBUG", "Permission granted, fetching location...")

            fusedClient.lastLocation.addOnSuccessListener { location ->
                android.util.Log.d("WEATHER_DEBUG", "Location result: $location")

                if (location != null) {
                    android.util.Log.d("WEATHER_DEBUG", "Got location: ${location.latitude}, ${location.longitude}")
                    viewModel.fetchWeather(location.latitude, location.longitude)
                } else {
                    android.util.Log.d("WEATHER_DEBUG", "lastLocation is null, requesting fresh location...")

                    val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
                        com.google.android.gms.location.Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                        10000L
                    ).setMaxUpdates(1).build()

                    val callback = object : com.google.android.gms.location.LocationCallback() {
                        override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
                            android.util.Log.d("WEATHER_DEBUG", "Fresh location result: ${result.lastLocation}")
                            result.lastLocation?.let {
                                viewModel.fetchWeather(it.latitude, it.longitude)
                            }
                            fusedClient.removeLocationUpdates(this)
                        }
                    }
                    fusedClient.requestLocationUpdates(locationRequest, callback, mainLooper)
                }
            }
        } else {
            android.util.Log.d("WEATHER_DEBUG", "Location permission NOT granted")
        }
    }


    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                NotificationScheduler.scheduleDailyReminder(this)
            }
        } else {
            NotificationScheduler.scheduleDailyReminder(this)
        }
        
        // Request location for weather
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
            == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            fetchWeatherForCurrentLocation()
        } else {
            locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
        }

        setContent {
            AriseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showSplash by remember { mutableStateOf(true) }
                    var showQuote by remember { mutableStateOf(false) }

                    if (showSplash) {
                        SplashScreen(onFinished = {
                            showSplash = false
                            showQuote = true
                        })
                    } else if (showQuote) {
                        QuoteLoadingScreen(onFinished = {
                            showQuote = false
                        })
                    } else {
                        // rest of your existing code (isLoading, hasProfile, etc.)
                            val isLoading = viewModel.isLoading.value
                            val hasProfile = viewModel.hasProfile.value

                        when {
                            isLoading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = SystemCyan)
                                }
                            }
                            !hasProfile -> {
                                OnboardingScreen(onComplete = { user ->
                                    viewModel.initializeUser(user)
                                })
                            }
                            else -> {
                                val quests = viewModel.quests.value
                                val progress = viewModel.progress.value
                                val stats = viewModel.stats.value
                                val rank = viewModel.rank.value
                                val levelUpEvent = viewModel.levelUpEvent.value
                                val rankUpEvent = viewModel.rankUpEvent.value
                                val penaltyEvent = viewModel.penaltyEvent.value

                                var selectedTab by remember { mutableStateOf(0) }

                                levelUpEvent?.let { level ->
                                    LevelUpPopup(
                                        level = level,
                                        rank = null,
                                        onDismiss = { viewModel.clearLevelUpEvent() }
                                    )
                                }

                                rankUpEvent?.let { newRank ->
                                    LevelUpPopup(
                                        level = progress.level,
                                        rank = newRank,
                                        onDismiss = { viewModel.clearRankUpEvent() }
                                    )
                                }
                                // Penalty popup
                                if (penaltyEvent) {
                                    PenaltyPopup(onDismiss = { viewModel.clearPenaltyEvent() })
                                }

                                Scaffold(
                                    bottomBar = {
                                        NavigationBar(containerColor = SystemSurface) {
                                            NavigationBarItem(
                                                selected = selectedTab == 0,
                                                onClick = { selectedTab = 0 },
                                                icon = { Text("⚔️") },
                                                label = {
                                                    Text(
                                                        "Quests",
                                                        color = SystemLavender,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            )
                                            NavigationBarItem(
                                                selected = selectedTab == 1,
                                                onClick = { selectedTab = 1 },
                                                icon = { Text("📊") },
                                                label = {
                                                    Text(
                                                        "Status",
                                                        color = SystemLavender,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            )
                                        }
                                    }
                                ) { innerPadding ->
                                    Box(modifier = Modifier.padding(innerPadding)) {
                                        when (selectedTab) {
                                            0 -> QuestLogScreen(
                                                quests = quests,
                                                progress = progress,
                                                onQuestToggle = { quest ->
                                                    viewModel.toggleQuest(quest)
                                                }
                                            )
                                            1 -> StatsScreen(
                                                stats = stats,
                                                progress = progress,
                                                rank = rank,
                                                onAllocateSkillPoint = { index -> viewModel.allocateSkillPoint(index) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
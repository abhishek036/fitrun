package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.compose.*
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.VoltGreen
import com.example.ui.viewmodel.RunViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: RunViewModel by viewModels()

    // Location Permission Launcher
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            Toast.makeText(this, "GPS Telemetry permissions active! Ready to track.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Simulated mode tracking active. Standard GPS disabled.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check and request location permissions on launch
        checkAndUpdatePermissions()

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "login"

                val context = LocalContext.current
                val successMessage by viewModel.showSaveSuccessToast.collectAsState()
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()

                // Display toast when run saves/commits happen
                LaunchedEffect(successMessage) {
                    successMessage?.let {
                        Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                        viewModel.clearSaveSuccessToast()
                    }
                }

                // Global auth observer for immediate state redirect
                LaunchedEffect(isLoggedIn) {
                    if (!isLoggedIn) {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                Scaffold(
                    bottomBar = {
                        // Display bottom bar on standard tabs
                        if (currentRoute != "tracker" && currentRoute != "login") {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp,
                                modifier = Modifier.height(72.dp)
                            ) {
                                NavigationBarItem(
                                    selected = currentRoute == "dashboard",
                                    onClick = { navController.navigate("dashboard") { popUpTo(0) } },
                                    icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard Hub") },
                                    label = { Text("Hub", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = VoltGreen,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = VoltGreen
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "tracker",
                                    onClick = { navController.navigate("tracker") },
                                    icon = { Icon(imageVector = Icons.Default.DirectionsRun, contentDescription = "Active Track") },
                                    label = { Text("Track", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = VoltGreen,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = VoltGreen
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "history",
                                    onClick = { navController.navigate("history") { popUpTo(0) } },
                                    icon = { Icon(imageVector = Icons.Default.History, contentDescription = "Run Logs") },
                                    label = { Text("History", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = VoltGreen,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = VoltGreen
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "social",
                                    onClick = { navController.navigate("social") { popUpTo(0) } },
                                    icon = { Icon(imageVector = Icons.Default.Public, contentDescription = "Runner Social Feed") },
                                    label = { Text("Social", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = VoltGreen,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = VoltGreen
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "coach",
                                    onClick = { navController.navigate("coach") { popUpTo(0) } },
                                    icon = { Icon(imageVector = Icons.Default.SupportAgent, contentDescription = "AI Training Coach") },
                                    label = { Text("Coach", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = VoltGreen,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = VoltGreen
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "settings",
                                    onClick = { navController.navigate("settings") { popUpTo(0) } },
                                    icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings Panel") },
                                    label = { Text("Settings", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = VoltGreen,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = VoltGreen
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(
                                viewModel = viewModel,
                                onAuthSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToTracker = { navController.navigate("tracker") },
                                onNavigateToCoach = { navController.navigate("coach") }
                            )
                        }

                        composable("tracker") {
                            TrackingScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("history") {
                            HistoryScreen(
                                viewModel = viewModel,
                                onNavigateToTracker = { navController.navigate("tracker") }
                            )
                        }

                        composable("social") {
                            SocialScreen(viewModel = viewModel)
                        }

                        composable("coach") {
                            CoachScreen(viewModel = viewModel)
                        }

                        composable("settings") {
                            SettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    private fun checkAndUpdatePermissions() {
        val fineLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fineLocation != PackageManager.PERMISSION_GRANTED && coarseLocation != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}

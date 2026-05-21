package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VoltGreen
import com.example.ui.viewmodel.RunViewModel

@Composable
fun SettingsScreen(
    viewModel: RunViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val useMetric by viewModel.useMetricUnits.collectAsState()
    val syncing by viewModel.isSyncing.collectAsState()
    val isGuest by viewModel.isGuestMode.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // --- 1. Premium Athlete Avatar Header ---
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(VoltGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsRun,
                contentDescription = "User Avatar",
                tint = Color.Black,
                modifier = Modifier.size(36.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = profile.name.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = if (isGuest) "GUEST ACCESS MODE" else "ankushsom17@gmail.com",
                style = MaterialTheme.typography.bodySmall,
                color = if (isGuest) VoltGreen else Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }

        Divider(color = Color(0xFF2E333D), thickness = 1.dp)

        // --- 2. Dynamic Units Switch Row ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "METRIC SYSTEM SYSTEM",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text(
                        if (useMetric) "Currently using Kilometers & km/h" else "Currently using Miles & mph",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                Switch(
                    checked = useMetric,
                    onCheckedChange = { viewModel.toggleMetricUnits() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = VoltGreen,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.DarkGray
                    ),
                    modifier = Modifier.testTag("metric_units_switch")
                )
            }
        }

        // --- 3. Battery Optimization Information Announcement ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = "Battery Alert",
                        tint = VoltGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GPS ACCURACY & BATTERY RULES",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Aggressive background task throttling inside Oreo (Android 8.0) up to Android 15 can cut GPS track location lines mid-session.\n\nTo ensure perfect pinpoint trails:\n1. Exempt 'RunFit' from Battery Optimization in your device App Settings.\n2. Enable 'Unrestricted' background location permissions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    lineHeight = 16.sp
                )
            }
        }

        // --- 4. Server Database Synchronizer (Simulated Offline Sync) ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SyncAlt,
                        contentDescription = "DB Sync",
                        tint = Color(0xFF00E5FF)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "OFFLINE DATABASE SYNC ENGINE",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Logged workout points are cached securely in your offline Room SQLite database. Click the trigger sync button below to transmit pending records to remote servers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    modifier = Modifier.fillMaxWidth(),
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.triggerOfflineSync() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10131B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, VoltGreen, RoundedCornerShape(12.dp))
                        .testTag("offline_sync_button")
                ) {
                    if (syncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = VoltGreen
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Transmitting coordinates...", color = VoltGreen, fontWeight = FontWeight.Bold)
                    } else {
                        Text("FORCE REMOTE SERVER SYNC", color = VoltGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- 5. Log Out & Secure Session Button ---
        Button(
            onClick = { viewModel.logout() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B1015)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE53935), RoundedCornerShape(12.dp))
                .testTag("logout_button")
        ) {
            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = "Log Out",
                tint = Color(0xFFE53935)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "LOG OUT / SECURE TERMINATE SESSION",
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp
            )
        }

        // --- 6. Custom App Version Status Details ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "APP CONFIGURATION STATUS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Version: Build v1.4.2-Production\nEngine: Kotlin Coroutines & Flow\nDB: AndroidX SQLite Room persistence v2.7.0\nAPI Gateway: REST v1beta + JWT Session",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

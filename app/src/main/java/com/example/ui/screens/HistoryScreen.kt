package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudQueue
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
import com.example.data.db.RunEntity
import com.example.ui.theme.ActiveCoral
import com.example.ui.theme.VoltGreen
import com.example.ui.viewmodel.RunViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    viewModel: RunViewModel,
    onNavigateToTracker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val runs by viewModel.allRuns.collectAsState()
    val prs by viewModel.personalRecords.collectAsState()
    val useMetric by viewModel.useMetricUnits.collectAsState()

    var expandedRunId by remember { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Dynamic PR Achievements Banner ---
        item {
            Column {
                Text(
                    text = "PERSONAL RECORDS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // PR item 1
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(VoltGreen.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "Trophy", tint = VoltGreen, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("LONGEST RUN", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(prs["Longest Distance"] ?: "0.00 km", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }

                        // PR item 2
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFF00E5FF).copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Speed, contentDescription = "Best Pace", tint = Color(0xFF00E5FF), modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("BEST PACE", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(prs["Best Pace"] ?: "--:--", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }

                        // PR item 3
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(ActiveCoral.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Whatshot, contentDescription = "Max Calories", tint = ActiveCoral, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("MAX BURN", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(prs["Highest Calories"] ?: "0 kcal", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
            }
        }

        // --- 2. List Header ---
        item {
            Text(
                text = "WORKOUT HISTORY (${runs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }

        // --- 3. Saved Entries (Database query) ---
        if (runs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color(0xFF1E2330), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsRun,
                            contentDescription = "No Runs",
                            tint = VoltGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "YOUR RUNS LOG IS EMPTY",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "Ready to start training? Head over to the tracker or tap quick launch to clock your first mile loop!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 20.dp)
                    )

                    Button(
                        onClick = onNavigateToTracker,
                        colors = ButtonDefaults.buttonColors(containerColor = VoltGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Record First Run", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(runs, key = { it.id }) { run ->
                RunHistoryRow(
                    run = run,
                    useMetric = useMetric,
                    isExpanded = expandedRunId == run.id,
                    onToggleExpand = {
                        expandedRunId = if (expandedRunId == run.id) null else run.id
                    },
                    onDelete = { viewModel.deleteRun(run) }
                )
            }
        }
    }
}

@Composable
fun RunHistoryRow(
    run: RunEntity,
    useMetric: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit
) {
    val dateString = remember(run.startTime) {
        val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
        sdf.format(Date(run.startTime))
    }

    val distanceKm = run.distanceMeters / 1000.0
    val displayDist = if (useMetric) distanceKm else distanceKm * 0.621371
    val unitSuffix = if (useMetric) "km" else "mi"

    val durationMin = run.durationMillis / 60000
    val durationSec = (run.durationMillis / 1000) % 60

    val displayPace = if (useMetric) {
        run.avgPaceMinutesPerKm
    } else {
        run.avgPaceMinutesPerKm / 0.621371
    }

    val paceMins = displayPace.toInt()
    val paceSecs = ((displayPace - paceMins) * 60).toInt()
    val formattedPace = String.format("%d:%02d", paceMins, paceSecs)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(18.dp))
            .clickable { onToggleExpand() }
            .testTag("run_history_item_${run.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = run.title.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Cloud Synced state indicator (representing offline-first robustness)
                if (run.syncedWithServer) {
                    Icon(
                        imageVector = Icons.Outlined.CloudDone,
                        contentDescription = "Synced to Cloud",
                        tint = VoltGreen,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CloudQueue,
                        contentDescription = "Cached Locally",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats row (always visible)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("DISTANCE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(
                        text = String.format("%.2f %s", displayDist, unitSuffix),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = VoltGreen
                    )
                }

                Column {
                    Text("DURATION", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(
                        text = String.format("%02d:%02d", durationMin, durationSec),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("AVG PACE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(
                        text = "$formattedPace /$unitSuffix",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            // Expanding detail drawer
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = tween(150)) + fadeIn(),
                exit = shrinkVertically(animationSpec = tween(150)) + fadeOut()
            ) {
                Column {
                    Divider(color = Color(0xFF2E333D), modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("CALORIES BURNT", fontSize = 10.sp, color = Color.Gray)
                            Text("${run.caloriesBurnt} kcal", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Column {
                            Text("PEAK SPEED", fontSize = 10.sp, color = Color.Gray)
                            val peakSpeed = if (useMetric) run.maxSpeedMetersPerSec * 3.6 else run.maxSpeedMetersPerSec * 2.23694
                            val spdSuffix = if (useMetric) "km/h" else "mph"
                            Text(String.format("%.1f %s", peakSpeed, spdSuffix), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("HEART RATE", fontSize = 10.sp, color = Color.Gray)
                            Text("${run.heartRateAvg} BPM Avg", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Terrain, contentDescription = "Terrain", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(run.terrainType, style = MaterialTheme.typography.labelSmall, color = Color.White)
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(imageVector = Icons.Default.WbSunny, contentDescription = "Weather", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(run.weatherCondition, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }

                        // Delete single run entry button
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_run_button_${run.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete run log",
                                tint = ActiveCoral
                            )
                        }
                    }
                }
            }
        }
    }
}

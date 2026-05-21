package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.ActiveCoral
import com.example.ui.theme.VoltGreen
import com.example.ui.viewmodel.RunViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    viewModel: RunViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.liveStats.collectAsState()
    val useMetric by viewModel.useMetricUnits.collectAsState()

    var showSaveDialog by remember { mutableStateOf(false) }
    var runTitleInput by remember { mutableStateOf("Morning Sprint") }

    // Double pulse heart animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteTransitionSpec(),
        label = "pulseScale"
    )

    val unitWord = if (useMetric) "KM" else "MI"
    val displayDist = if (useMetric) stats.distanceMeters / 1000.0 else (stats.distanceMeters / 1000.0) * 0.621371

    // Convert speed in m/s to Pace (minutes per km/mile)
    // Pace = (1000 / mps) / 60
    val paceMin = if (stats.currentSpeedMps > 0.5) {
        val secondsPerKm = 1000.0 / stats.currentSpeedMps
        val adjustedSeconds = if (useMetric) secondsPerKm else secondsPerKm / 0.621371
        val mins = (adjustedSeconds / 60).toInt()
        val secs = (adjustedSeconds % 60).toInt()
        String.format("%d:%02d", mins, secs)
    } else {
        "--:--"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("GPS TELEMETRY ACTIVE", style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Black) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back", tint = Color.White)
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- 1. Immersive Tactical Radar Canvas Map ---
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF10131B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, Color(0xFF222834), RoundedCornerShape(28.dp))
                    .padding(bottom = 12.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        val strokeGrid = Stroke(width = 1.5f)
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f

                        // A. Tactile concentric radar circles
                        drawCircle(color = Color(0xFF1E2333), radius = size.width * 0.18f, style = strokeGrid)
                        drawCircle(color = Color(0xFF1E2333), radius = size.width * 0.36f, style = strokeGrid)
                        drawCircle(color = Color(0xFF1E2333), radius = size.width * 0.54f, style = strokeGrid)

                        // B. Tactical auxiliary crosshairs
                        drawLine(color = Color(0xFF1D2230), start = Offset(0f, centerY), end = Offset(size.width, centerY), strokeWidth = 2f)
                        drawLine(color = Color(0xFF1D2230), start = Offset(centerX, 0f), end = Offset(centerX, size.height), strokeWidth = 2f)

                        // C. Render GPS trail polyline normalized on canvas view!
                        val points = stats.points
                        if (points.size > 1) {
                            val minLat = points.minOf { it.latitude }
                            val maxLat = points.maxOf { it.latitude }
                            val minLng = points.minOf { it.longitude }
                            val maxLng = points.maxOf { it.longitude }

                            val latRange = if (maxLat - minLat == 0.0) 1.0 else maxLat - minLat
                            val lngRange = if (maxLng - minLng == 0.0) 1.0 else maxLng - minLng
                            val fitPadding = 40.dp.toPx()

                            val canvasPoints = points.map { point ->
                                val x = fitPadding + ((point.longitude - minLng) / lngRange) * (size.width - 2 * fitPadding)
                                // Invert Y coordinate
                                val y = size.height - (fitPadding + ((point.latitude - minLat) / latRange) * (size.height - fitPadding * 2))
                                Offset(x.toFloat(), y.toFloat())
                            }

                            // Draw continuous running trail
                            for (i in 0 until canvasPoints.size - 1) {
                                drawLine(
                                    color = VoltGreen,
                                    start = canvasPoints[i],
                                    end = canvasPoints[i + 1],
                                    strokeWidth = 8f
                                )
                            }

                            // Draw current location glowing marker
                            val currentPos = canvasPoints.last()
                            drawCircle(
                                color = Color.White,
                                radius = 7f,
                                center = currentPos
                            )
                            drawCircle(
                                color = Color(0xFF00E5FF),
                                radius = 16f,
                                center = currentPos,
                                alpha = 0.35f
                            )
                        } else {
                            // Empty state indicator
                            drawCircle(
                                color = VoltGreen,
                                radius = 10f,
                                center = Offset(centerX, centerY)
                            )
                            drawCircle(
                                color = VoltGreen,
                                radius = 24f,
                                center = Offset(centerX, centerY),
                                alpha = 0.2f
                            )
                        }
                    }

                    // Floating simulation overlay tag
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .border(1.dp, VoltGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(Color.Green, CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SIMULATED LAPS", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // --- 2. Giant Live Performance Numbers HUD ---
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    
                    // Giant primary metric: RUN DISTANCE
                    Text("DISTANCE", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(
                        text = String.format("%.2f %s", displayDist, unitWord),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = VoltGreen
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Column splits for secondary metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("ELAPSED TIME", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(
                                text = formatTime(stats.timeElapsedSeconds),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("REALTIME PACE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(
                                text = "$paceMin /km",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Body parameters: HR and Cadence
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "BPM",
                                tint = ActiveCoral,
                                modifier = Modifier
                                    .size(24.dp)
                                    .scale(pulseScale)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("HEART RATE", fontSize = 10.sp, color = Color.Gray)
                                Text("${stats.heartRate} BPM", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        VerticalDivider(modifier = Modifier.height(32.dp), color = Color(0xFF2E333D))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.KeyboardDoubleArrowUp,
                                contentDescription = "SPM",
                                tint = Color(0xFF00E5FF)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("CADENCE", fontSize = 10.sp, color = Color.Gray)
                                Text("${stats.cadence} SPM", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        VerticalDivider(modifier = Modifier.height(32.dp), color = Color(0xFF2E333D))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Whatshot, contentDescription = "Cals", tint = Color(0xFFFF9800))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("BURNT", fontSize = 10.sp, color = Color.Gray)
                                Text("${stats.caloriesBurnt} kcal", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // --- 3. Circular Telemetry Action Buttons ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!stats.isTracking) {
                    // Start Button
                    FloatingActionButton(
                        onClick = { viewModel.startRun() },
                        containerColor = VoltGreen,
                        contentColor = Color.Black,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("start_run_button")
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start Track", modifier = Modifier.size(36.dp))
                    }
                } else {
                    if (!stats.isPaused) {
                        // Pause Button
                        FloatingActionButton(
                            onClick = { viewModel.pauseRun() },
                            containerColor = Color(0xFF2E333D),
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("pause_run_button")
                        ) {
                            Icon(imageVector = Icons.Default.Pause, contentDescription = "Pause Track", modifier = Modifier.size(28.dp))
                        }
                    } else {
                        // Resume Button
                        FloatingActionButton(
                            onClick = { viewModel.resumeRun() },
                            containerColor = VoltGreen,
                            contentColor = Color.Black,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("resume_run_button")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Resume Track", modifier = Modifier.size(28.dp))
                        }

                        // Save Stop Button
                        FloatingActionButton(
                            onClick = { showSaveDialog = true },
                            containerColor = Color(0xFF4CAF50),
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("save_run_button")
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = "Save and End", modifier = Modifier.size(28.dp))
                        }

                        // Discard Button
                        FloatingActionButton(
                            onClick = {
                                viewModel.discardRun()
                                onNavigateBack()
                            },
                            containerColor = ActiveCoral,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("discard_run_button")
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Discard Track", modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }

    // --- 4. Interactive "Save Run" Custom Dialogue ---
    if (showSaveDialog) {
        Dialog(onDismissRequest = { showSaveDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .border(2.dp, VoltGreen, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Success Trophy",
                        tint = VoltGreen,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "CONGRATULATIONS CHAMP! 🏁",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Workout finished! Enter a title for your track log to save it in your offline-first local SQL database.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = runTitleInput,
                        onValueChange = { runTitleInput = it },
                        label = { Text("Run Title") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = Color.Gray
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("run_title_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showSaveDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E333D)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Edit Run", color = Color.White)
                        }

                        Button(
                            onClick = {
                                viewModel.stopAndSaveRun(runTitleInput)
                                showSaveDialog = false
                                onNavigateBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VoltGreen),
                            modifier = Modifier.weight(1.2f).testTag("dialog_submit_save_button")
                        ) {
                            Text("Commit Saved", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Helper to format ticking seconds to human clock
fun formatTime(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return String.format("%02d:%02d:%02d", hrs, mins, secs)
}

// Animation helper spec
fun infiniteTransitionSpec(): InfiniteRepeatableSpec<Float> {
    return infiniteRepeatable(
        animation = tween(durationMillis = 600, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse
    )
}

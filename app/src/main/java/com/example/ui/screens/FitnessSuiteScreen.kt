package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.DeviceTelemetry
import com.example.model.WatchDestination
import com.example.ui.theme.AmberChrono
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralKinetic
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldFlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseHeart
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletNebula
import com.example.viewmodel.ActiveWorkoutState
import com.example.viewmodel.WatchViewModel
import java.util.Locale
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FitnessSuiteScreen(
    telemetry: DeviceTelemetry,
    workoutState: ActiveWorkoutState,
    viewModel: WatchViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activityGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        activityGranted = granted
        viewModel.refreshSensorsAndPermissions()
    }

    val bodySensorLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSensorsAndPermissions()
    }

    val ecgPhase by rememberInfiniteTransition(label = "ecg").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (60000 / telemetry.heartRateBpm.coerceIn(45, 190)).coerceIn(320, 1300),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ecg_phase"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SW100 HEALTH & SENSORS",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldFlow
                    )
                    Text(
                        text = stringResource(R.string.fitness_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, BorderSubtle, RoundedCornerShape(50))
                ) {
                    Text(
                        text = telemetry.stepSource,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanPulse,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 1. Auto Step Counter Card
        item {
            FitnessCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                tint = CyanPulse,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.steps_label),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${telemetry.stepsToday}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = CyanPulse
                        )
                        Text(
                            text = "Goal: ${telemetry.stepGoal} steps • ${String.format(Locale.US, "%.2f", telemetry.distanceKm)} km • ${telemetry.activeCalories} kcal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    // Circular Step Progress Ring
                    val stepProgress = (telemetry.stepsToday.toFloat() / telemetry.stepGoal.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier.size(88.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = SurfaceElevated,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = CyanPulse,
                                startAngle = -90f,
                                sweepAngle = 360f * stepProgress,
                                useCenter = false,
                                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${(stepProgress * 100).toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                    }
                }

                if (!activityGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Spacer(Modifier.height(10.dp))
                    FilledTonalButton(
                        onClick = { activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) },
                        modifier = Modifier.fillMaxWidth().testTag("grant_step_sensor_btn")
                    ) {
                        Text(stringResource(R.string.grant_activity_permission))
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Daily Step Goal", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5000, 8000, 10000, 12000).forEach { goal ->
                        FilterChip(
                            selected = telemetry.stepGoal == goal,
                            onClick = { viewModel.updateStepGoal(goal) },
                            label = { Text("${goal / 1000}K") }
                        )
                    }
                }
            }
        }

        // 2. Heart Beat (BPM) Monitor Card
        item {
            val hrZone = when {
                telemetry.heartRateBpm < 65 -> "Resting"
                telemetry.heartRateBpm < 105 -> "Warm Up"
                telemetry.heartRateBpm < 135 -> "Fat Burn"
                telemetry.heartRateBpm < 165 -> "Cardio"
                else -> "Peak Zone"
            }
            FitnessCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Heart Beat",
                            tint = RoseHeart,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.heart_beat_label),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    Surface(
                        color = RoseHeart.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = hrZone,
                            color = RoseHeart,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${telemetry.heartRateBpm}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "BPM • ${telemetry.heartRateSource}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))
                // Live ECG Waveform Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceElevated)
                ) {
                    val midY = size.height / 2f
                    val path = Path()
                    val steps = 80
                    for (i in 0..steps) {
                        val x = (i / steps.toFloat()) * size.width
                        val t = ((i / steps.toFloat()) + ecgPhase) % 1f
                        val spike = when {
                            t in 0.42f..0.46f -> -size.height * 0.14f
                            t in 0.46f..0.50f -> size.height * 0.40f
                            t in 0.50f..0.54f -> -size.height * 0.28f
                            t in 0.54f..0.59f -> size.height * 0.10f
                            else -> (sin(t * 25f) * 2.5f)
                        }
                        val y = midY - spike
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = RoseHeart,
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.recordPulseTap() },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseHeart),
                        modifier = Modifier.weight(1f).testTag("pulse_tap_button")
                    ) {
                        Text("Tap to Measure Pulse")
                    }
                    if (telemetry.hasHardwareHeartSensor) {
                        OutlinedButton(
                            onClick = { bodySensorLauncher.launch(Manifest.permission.BODY_SENSORS) }
                        ) {
                            Text("Sensor")
                        }
                    }
                }
            }
        }

        // 3. RPM Cadence & Breath Flow Row
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // RPM Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = AmberChrono, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.rpm_label), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(Modifier.height(8.dp))
                        // Tachometer Arc
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Canvas(modifier = Modifier.size(110.dp, 58.dp)) {
                                val sweep = (telemetry.rpmCadence / 150f).coerceIn(0f, 1f) * 180f
                                drawArc(
                                    color = SurfaceElevated,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    size = Size(size.width, size.height * 1.9f),
                                    style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = AmberChrono,
                                    startAngle = 180f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    size = Size(size.width, size.height * 1.9f),
                                    style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${telemetry.rpmCadence}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = AmberChrono
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        FilledTonalButton(
                            onClick = { viewModel.recordRpmPedalTap() },
                            modifier = Modifier.fillMaxWidth().testTag("rpm_tap_btn")
                        ) {
                            Text("Spin +RPM")
                        }
                    }
                }

                // Breath Flow Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = VioletNebula, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.flow_label), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${telemetry.flowScore}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = VioletNebula
                        )
                        Text(
                            text = "${telemetry.flowMinutesToday} min mindful today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.navigateTo(WatchDestination.FlowBreathingSession) },
                            colors = ButtonDefaults.buttonColors(containerColor = VioletNebula),
                            modifier = Modifier.fillMaxWidth().testTag("start_flow_session_btn")
                        ) {
                            Text("Start Flow", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. Live Workout Tracker
        item {
            FitnessCard {
                Text(
                    text = "Workout Modes",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Outdoor Run", "Spin RPM", "Power Walk", "HIIT Flow").forEach { mode ->
                        FilterChip(
                            selected = workoutState.modeName == mode,
                            onClick = { viewModel.toggleWorkout(mode) },
                            label = { Text(mode) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                val mins = workoutState.elapsedSeconds / 60
                val secs = workoutState.elapsedSeconds % 60
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceElevated)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = workoutState.modeName,
                            style = MaterialTheme.typography.titleMedium,
                            color = CoralKinetic
                        )
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", mins, secs),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "${workoutState.workoutCalories} kcal active burn",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { viewModel.toggleWorkout(workoutState.modeName) },
                            modifier = Modifier.testTag("workout_play_pause_btn")
                        ) {
                            Icon(
                                imageVector = if (workoutState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (workoutState.isRunning) "Pause" else "Start"
                            )
                        }
                        OutlinedButton(onClick = viewModel::resetWorkout) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset workout")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FitnessCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

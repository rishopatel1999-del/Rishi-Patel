package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldFlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletNebula
import kotlinx.coroutines.delay

private enum class FlowPreset(val label: String, val inhaleSec: Int, val holdSec: Int, val exhaleSec: Int) {
    BOX("Box 4-4-4", 4, 4, 4),
    CALM("Calm 4-7-8", 4, 7, 8),
    ENERGY("Energy 5-2-5", 5, 2, 5)
}

@Composable
fun FlowBreathingScreen(
    onCompleteSession: (Int) -> Unit,
    onHapticTick: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedPreset by remember { mutableStateOf(FlowPreset.BOX) }
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var phaseLabel by remember { mutableStateOf("Ready to Flow") }
    var phaseTargetScale by remember { mutableStateOf(0.45f) }

    val orbScale by animateFloatAsState(
        targetValue = phaseTargetScale,
        animationSpec = tween(durationMillis = 1200),
        label = "flow_orb"
    )

    LaunchedEffect(isRunning, selectedPreset) {
        if (!isRunning) {
            phaseLabel = "Ready to Flow"
            phaseTargetScale = 0.45f
            return@LaunchedEffect
        }
        val cycleTotal = selectedPreset.inhaleSec + selectedPreset.holdSec + selectedPreset.exhaleSec
        var lastPhase = ""
        while (isRunning) {
            val pos = elapsedSec % cycleTotal
            val (nextPhase, scale) = when {
                pos < selectedPreset.inhaleSec -> "Inhale Deeply" to 0.96f
                pos < selectedPreset.inhaleSec + selectedPreset.holdSec -> "Hold Gently" to 0.96f
                else -> "Exhale Slowly" to 0.42f
            }
            if (nextPhase != lastPhase) {
                lastPhase = nextPhase
                onHapticTick()
            }
            phaseLabel = nextPhase
            phaseTargetScale = scale
            delay(1000L)
            elapsedSec += 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("flow_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "SW100 Breath Flow",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowPreset.entries.forEach { preset ->
                FilterChip(
                    selected = selectedPreset == preset,
                    onClick = { selectedPreset = preset },
                    label = { Text(preset.label) }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(260.dp)) {
                val r = (size.minDimension / 2f) * orbScale
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(VioletNebula.copy(alpha = 0.78f), CyanPulse.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    radius = r
                )
                drawCircle(
                    color = EmeraldFlow.copy(alpha = 0.45f),
                    radius = r * 0.68f
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = String.format("%02d:%02d", elapsedSec / 60, elapsedSec % 60),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 24.sp,
                    color = TextSecondary
                )
            }
        }

        Row(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { isRunning = !isRunning },
                colors = ButtonDefaults.buttonColors(containerColor = VioletNebula),
                modifier = Modifier.weight(1f).testTag("flow_toggle_btn")
            ) {
                Text(if (isRunning) "Pause" else "Begin Flow", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = {
                    val mins = (elapsedSec / 60).coerceAtLeast(1)
                    onCompleteSession(mins)
                    onBack()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Save Flow")
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

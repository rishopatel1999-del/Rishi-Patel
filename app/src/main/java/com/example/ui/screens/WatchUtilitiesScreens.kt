package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralKinetic
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldFlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun StopwatchTimerScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = System.currentTimeMillis()
        while (running) {
            delay(40L)
            val now = System.currentTimeMillis()
            elapsedMs += (now - last)
            last = now
        }
    }

    fun formatMs(ms: Long): String {
        val mins = (ms / 60000) % 60
        val secs = (ms / 1000) % 60
        val centis = (ms % 1000) / 10
        return String.format(Locale.US, "%02d:%02d.%02d", mins, secs, centis)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UtilityTopBar(title = "Chrono Stopwatch", onBack = onBack)
        Spacer(Modifier.height(24.dp))
        Text(
            text = formatMs(elapsedMs),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            color = CyanPulse
        )
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { running = !running },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (running) "Pause" else "Start")
            }
            OutlinedButton(
                onClick = { if (running) laps.add(0, elapsedMs) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Lap")
            }
            OutlinedButton(
                onClick = {
                    running = false
                    elapsedMs = 0L
                    laps.clear()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Reset")
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(laps) { index, lapMs ->
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Lap ${laps.size - index}", color = TextSecondary)
                        Text(
                            text = formatMs(lapMs),
                            fontFamily = JetBrainsMonoFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WatchTorchScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var colorMode by remember { mutableStateOf("White") }
    val bgColor = when (colorMode) {
        "Cyan" -> CyanPulse
        "Amber" -> Color(0xFFFFC107)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
            }
            Text(
                text = "SW100 AMOLED Torch",
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(0.2f))
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("White", "Cyan", "Amber").forEach { mode ->
                FilterChip(
                    selected = colorMode == mode,
                    onClick = { colorMode = mode },
                    label = { Text(mode, color = Color.Black) }
                )
            }
        }
    }
}

@Composable
fun WatchCalculatorScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    var display by remember { mutableStateOf("0") }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var clearOnNext by remember { mutableStateOf(false) }

    fun onDigit(d: String) {
        if (clearOnNext || display == "0") {
            display = if (d == ".") "0." else d
            clearOnNext = false
        } else {
            if (d == "." && display.contains(".")) return
            display += d
        }
    }

    fun evaluate() {
        val a = firstOperand ?: return
        val b = display.toDoubleOrNull() ?: return
        val res = when (pendingOp) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> if (b != 0.0) a / b else Double.NaN
            else -> b
        }
        display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else String.format(Locale.US, "%.4f", res).trimEnd('0').trimEnd('.')
        firstOperand = null
        pendingOp = null
        clearOnNext = true
    }

    fun onOperator(op: String) {
        if (firstOperand != null && !clearOnNext) evaluate()
        firstOperand = display.toDoubleOrNull()
        pendingOp = op
        clearOnNext = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UtilityTopBar(title = "Wrist Calc", onBack = onBack)
        Spacer(Modifier.height(16.dp))
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
        ) {
            Text(
                text = display,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = TextPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            )
        }
        Spacer(Modifier.height(14.dp))

        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", "=", "+")
        )
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                        val isClear = key == "C"
                        Button(
                            onClick = {
                                when (key) {
                                    "C" -> {
                                        display = "0"
                                        firstOperand = null
                                        pendingOp = null
                                    }
                                    "=" -> evaluate()
                                    in listOf("÷", "×", "-", "+") -> onOperator(key)
                                    else -> onDigit(key)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    key == "=" -> EmeraldFlow
                                    isOp -> CyanPulse
                                    isClear -> CoralKinetic
                                    else -> SurfaceElevated
                                }
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp)
                        ) {
                            Text(
                                text = key,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOp || key == "=") Color.Black else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UtilityTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
    }
}

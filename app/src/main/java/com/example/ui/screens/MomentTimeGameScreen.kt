package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberChrono
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralKinetic
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldFlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseHeart
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun MomentTimeGameScreen(
    highScore: Int,
    onSubmitScore: (Int) -> Unit,
    onHaptic: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var isPlaying by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var level by remember { mutableIntStateOf(1) }
    var feedbackBanner by remember { mutableStateOf("Tap Lock Moment when the hand enters the cyan arc!") }

    var handAngleDeg by remember { mutableFloatStateOf(0f) }
    var targetAngleDeg by remember { mutableFloatStateOf(270f) }
    var zoneWidthDeg by remember { mutableFloatStateOf(46f) }
    var direction by remember { mutableFloatStateOf(1f) }

    fun startNewGame() {
        score = 0
        combo = 0
        lives = 3
        level = 1
        handAngleDeg = 0f
        targetAngleDeg = Random.nextInt(45, 315).toFloat()
        zoneWidthDeg = 48f
        direction = 1f
        isGameOver = false
        isPlaying = true
        feedbackBanner = "Hit the glowing Moment Zone!"
        onHaptic(24L)
    }

    fun evaluateTap() {
        if (!isPlaying) {
            startNewGame()
            return
        }
        val rawDiff = abs(((handAngleDeg - targetAngleDeg + 540f) % 360f) - 180f)
        val halfZone = zoneWidthDeg / 2f

        if (rawDiff <= halfZone) {
            val isPerfect = rawDiff <= halfZone * 0.38f
            combo += 1
            val points = (if (isPerfect) 100 else 50) * combo.coerceAtMost(6)
            score += points
            level = 1 + (score / 450)
            zoneWidthDeg = (48f - (level * 2.5f)).coerceAtLeast(22f)
            targetAngleDeg = (targetAngleDeg + Random.nextInt(85, 250)) % 360f
            direction = if (combo % 2 == 0) 1f else -1f
            feedbackBanner = if (isPerfect) {
                "PERFECT MOMENT! +$points (${combo}x)"
            } else {
                "NICE LOCK! +$points (${combo}x)"
            }
            onSubmitScore(score)
            onHaptic(if (isPerfect) 36L else 20L)
        } else {
            combo = 0
            lives -= 1
            onHaptic(55L)
            if (lives <= 0) {
                isPlaying = false
                isGameOver = true
                onSubmitScore(score)
                feedbackBanner = "Moment Ended — Final Score $score"
            } else {
                feedbackBanner = "Missed! $lives lives remaining"
            }
        }
    }

    LaunchedEffect(isPlaying, level, direction) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (isPlaying) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    val speedDegPerSec = (145f + (level - 1) * 28f).coerceAtMost(380f)
                    handAngleDeg = (handAngleDeg + direction * speedDegPerSec * dt + 360f) % 360f
                }
                lastNanos = frameNanos
            }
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column {
                    Text(
                        text = stringResource(R.string.game_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = AmberChrono
                    )
                    Text(
                        text = "Best: ${maxOf(highScore, score)} • Level $level",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { idx ->
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Life",
                        tint = if (idx < lives) RoseHeart else SurfaceCard,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Score & Combo Strip
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SCORE", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(
                        text = "$score",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = TextPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("COMBO", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(
                        text = "${combo}x",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = if (combo >= 3) EmeraldFlow else CyanPulse
                    )
                }
            }
        }

        // Interactive Watch Dial Game Arena
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(276.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF172233), Color(0xFF070A10))
                        )
                    )
                    .border(8.dp, Color(0xFF283347), CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { evaluateTap() }
                    .testTag("moment_game_dial_tap"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    val strokeW = 14.dp.toPx()
                    val pad = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)

                    // Base ring
                    drawArc(
                        color = Color(0xFF1F2A3A),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW)
                    )

                    // Target Moment Zone Arc
                    val startAngle = targetAngleDeg - (zoneWidthDeg / 2f) - 90f
                    drawArc(
                        color = CyanPulse,
                        startAngle = startAngle,
                        sweepAngle = zoneWidthDeg,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )

                    // Perfect inner bullseye arc
                    drawArc(
                        color = EmeraldFlow,
                        startAngle = targetAngleDeg - (zoneWidthDeg * 0.19f) - 90f,
                        sweepAngle = zoneWidthDeg * 0.38f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW + 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Sweeping Chrono Hand
                    val rad = (handAngleDeg - 90f) * (PI / 180f)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val tipRadius = (size.minDimension / 2f) - pad
                    val tip = Offset(
                        center.x + (tipRadius * cos(rad)).toFloat(),
                        center.y + (tipRadius * sin(rad)).toFloat()
                    )
                    drawLine(
                        color = CoralKinetic,
                        start = center,
                        end = tip,
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = AmberChrono, radius = 9.dp.toPx(), center = center)
                    drawCircle(color = Color.White, radius = 6.dp.toPx(), center = tip)
                }

                if (!isPlaying) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (isGameOver) "GAME OVER\nTap to Retry" else "TAP TO START",
                            color = AmberChrono,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = feedbackBanner,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { evaluateTap() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPlaying) CyanPulse else AmberChrono
            ),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .height(54.dp)
                .testTag("moment_game_action_btn")
        ) {
            Text(
                text = if (isPlaying) "LOCK MOMENT!" else if (isGameOver) "Play Again" else "Start Syska Moment Time",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

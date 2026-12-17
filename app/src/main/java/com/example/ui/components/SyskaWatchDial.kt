package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ClockFontStyle
import com.example.model.DeviceTelemetry
import com.example.model.DialBackgroundPreset
import com.example.model.WatchDialShape
import com.example.model.WatchFaceConfig
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.RoseHeart
import java.io.File
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SyskaWatchDial(
    config: WatchFaceConfig,
    telemetry: DeviceTelemetry,
    mainTimeText: String,
    timeSuffixText: String,
    dateText: String,
    now: LocalDateTime,
    dialSize: Dp = 280.dp,
    isDragPositionEnabled: Boolean = false,
    onDragTimePosition: ((Float, Float) -> Unit)? = null,
    onCrownClick: (() -> Unit)? = null,
    onDialClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val dialDesc = stringResource(R.string.cd_watch_dial)
    val crownDesc = stringResource(R.string.cd_watch_crown)
    val timeColor = Color(config.timeColorHex)
    val accentColor = Color(config.accentColorHex)
    val isRound = config.dialShape == WatchDialShape.ROUND_SW100
    val dialShape = if (isRound) CircleShape else RoundedCornerShape(48.dp)

    val clockFont = when (config.clockFontStyle) {
        ClockFontStyle.CHRONO_MONO -> JetBrainsMonoFontFamily
        ClockFontStyle.SPORT_OUTFIT -> OutfitFontFamily
        ClockFontStyle.MODERN_SANS -> PlusJakartaFontFamily
    }

    val effectiveHour = if (config.useLiveSystemTime) now.hour else config.customHour
    val effectiveMinute = if (config.useLiveSystemTime) now.minute else config.customMinute
    val effectiveSecond = now.second

    Box(
        modifier = modifier
            .width(dialSize + 20.dp)
            .height(dialSize),
        contentAlignment = Alignment.CenterStart
    ) {
        // Metallic Titanium Side Crown Button
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-2).dp)
                .size(width = 18.dp, height = 46.dp)
                .clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF4F5B6E), Color(0xFF232A36), Color(0xFF566378))
                    )
                )
                .border(1.dp, Color(0xFF7B889E), RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                .testTag("watch_crown_button")
                .clickable(enabled = onCrownClick != null) { onCrownClick?.invoke() }
                .semantics { contentDescription = crownDesc }
        )

        // Outer Metallic Bezel Case
        Box(
            modifier = Modifier
                .size(dialSize)
                .clip(dialShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF343D4D), Color(0xFF141820), Color(0xFF2B3444))
                    )
                )
                .padding(10.dp)
                .clip(dialShape)
                .background(Color.Black)
                .testTag("watch_dial_face")
                .semantics { contentDescription = dialDesc }
                .then(
                    if (onDialClick != null && !isDragPositionEnabled) {
                        Modifier.clickable { onDialClick() }
                    } else {
                        Modifier
                    }
                )
        ) {
            // 1. Background Wallpaper Layer
            DialBackgroundLayer(config = config)

            // 2. Dim Overlay for Legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = config.backgroundDim))
            )

            // 3. Step Progress Perimeter Ring + Chrono Ticks + Optional Analog Hands
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 4.dp.toPx()
                val pad = strokeW + 4.dp.toPx()
                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = (size.minDimension / 2f) - pad

                // Subtle 60-tick bezel markings
                for (i in 0 until 60) {
                    val angle = (i * 6f - 90f) * (PI / 180f)
                    val isMajor = i % 5 == 0
                    val innerR = radius - if (isMajor) 8.dp.toPx() else 4.dp.toPx()
                    val start = Offset(
                        center.x + (innerR * cos(angle)).toFloat(),
                        center.y + (innerR * sin(angle)).toFloat()
                    )
                    val end = Offset(
                        center.x + (radius * cos(angle)).toFloat(),
                        center.y + (radius * sin(angle)).toFloat()
                    )
                    drawLine(
                        color = Color.White.copy(alpha = if (isMajor) 0.36f else 0.14f),
                        start = start,
                        end = end,
                        strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx()
                    )
                }

                // Step Goal Arc
                if (config.showStepsComplication) {
                    val progress = (telemetry.stepsToday.toFloat() / telemetry.stepGoal.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    if (isRound) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.10f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    } else {
                        drawRoundRect(
                            color = accentColor.copy(alpha = 0.45f),
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            cornerRadius = CornerRadius(38.dp.toPx(), 38.dp.toPx()),
                            style = Stroke(width = strokeW * 0.8f)
                        )
                    }
                }

                // Optional Analog Hands Overlay
                if (config.showAnalogHands) {
                    val hourAngle = (((effectiveHour % 12) + effectiveMinute / 60f) * 30f - 90f) * (PI / 180f)
                    val minuteAngle = ((effectiveMinute + effectiveSecond / 60f) * 6f - 90f) * (PI / 180f)
                    val secondAngle = (effectiveSecond * 6f - 90f) * (PI / 180f)

                    drawLine(
                        color = timeColor.copy(alpha = 0.85f),
                        start = center,
                        end = Offset(
                            center.x + (radius * 0.48f * cos(hourAngle)).toFloat(),
                            center.y + (radius * 0.48f * sin(hourAngle)).toFloat()
                        ),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = timeColor.copy(alpha = 0.92f),
                        start = center,
                        end = Offset(
                            center.x + (radius * 0.70f * cos(minuteAngle)).toFloat(),
                            center.y + (radius * 0.70f * sin(minuteAngle)).toFloat()
                        ),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = accentColor,
                        start = center,
                        end = Offset(
                            center.x + (radius * 0.78f * cos(secondAngle)).toFloat(),
                            center.y + (radius * 0.78f * sin(secondAngle)).toFloat()
                        ),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = accentColor, radius = 4.dp.toPx(), center = center)
                }
            }

            // 4. Top Complication Row (Battery % & Brand)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (config.showBattery) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.48f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = if (telemetry.isCharging) {
                                    Icons.Default.BatteryChargingFull
                                } else {
                                    Icons.Default.BatteryFull
                                },
                                contentDescription = "Watch battery",
                                tint = if (telemetry.batteryPercent <= 20) RoseHeart else accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Bottom Complications (Day & Date, Steps, Heart Rate)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (config.showDayAndDate) {
                        Text(
                            text = dateText,
                            color = accentColor,
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (config.showStepsComplication) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                    contentDescription = "Steps",
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${telemetry.stepsToday}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        }
                        if (config.showHeartComplication) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Heart rate",
                                    tint = RoseHeart,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${telemetry.heartRateBpm}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        }
                    }
                }
            }

            // 5. Repositionable, Scalable, Color-Customizable Time Display
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isDragPositionEnabled && onDragTimePosition != null) {
                            Modifier.pointerInput(config.timePositionX, config.timePositionY) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val nextX = (config.timePositionX + (dragAmount.x / w) * 1.4f)
                                        .coerceIn(-0.42f, 0.42f)
                                    val nextY = (config.timePositionY + (dragAmount.y / h) * 1.4f)
                                        .coerceIn(-0.42f, 0.42f)
                                    onDragTimePosition(nextX, nextY)
                                }
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val offsetXPx = (constraints.maxWidth * config.timePositionX).roundToInt()
                val offsetYPx = (constraints.maxHeight * config.timePositionY).roundToInt()
                val baseFontSize = (dialSize.value * 0.165f * config.timeScale).sp

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.offset { IntOffset(offsetXPx, offsetYPx) }
                ) {
                    Text(
                        text = mainTimeText,
                        color = timeColor,
                        fontFamily = clockFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = baseFontSize,
                        letterSpacing = (-1).sp
                    )
                    if (timeSuffixText.isNotEmpty()) {
                        Text(
                            text = timeSuffixText,
                            color = timeColor.copy(alpha = 0.85f),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (dialSize.value * 0.048f * config.timeScale).sp,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialBackgroundLayer(config: WatchFaceConfig) {
    val customFile = config.customPhotoPath?.let { File(it) }?.takeIf { it.exists() }
    when {
        config.backgroundPreset == DialBackgroundPreset.CUSTOM_PHOTO && customFile != null -> {
            AsyncImage(
                model = customFile,
                contentDescription = stringResource(R.string.cd_custom_wallpaper),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        config.backgroundPreset == DialBackgroundPreset.NEBULA -> {
            Image(
                painter = painterResource(id = R.drawable.img_dial_nebula),
                contentDescription = stringResource(R.string.cd_custom_wallpaper),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        config.backgroundPreset == DialBackgroundPreset.CARBON -> {
            Image(
                painter = painterResource(id = R.drawable.img_dial_carbon),
                contentDescription = stringResource(R.string.cd_custom_wallpaper),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        config.backgroundPreset == DialBackgroundPreset.AURORA -> {
            Image(
                painter = painterResource(id = R.drawable.img_dial_aurora),
                contentDescription = stringResource(R.string.cd_custom_wallpaper),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        else -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
        }
    }
}

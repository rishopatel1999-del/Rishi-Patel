package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockFontStyle
import com.example.model.DateFormatStyle
import com.example.model.DeviceTelemetry
import com.example.model.DialBackgroundPreset
import com.example.model.WatchDialShape
import com.example.model.WatchFaceConfig
import com.example.ui.components.SyskaWatchDial
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WatchColorSwatches
import com.example.viewmodel.WatchViewModel
import java.time.LocalDateTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WatchStudioScreen(
    config: WatchFaceConfig,
    telemetry: DeviceTelemetry,
    mainTimeText: String,
    timeSuffixText: String,
    dateText: String,
    now: LocalDateTime,
    viewModel: WatchViewModel,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.importCustomWatchPhoto(uri)
            }
        }
    )

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live Interactive Dial Preview (supports direct finger drag on time!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SyskaWatchDial(
                    config = config,
                    telemetry = telemetry,
                    mainTimeText = mainTimeText,
                    timeSuffixText = timeSuffixText,
                    dateText = dateText,
                    now = now,
                    dialSize = 200.dp,
                    isDragPositionEnabled = true,
                    onDragTimePosition = { x, y -> viewModel.setTimePosition(x, y) }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tip: Drag time directly on the dial to reposition",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyanPulse,
                    fontSize = 12.sp
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Time & Format Controls
            item {
                StudioSectionCard(title = stringResource(R.string.label_time_control)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = config.useLiveSystemTime,
                            onClick = { viewModel.setTimeMode(true) },
                            label = { Text(stringResource(R.string.sync_live_time)) },
                            modifier = Modifier.weight(1f).testTag("chip_live_time")
                        )
                        FilterChip(
                            selected = !config.useLiveSystemTime,
                            onClick = { viewModel.setTimeMode(false) },
                            label = { Text(stringResource(R.string.manual_time_mode)) },
                            modifier = Modifier.weight(1f).testTag("chip_custom_time")
                        )
                    }

                    if (!config.useLiveSystemTime) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TimeStepper(
                                label = "Hour",
                                value = config.customHour,
                                onDecrement = {
                                    viewModel.setCustomTime((config.customHour + 23) % 24, config.customMinute)
                                },
                                onIncrement = {
                                    viewModel.setCustomTime((config.customHour + 1) % 24, config.customMinute)
                                }
                            )
                            TimeStepper(
                                label = "Minute",
                                value = config.customMinute,
                                onDecrement = {
                                    viewModel.setCustomTime(config.customHour, (config.customMinute + 59) % 60)
                                },
                                onIncrement = {
                                    viewModel.setCustomTime(config.customHour, (config.customMinute + 1) % 60)
                                }
                            )
                        }
                    }

                    StudioToggleRow(
                        label = "24-Hour Clock",
                        checked = config.is24HourFormat,
                        onCheckedChange = viewModel::set24HourFormat
                    )
                    StudioToggleRow(
                        label = "Show Seconds",
                        checked = config.showSeconds,
                        onCheckedChange = viewModel::setShowSeconds
                    )
                    StudioToggleRow(
                        label = "Analog Hands Overlay",
                        checked = config.showAnalogHands,
                        onCheckedChange = viewModel::setShowAnalogHands
                    )
                }
            }

            // 2. Background Image & Photo Picker
            item {
                StudioSectionCard(title = stringResource(R.string.label_background_image)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DialBackgroundPreset.entries.filter { it != DialBackgroundPreset.CUSTOM_PHOTO }
                            .forEach { preset ->
                                FilterChip(
                                    selected = config.backgroundPreset == preset,
                                    onClick = { viewModel.setBackgroundPreset(preset) },
                                    label = { Text(preset.label) }
                                )
                            }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f).testTag("pick_watch_photo_btn")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.pick_gallery_photo))
                        }
                        if (config.customPhotoPath != null) {
                            OutlinedButton(
                                onClick = { viewModel.setBackgroundPreset(DialBackgroundPreset.CUSTOM_PHOTO) }
                            ) {
                                Text("Use Photo")
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Background Dimming (${(config.backgroundDim * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Slider(
                        value = config.backgroundDim,
                        onValueChange = viewModel::setBackgroundDim,
                        valueRange = 0f..0.75f
                    )
                }
            }

            // 3. Time Color & Accent Color
            item {
                StudioSectionCard(title = stringResource(R.string.label_time_color)) {
                    Text("Time Digits Color", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    ColorSwatchRow(
                        selectedHex = config.timeColorHex,
                        onSelect = viewModel::setTimeColor
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Ring & Date Accent Color", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    ColorSwatchRow(
                        selectedHex = config.accentColorHex,
                        onSelect = viewModel::setAccentColor
                    )
                }
            }

            // 4. Time Position, Size, Font & Dial Shape
            item {
                StudioSectionCard(title = stringResource(R.string.label_time_position)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { viewModel.setTimePosition(0f, -0.22f) }) { Text("Top") }
                        OutlinedButton(onClick = { viewModel.setTimePosition(0f, -0.02f) }) { Text("Center") }
                        OutlinedButton(onClick = { viewModel.setTimePosition(0f, 0.18f) }) { Text("Bottom") }
                        OutlinedButton(onClick = { viewModel.setTimePosition(-0.20f, -0.02f) }) { Text("Left") }
                        OutlinedButton(onClick = { viewModel.setTimePosition(0.20f, -0.02f) }) { Text("Right") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Horizontal Offset", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Slider(
                        value = config.timePositionX,
                        onValueChange = { viewModel.setTimePosition(it, config.timePositionY) },
                        valueRange = -0.40f..0.40f
                    )
                    Text("Vertical Offset", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Slider(
                        value = config.timePositionY,
                        onValueChange = { viewModel.setTimePosition(config.timePositionX, it) },
                        valueRange = -0.40f..0.40f
                    )
                    Text("Clock Size (${(config.timeScale * 100).toInt()}%)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Slider(
                        value = config.timeScale,
                        onValueChange = viewModel::setTimeScale,
                        valueRange = 0.75f..1.35f
                    )

                    Text("Font Style", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClockFontStyle.entries.forEach { font ->
                            FilterChip(
                                selected = config.clockFontStyle == font,
                                onClick = { viewModel.setClockFont(font) },
                                label = { Text(font.label) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Bezel Frame", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WatchDialShape.entries.forEach { shape ->
                            FilterChip(
                                selected = config.dialShape == shape,
                                onClick = { viewModel.setDialShape(shape) },
                                label = { Text(shape.label) }
                            )
                        }
                    }
                }
            }

            // 5. Complications (Battery %, Day & Date, Steps, Heart Rate)
            item {
                StudioSectionCard(title = stringResource(R.string.label_dial_widgets)) {
                    StudioToggleRow(
                        label = "Battery Percentage",
                        checked = config.showBattery,
                        onCheckedChange = viewModel::setShowBattery
                    )
                    StudioToggleRow(
                        label = "Day & Date Display",
                        checked = config.showDayAndDate,
                        onCheckedChange = viewModel::setShowDayDate
                    )
                    if (config.showDayAndDate) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DateFormatStyle.entries.forEach { fmt ->
                                FilterChip(
                                    selected = config.dateFormatStyle == fmt,
                                    onClick = { viewModel.setDateFormat(fmt) },
                                    label = { Text(fmt.label) }
                                )
                            }
                        }
                    }
                    StudioToggleRow(
                        label = "Auto Steps Ring & Count",
                        checked = config.showStepsComplication,
                        onCheckedChange = viewModel::setShowStepsComplication
                    )
                    StudioToggleRow(
                        label = "Heart Beat BPM Badge",
                        checked = config.showHeartComplication,
                        onCheckedChange = viewModel::setShowHeartComplication
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = viewModel::resetWatchFaceDefaults,
                        modifier = Modifier.fillMaxWidth().testTag("reset_watch_face_btn")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.reset_defaults))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun StudioToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun TimeStepper(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            IconButton(onClick = onDecrement) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label")
            }
            Text(
                text = String.format("%02d", value),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = onIncrement) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatchRow(
    selectedHex: Long,
    onSelect: (Long) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        WatchColorSwatches.forEach { (name, hex) ->
            val selected = selectedHex == hex
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) CyanPulse else BorderSubtle,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
                    .testTag("swatch_${name.lowercase().replace(' ', '_')}")
            )
        }
    }
}

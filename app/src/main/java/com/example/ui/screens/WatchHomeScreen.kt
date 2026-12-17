package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shop
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceTelemetry
import com.example.model.MainTab
import com.example.model.WatchAppCategory
import com.example.model.WatchAppShortcut
import com.example.model.WatchFaceConfig
import com.example.model.WatchNotificationItem
import com.example.ui.components.SyskaWatchDial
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
import java.time.LocalDateTime

@Composable
fun WatchHomeScreen(
    config: WatchFaceConfig,
    telemetry: DeviceTelemetry,
    mainTimeText: String,
    timeSuffixText: String,
    dateText: String,
    now: LocalDateTime,
    pinnedApps: List<WatchAppShortcut>,
    notifications: List<WatchNotificationItem>,
    onOpenTab: (MainTab) -> Unit,
    onOpenApp: (WatchAppShortcut) -> Unit,
    onCrownTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unreadCount = notifications.count { !it.isRead }
    val latestNotif = notifications.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Brand Pill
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
                        text = stringResource(R.string.watch_model_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanPulse
                    )
                    Text(
                        text = stringResource(R.string.watch_series_badge),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
                FilledTonalButton(
                    onClick = { onOpenTab(MainTab.STUDIO) },
                    modifier = Modifier.testTag("edit_watch_face_quick_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Edit Watch Face",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Edit Face")
                }
            }
        }

        // Hero Interactive Syska SW100 Watch Dial
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(config.accentColorHex).copy(alpha = 0.14f),
                                SurfaceCard
                            )
                        )
                    )
                    .border(1.dp, BorderSubtle, RoundedCornerShape(32.dp))
                    .padding(vertical = 20.dp),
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
                        dialSize = 272.dp,
                        onCrownClick = onCrownTap,
                        onDialClick = { onOpenTab(MainTab.STUDIO) }
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.tap_to_open_apps),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }

        // Live Telemetry Strip (Battery, Steps, BPM, RPM, Flow)
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryChipCard(
                    icon = if (telemetry.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                    label = "Battery",
                    value = "${telemetry.batteryPercent}%",
                    tint = EmeraldFlow,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenTab(MainTab.STUDIO) }
                )
                TelemetryChipCard(
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    label = "Steps",
                    value = "${telemetry.stepsToday}",
                    tint = CyanPulse,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenTab(MainTab.FITNESS) }
                )
                TelemetryChipCard(
                    icon = Icons.Default.Favorite,
                    label = "BPM",
                    value = "${telemetry.heartRateBpm}",
                    tint = RoseHeart,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenTab(MainTab.FITNESS) }
                )
                TelemetryChipCard(
                    icon = Icons.Default.Speed,
                    label = "RPM",
                    value = "${telemetry.rpmCadence}",
                    tint = AmberChrono,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenTab(MainTab.FITNESS) }
                )
            }
        }

        // Pinned Watch Apps Dock (Moment Time Game, WhatsApp, Instagram, Play Store, etc.)
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Watch Dock",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "All Apps →",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanPulse,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenTab(MainTab.APPS) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pinnedApps, key = { it.id }) { app ->
                        WatchDockAppTile(app = app, onClick = { onOpenApp(app) })
                    }
                }
            }
        }

        // Live Notification Banner Card
        item {
            Card(
                onClick = { onOpenTab(MainTab.ALERTS) },
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
                    .testTag("home_notifications_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CyanPulse.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Notifications",
                            tint = CyanPulse
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (latestNotif != null) {
                                "${latestNotif.appName}: ${latestNotif.title}"
                            } else {
                                "All-App Watch Notifications"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = latestNotif?.message
                                ?: "Mirror WhatsApp, Instagram, Play Store & all phone alerts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (unreadCount > 0) {
                        Surface(
                            color = CoralKinetic,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "$unreadCount",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryChipCard(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun WatchDockAppTile(
    app: WatchAppShortcut,
    onClick: () -> Unit
) {
    val (icon, tint) = appVisualStyle(app)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp)
            .testTag("dock_app_${app.id}")
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = app.name,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = app.name,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 11.sp,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun appVisualStyle(app: WatchAppShortcut): Pair<ImageVector, Color> = when (app.id) {
    "moment_game" -> Icons.Default.Games to AmberChrono
    "whatsapp" -> Icons.Default.Chat to EmeraldFlow
    "instagram" -> Icons.Default.CameraAlt to RoseHeart
    "play_store" -> Icons.Default.Shop to CyanPulse
    "flow_session" -> Icons.Default.SelfImprovement to VioletNebula
    "fitness" -> Icons.Default.FitnessCenter to CoralKinetic
    "stopwatch" -> Icons.Default.Timer to CyanPulse
    "torch" -> Icons.Default.FlashlightOn to AmberChrono
    "calculator" -> Icons.Default.Calculate to EmeraldFlow
    "spotify" -> Icons.Default.MusicNote to EmeraldFlow
    "gmail" -> Icons.Default.Mail to CoralKinetic
    "studio" -> Icons.Default.Palette to VioletNebula
    else -> when (app.category) {
        WatchAppCategory.GAME -> Icons.Default.Games to AmberChrono
        WatchAppCategory.SOCIAL -> Icons.Default.Chat to EmeraldFlow
        WatchAppCategory.STORE -> Icons.Default.Shop to CyanPulse
        WatchAppCategory.FITNESS -> Icons.Default.Bolt to CoralKinetic
        WatchAppCategory.UTILITY -> Icons.Default.Timer to CyanPulse
    }
}

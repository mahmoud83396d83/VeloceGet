package com.example.ui

import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.formatBytes
import com.example.ui.theme.WarningOrange
import java.io.File

import android.app.Activity
import com.example.util.AdManager

@Composable
fun SettingsTab(
    isTurboEnabled: Boolean,
    isWifiOnly: Boolean,
    autoPlayOnComplete: Boolean,
    selectedQuality: VideoQuality,
    onToggleTurbo: () -> Unit,
    onToggleWifiOnly: () -> Unit,
    onToggleAutoPlay: () -> Unit,
    onSelectQuality: (VideoQuality) -> Unit,
    onClearCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAdReady by AdManager.isAdReady.collectAsState()

    // Storage stats
    val storageInfo = remember {
        try {
            val path = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
            val stat = StatFs(path.path)
            val totalBytes = stat.blockCountLong * stat.blockSizeLong
            val freeBytes = stat.availableBlocksLong * stat.blockSizeLong
            val usedBytes = totalBytes - freeBytes
            Triple(totalBytes, freeBytes, usedBytes)
        } catch (e: Exception) {
            Triple(100L * 1024 * 1024 * 1024, 60L * 1024 * 1024 * 1024, 40L * 1024 * 1024 * 1024)
        }
    }

    LazyColumn(
        modifier = modifier.padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        // Turbo Acceleration Header Card
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ElectricBlue.copy(alpha = 0.15f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Speed, contentDescription = null, tint = ElectricBlue)
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("Turbo Engine", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                                Text("Multi-thread stream chunking", fontSize = 12.sp, color = TextSecondary)
                            }
                        }

                        Switch(
                            checked = isTurboEnabled,
                            onCheckedChange = { onToggleTurbo() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = ElectricBlue
                            )
                        )
                    }

                    if (isTurboEnabled) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElectricBlue.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Speed Boost Active: 4x Parallel OkHttp Stream Sockets", fontSize = 11.sp, color = ElectricBlue, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Network & Playback Toggles Section
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Preferences", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    // Wi-Fi Only Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Download via Wi-Fi Only", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Pause automatically when on Cellular", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                        Switch(checked = isWifiOnly, onCheckedChange = { onToggleWifiOnly() })
                    }

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                    // Auto Play Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Auto-Play On Completion", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Open in-app player when download completes", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                        Switch(checked = autoPlayOnComplete, onCheckedChange = { onToggleAutoPlay() })
                    }
                }
            }
        }

        // Quality Preset Selector
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Default Download Quality", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VideoQuality.values().forEach { quality ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selectedQuality == quality) ElectricBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                        border = if (selectedQuality == quality) BorderStroke(1.5.dp, ElectricBlue) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedQuality == quality,
                                    onClick = { onSelectQuality(quality) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(quality.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(quality.estBitrate, fontSize = 11.sp, color = TextSecondary)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ElectricBlue.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    quality.badge,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = ElectricBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Storage & Maintenance Card
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Storage & Maintenance", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Device Free Storage", fontSize = 13.sp, color = TextSecondary)
                        Text(formatBytes(storageInfo.second), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ElectricBlue)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { (storageInfo.third.toFloat() / storageInfo.first.toFloat()).coerceIn(0f, 1f) },
                        color = ElectricBlue,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onClearCompleted,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningOrange),
                        border = BorderStroke(1.dp, WarningOrange.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear Completed Download Records", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // AdMob Interstitial Section
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text("AdMob Monitization & Interstitial", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("AdMob App ID", fontSize = 11.sp, color = TextSecondary)
                            Text(AdManager.APP_ID, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isAdReady) SuccessGreen.copy(alpha = 0.15f) else WarningOrange.copy(alpha = 0.15f)
                        ) {
                            Text(
                                if (isAdReady) "Ad Ready" else "Loading Ad...",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAdReady) SuccessGreen else WarningOrange,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Ad Unit ID: ${AdManager.INTERSTITIAL_AD_UNIT_ID}", fontSize = 10.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val activity = context as? Activity
                            if (activity != null) {
                                AdManager.showInterstitialIfReady(activity) {}
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ConnectedTv, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Interstitial Ad Display", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

package com.veyrion.ventixlauncher.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veyrion.ventixlauncher.model.LauncherSection
import com.veyrion.ventixlauncher.model.LauncherSettings
import com.veyrion.ventixlauncher.model.MinecraftStatus
import com.veyrion.ventixlauncher.model.ServerEntry
import com.veyrion.ventixlauncher.model.WorldEntry
import com.veyrion.ventixlauncher.ui.components.VentixGlassCard
import com.veyrion.ventixlauncher.ui.components.VentixPlayButton
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    minecraftStatus: MinecraftStatus,
    settings: LauncherSettings,
    worlds: List<WorldEntry>,
    servers: List<ServerEntry>,
    onPlayClick: () -> Unit,
    onToggleMute: () -> Unit,
    onNavigate: (LauncherSection) -> Unit,
    onImportPackageClick: () -> Unit,
    onLaunchServer: (ServerEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current
    var clockText by remember { mutableStateOf(formatCurrentTime()) }

    LaunchedEffect(settings.showClockOnHome) {
        while (settings.showClockOnHome) {
            clockText = formatCurrentTime()
            delay(15_000)
        }
    }

    val featuredServer = remember(servers) {
        servers.firstOrNull { it.isFavorite } ?: servers.firstOrNull()
    }
    val featuredWorld = remember(worlds) {
        worlds.firstOrNull { it.isFavorite } ?: worlds.firstOrNull()
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Top header bar (kept light so the background MP4 shines in center)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "VENTIX",
                        style = MaterialTheme.typography.displaySmall.copy(
                            letterSpacing = 3.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ventixColors.primaryAccent.copy(alpha = 0.22f))
                            .border(
                                1.dp,
                                ventixColors.primaryAccent.copy(alpha = 0.45f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "LAUNCHER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            ),
                            color = ventixColors.primaryAccent
                        )
                    }
                }
                Text(
                    text = "Minecraft Bedrock Edition • © Veyrion",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (settings.showClockOnHome) {
                    VentixGlassCard(
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }

                // Video mute quick toggle
                if (settings.videoBackgroundEnabled) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ventixColors.glassSurface)
                            .border(1.dp, ventixColors.glassBorder, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = if (settings.videoMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = "Audio de fondo",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Live Minecraft Bedrock status badge
                VentixGlassCard(
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    borderColor = if (minecraftStatus.isInstalled) {
                        Color(0x6634D399)
                    } else {
                        Color(0x66FBBF24)
                    },
                    onClick = { onNavigate(LauncherSection.LIBRARY) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = if (minecraftStatus.isInstalled) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.WarningAmber
                            },
                            contentDescription = null,
                            tint = if (minecraftStatus.isInstalled) Color(0xFF34D399) else Color(0xFFFBBF24),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (minecraftStatus.isInstalled) {
                                "Bedrock v${minecraftStatus.versionName ?: "Detectado"}"
                            } else {
                                "Bedrock no instalado"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Bottom dock: Quick shortcuts on left, primary JUGAR button on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                featuredWorld?.let { world ->
                    VentixGlassCard(
                        modifier = Modifier.width(195.dp),
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(12.dp),
                        onClick = { onNavigate(LauncherSection.WORLDS) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(ventixColors.primaryAccent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = ventixColors.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "MUNDO DESTACADO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color(0xFF94A3B8)
                                )
                                Text(
                                    text = world.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                featuredServer?.let { server ->
                    VentixGlassCard(
                        modifier = Modifier.width(205.dp),
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(12.dp),
                        onClick = { onLaunchServer(server) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(ventixColors.secondaryAccent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Dns,
                                    contentDescription = null,
                                    tint = ventixColors.secondaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "SERVIDOR RÁPIDO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color(0xFF94A3B8)
                                )
                                Text(
                                    text = server.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VentixGlassCard(
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    onClick = onImportPackageClick
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileUpload,
                            contentDescription = "Importar",
                            tint = ventixColors.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Importar",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                VentixPlayButton(
                    isInstalled = minecraftStatus.isInstalled && minecraftStatus.canLaunch,
                    onClick = onPlayClick
                )
            }
        }
    }
}

private fun formatCurrentTime(): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(Date())
}

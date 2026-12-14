package com.veyrion.ventixlauncher.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veyrion.ventixlauncher.model.LauncherSection
import com.veyrion.ventixlauncher.model.MinecraftStatus
import com.veyrion.ventixlauncher.ui.components.VentixGlassCard
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    minecraftStatus: MinecraftStatus,
    worldsCount: Int,
    serversCount: Int,
    onRefreshStatus: () -> Unit,
    onPlayClick: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenMinecraftAppInfo: () -> Unit,
    onImportPackageClick: () -> Unit,
    onNavigate: (LauncherSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Biblioteca",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Estado de Minecraft Bedrock e importación de paquetes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
            OutlinedButton(onClick = onRefreshStatus) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = ventixColors.primaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Verificar", color = Color.White)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left card: Real Minecraft installation inspector
            VentixGlassCard(
                modifier = Modifier.weight(1.35f),
                contentPadding = PaddingValues(16.dp),
                borderColor = if (minecraftStatus.isInstalled) Color(0x5534D399) else Color(0x55FBBF24)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (minecraftStatus.isInstalled) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.WarningAmber
                        },
                        contentDescription = null,
                        tint = if (minecraftStatus.isInstalled) Color(0xFF34D399) else Color(0xFFFBBF24),
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Minecraft Bedrock Edition",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = if (minecraftStatus.isInstalled) {
                                "Instalación oficial detectada"
                            } else {
                                "No se detectó el juego instalado"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (minecraftStatus.isInstalled) Color(0xFF6EE7B7) else Color(0xFFFDE68A)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                InfoLine("Paquete", minecraftStatus.packageName)
                InfoLine(
                    "Versión",
                    minecraftStatus.versionName?.let { "$it (código ${minecraftStatus.versionCode ?: "-"})" }
                        ?: "No disponible"
                )
                InfoLine(
                    "Inicio directo",
                    if (minecraftStatus.canLaunch) "Listo para abrir" else "No disponible"
                )
                InfoLine(
                    "Esquema minecraft://",
                    if (minecraftStatus.supportsDeepLink) "Compatible" else "No registrado"
                )
                minecraftStatus.lastUpdatedMillis?.let { ts ->
                    val formatted = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(ts))
                    InfoLine("Actualizado", formatted)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (minecraftStatus.isInstalled && minecraftStatus.canLaunch) {
                        Button(
                            onClick = onPlayClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ventixColors.primaryAccent,
                                contentColor = Color(0xFF04101A)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Abrir Minecraft", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = onOpenMinecraftAppInfo) {
                            Icon(
                                imageVector = Icons.Rounded.SettingsApplications,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("App Info", color = Color.White)
                        }
                    } else {
                        Button(
                            onClick = onOpenPlayStore,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ventixColors.primaryAccent,
                                contentColor = Color(0xFF04101A)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Instalar desde Play Store", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Right column: Real package importer + section links
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VentixGlassCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = "Importador nativo de Bedrock",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selecciona archivos .mcworld, .mcpack o .mcaddon desde tu teléfono y envíalos directamente a Minecraft Bedrock.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onImportPackageClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ventixColors.secondaryAccent,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Importar archivo", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VentixGlassCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        onClick = { onNavigate(LauncherSection.WORLDS) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = ventixColors.primaryAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$worldsCount Mundos",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Accesos rápidos",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    VentixGlassCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        onClick = { onNavigate(LauncherSection.SERVERS) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = ventixColors.secondaryAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$serversCount Servidores",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Conexión directa",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF94A3B8)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White
        )
    }
}

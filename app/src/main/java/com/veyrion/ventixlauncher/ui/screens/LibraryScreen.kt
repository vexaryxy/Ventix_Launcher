package com.veyrion.ventixlauncher.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veyrion.ventixlauncher.experimental.runtime.RuntimePrepReport
import com.veyrion.ventixlauncher.experimental.runtime.VentixManagedVersion
import com.veyrion.ventixlauncher.model.LauncherSection
import com.veyrion.ventixlauncher.model.MinecraftStatus
import com.veyrion.ventixlauncher.ui.ExperimentalRuntimeUiState
import com.veyrion.ventixlauncher.ui.components.VentixGlassCard
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    minecraftStatus: MinecraftStatus,
    experimentalRuntime: ExperimentalRuntimeUiState,
    worldsCount: Int,
    serversCount: Int,
    onRefreshStatus: () -> Unit,
    onPlayClick: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenMinecraftAppInfo: () -> Unit,
    onImportPackageClick: () -> Unit,
    onImportArchiveClick: () -> Unit,
    onPrepareInstalledRuntime: () -> Unit,
    onPrepareManagedVersion: (String) -> Unit,
    onDeleteManagedVersion: (String) -> Unit,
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
                InfoLine(
                    "Origen",
                    when {
                        minecraftStatus.isFromPlayStore -> "Google Play Store"
                        !minecraftStatus.installerPackage.isNullOrBlank() -> minecraftStatus.installerPackage
                        minecraftStatus.isInstalled -> "Instalación externa"
                        else -> "No disponible"
                    }
                )
                InfoLine(
                    "ABI / Paquetes",
                    "${minecraftStatus.primaryAbi ?: "-"} • ${minecraftStatus.apkPaths.size.coerceAtLeast(if (minecraftStatus.isInstalled) 1 else 0)} APK(s)"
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

        // Stage 1 Experimental Environment Manager (LeviLauncher-inspired architecture, pure Kotlin)
        ExperimentalRuntimeSection(
            minecraftStatus = minecraftStatus,
            experimentalRuntime = experimentalRuntime,
            onImportArchiveClick = onImportArchiveClick,
            onPrepareInstalledRuntime = onPrepareInstalledRuntime,
            onPrepareManagedVersion = onPrepareManagedVersion,
            onDeleteManagedVersion = onDeleteManagedVersion
        )
    }
}

@Composable
private fun ExperimentalRuntimeSection(
    minecraftStatus: MinecraftStatus,
    experimentalRuntime: ExperimentalRuntimeUiState,
    onImportArchiveClick: () -> Unit,
    onPrepareInstalledRuntime: () -> Unit,
    onPrepareManagedVersion: (String) -> Unit,
    onDeleteManagedVersion: (String) -> Unit
) {
    val ventixColors = LocalVentixColors.current
    val busy = experimentalRuntime.importProgress.isImporting || experimentalRuntime.isPreparingRuntime

    VentixGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        borderColor = ventixColors.primaryAccent.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Memory,
                    contentDescription = null,
                    tint = ventixColors.primaryAccent,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = "Entorno Experimental (Etapa 1 — Gestión de Versiones)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Importa copias oficiales (.apk / .apks) o prepara tu instalación verificada en almacenamiento aislado de VENTIX.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (minecraftStatus.isFromPlayStore) Color(0x2234D399) else Color(0x2294A3B8)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (minecraftStatus.isFromPlayStore) {
                        Icons.Rounded.Verified
                    } else {
                        Icons.Rounded.Info
                    },
                    contentDescription = null,
                    tint = if (minecraftStatus.isFromPlayStore) Color(0xFF34D399) else Color(0xFFCBD5E1),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (minecraftStatus.isFromPlayStore) {
                        "Play Store OK"
                    } else {
                        "Sin Play Store"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onPrepareInstalledRuntime,
                enabled = !busy && minecraftStatus.isInstalled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ventixColors.primaryAccent,
                    contentColor = Color(0xFF04101A)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Build,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preparar desde instalación oficial", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onImportArchiveClick,
                enabled = !busy
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Importar APK / APKS oficial", color = Color.White)
            }
        }

        if (experimentalRuntime.importProgress.isImporting) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = ventixColors.primaryAccent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = experimentalRuntime.importProgress.stageLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1)
            )
        } else if (experimentalRuntime.isPreparingRuntime) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = ventixColors.secondaryAccent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Extrayendo librerías nativas en solo lectura y verificando AssetManager…",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1)
            )
        }

        if (experimentalRuntime.managedVersions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0x22FFFFFF))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Perfiles administrados (${experimentalRuntime.managedVersions.size})",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                experimentalRuntime.managedVersions.forEach { profile ->
                    ManagedVersionRow(
                        profile = profile,
                        busy = busy,
                        accent = ventixColors.primaryAccent,
                        onPrepare = { onPrepareManagedVersion(profile.id) },
                        onDelete = { onDeleteManagedVersion(profile.id) }
                    )
                }
            }
        }

        experimentalRuntime.runtimePrepReport?.let { report ->
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0x22FFFFFF))
            Spacer(modifier = Modifier.height(10.dp))
            RuntimePrepReportBlock(report = report)
        }
    }
}

@Composable
private fun ManagedVersionRow(
    profile: VentixManagedVersion,
    busy: Boolean,
    accent: Color,
    onPrepare: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x330F172A))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White
            )
            Text(
                text = "${profile.sourceType.label} • ${profile.abi} • ${profile.apkCount} APK(s)",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = onPrepare,
                enabled = !busy
            ) {
                Text("Preparar entorno", color = accent)
            }
            IconButton(
                onClick = onDelete,
                enabled = !busy
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Eliminar perfil",
                    tint = Color(0xFFF87171)
                )
            }
        }
    }
}

@Composable
private fun RuntimePrepReportBlock(report: RuntimePrepReport) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x44020617))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Diagnóstico del entorno: ${report.targetLabel}",
            style = MaterialTheme.typography.titleSmall,
            color = Color.White
        )
        InfoLine("ABI destino", report.abi)
        InfoLine(
            "Librerías núcleo (.so)",
            if (report.nativeLibsReady) "Completas" else "Incompletas"
        )
        InfoLine(
            "Modo solo lectura (Android 14+)",
            if (report.readOnlyCompliance) "Verificado" else "Requiere atención"
        )
        InfoLine(
            "AssetManager (APKs)",
            if (report.assetPathReady) "Montaje verificado (${report.apkCount})" else "No disponible"
        )

        Spacer(modifier = Modifier.height(2.dp))
        report.libraries.forEach { lib ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = lib.libraryName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
                Text(
                    text = when {
                        !lib.present -> "Ausente"
                        lib.readOnlyEnforced -> "OK • solo lectura (${lib.sizeBytes / 1024} KB)"
                        else -> "Presente (${lib.sizeBytes / 1024} KB)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (lib.present) Color(0xFF6EE7B7) else Color(0xFFFCA5A5)
                )
            }
        }

        if (report.stage2Blockers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Requisitos pendientes para ejecución interna (Etapa 2):",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFDE68A)
            )
            report.stage2Blockers.forEach { blocker ->
                Text(
                    text = "• $blocker",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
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

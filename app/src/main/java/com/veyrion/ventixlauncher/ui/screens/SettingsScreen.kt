package com.veyrion.ventixlauncher.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veyrion.ventixlauncher.model.LauncherSettings
import com.veyrion.ventixlauncher.model.VentixThemePreset
import com.veyrion.ventixlauncher.ui.components.VentixGlassCard
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors
import kotlin.math.roundToInt

private val CustomAccentPalette = listOf(
    0xFF38BDF8L, // Cyan
    0xFFA78BFAL, // Violet
    0xFF34D399L, // Emerald
    0xFFFB7185L, // Rose
    0xFFFBBF24L, // Amber
    0xFF60A5FAL, // Blue
    0xFFF472B6L, // Pink
    0xFFE2E8F0L  // Ice White
)

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    onSelectTheme: (VentixThemePreset) -> Unit,
    onSelectCustomAccent: (Long?) -> Unit,
    onToggleVideoEnabled: (Boolean) -> Unit,
    onToggleVideoMuted: (Boolean) -> Unit,
    onPickCustomVideo: () -> Unit,
    onResetDefaultVideo: () -> Unit,
    onScrimAlphaChange: (Float) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onToggleShowClock: (Boolean) -> Unit,
    onToggleConfirmLaunch: (Boolean) -> Unit,
    onResetAllSettings: () -> Unit,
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
                    text = "Ajustes y Personalización",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Configura el vídeo de fondo, colores, temas y preferencias del launcher",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }

            OutlinedButton(
                onClick = onResetAllSettings,
                border = BorderStroke(1.dp, ventixColors.glassBorder)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Restaurar", color = Color.White)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Column: Video Background & Readability
            VentixGlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = ventixColors.primaryAccent
                    )
                    Text(
                        text = "Vídeo de fondo (Media3 ExoPlayer)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SettingSwitchRow(
                    title = "Reproducir vídeo de fondo",
                    subtitle = "Usa el MP4 en bucle continuo; si se desactiva muestra el fondo animado",
                    checked = settings.videoBackgroundEnabled,
                    onCheckedChange = onToggleVideoEnabled
                )

                SettingSwitchRow(
                    title = "Silenciar audio del vídeo",
                    subtitle = "Evita que el fondo reproduzca sonido sobre el launcher",
                    checked = settings.videoMuted,
                    onCheckedChange = onToggleVideoMuted
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPickCustomVideo,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ventixColors.primaryAccent,
                            contentColor = Color(0xFF04101A)
                        )
                    ) {
                        Text("Elegir otro MP4", fontWeight = FontWeight.Bold)
                    }

                    if (!settings.customVideoUri.isNullOrBlank()) {
                        OutlinedButton(onClick = onResetDefaultVideo) {
                            Text("Usar vídeo VENTIX", color = Color.White)
                        }
                    }
                }

                Text(
                    text = if (settings.customVideoUri.isNullOrBlank()) {
                        "Fuente actual: Vídeo integrado de VENTIX"
                    } else {
                        "Fuente actual: Vídeo personalizado del dispositivo"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(top = 6.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Contraste sobre el vídeo (${(settings.backgroundScrimAlpha * 100).roundToInt()}%)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Slider(
                    value = settings.backgroundScrimAlpha,
                    onValueChange = onScrimAlphaChange,
                    valueRange = 0f..0.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = ventixColors.primaryAccent,
                        activeTrackColor = ventixColors.primaryAccent
                    )
                )

                Text(
                    text = "Opacidad de paneles (${(settings.glassOpacity * 100).roundToInt()}%)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Slider(
                    value = settings.glassOpacity,
                    onValueChange = onGlassOpacityChange,
                    valueRange = 0.35f..0.95f,
                    colors = SliderDefaults.colors(
                        thumbColor = ventixColors.primaryAccent,
                        activeTrackColor = ventixColors.primaryAccent
                    )
                )
            }

            // Right Column: Theme Presets, Accent Colors & Behavior
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VentixGlassCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = ventixColors.primaryAccent
                        )
                        Text(
                            text = "Tema visual y colores",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        VentixThemePreset.entries.forEach { preset ->
                            val selected = settings.themePreset == preset
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) Color(preset.primaryHex).copy(alpha = 0.16f)
                                        else Color.White.copy(alpha = 0.04f)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) Color(preset.primaryHex) else Color(0x1FFFFFFF),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectTheme(preset) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.primaryHex))
                                    )
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = Color.White
                                    )
                                }
                                if (selected && settings.customAccentHex == null) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(preset.primaryHex),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Color de acento personalizado",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFCBD5E1)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CustomAccentPalette.forEach { hex ->
                            val isSelected = settings.customAccentHex == hex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color(0x44FFFFFF),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectCustomAccent(hex) }
                            )
                        }
                    }
                }

                VentixGlassCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = "Comportamiento del launcher",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = "Mostrar reloj en Inicio",
                        subtitle = "Muestra la hora actual en la esquina superior derecha",
                        checked = settings.showClockOnHome,
                        onCheckedChange = onToggleShowClock
                    )
                    SettingSwitchRow(
                        title = "Confirmar antes de abrir Minecraft",
                        subtitle = "Muestra un aviso rápido al pulsar «JUGAR»",
                        checked = settings.confirmBeforeLaunch,
                        onCheckedChange = onToggleConfirmLaunch
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val ventixColors = LocalVentixColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF04101A),
                checkedTrackColor = ventixColors.primaryAccent
            )
        )
    }
}

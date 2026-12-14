package com.veyrion.ventixlauncher.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veyrion.ventixlauncher.BuildConfig
import com.veyrion.ventixlauncher.R
import com.veyrion.ventixlauncher.model.MinecraftStatus
import com.veyrion.ventixlauncher.ui.components.VentixGlassCard
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors

@Composable
fun AboutScreen(
    minecraftStatus: MinecraftStatus,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Información y Versión",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VentixGlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ventix_logo),
                        contentDescription = "VENTIX Icon",
                        modifier = Modifier.size(56.dp)
                    )
                    Column {
                        Text(
                            text = "VENTIX Launcher",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Desarrollado por © Veyrion",
                            style = MaterialTheme.typography.titleMedium,
                            color = ventixColors.primaryAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AboutRow("Versión", "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
                AboutRow("Paquete", BuildConfig.APPLICATION_ID)
                AboutRow("Motor de vídeo", "Android Media3 ExoPlayer")
                AboutRow("Orientación", "Horizontal nativa (Landscape)")
                AboutRow(
                    "Minecraft detectado",
                    if (minecraftStatus.isInstalled) {
                        "Sí (v${minecraftStatus.versionName ?: "Desconocida"})"
                    } else {
                        "No instalado"
                    }
                )
            }

            VentixGlassCard(
                modifier = Modifier.weight(1.15f),
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = "Integración real y límites técnicos",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Detección e inicio oficial: VENTIX detecta la instalación oficial de Minecraft Bedrock Edition (com.mojang.minecraftpe) usando PackageManager y lo abre sin modificar el juego.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Servidores e importación: Envía servidores mediante el esquema minecraft:// e importa paquetes .mcworld, .mcpack y .mcaddon directo al juego.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Limitaciones de Android / Bedrock: Desde Android 11+, Scoped Storage impide a lanzadores externos leer /Android/data/com.mojang.minecraftpe, y Bedrock no expone un enlace público para abrir un mundo local concreto directamente.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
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

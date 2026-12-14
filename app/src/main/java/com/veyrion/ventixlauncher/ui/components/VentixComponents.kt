package com.veyrion.ventixlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veyrion.ventixlauncher.R
import com.veyrion.ventixlauncher.model.MinecraftStatus
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors
import kotlinx.coroutines.delay

@Composable
fun VentixGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ventixColors = LocalVentixColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(ventixColors.glassSurface)
        .border(
            width = 1.dp,
            color = borderColor ?: ventixColors.glassBorder,
            shape = shape
        )
        .let { mod ->
            if (onClick != null) mod.clickable(onClick = onClick) else mod
        }
        .padding(contentPadding)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun VentixPlayButton(
    isInstalled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current
    val pulse = rememberInfiniteTransition(label = "play_pulse")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val gradient = if (isInstalled) {
        Brush.linearGradient(
            colors = listOf(ventixColors.primaryAccent, ventixColors.secondaryAccent)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFF475569), Color(0xFF334155))
        )
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(58.dp)
            .border(
                width = 1.5.dp,
                color = if (isInstalled) {
                    Color.White.copy(alpha = glowAlpha * 0.55f)
                } else {
                    Color.White.copy(alpha = 0.18f)
                },
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        shadowElevation = if (isInstalled) 14.dp else 4.dp
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isInstalled) Icons.Rounded.PlayArrow else Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = if (isInstalled) Color(0xFF04101A) else Color.White,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "JUGAR",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    ),
                    color = if (isInstalled) Color(0xFF04101A) else Color.White
                )
            }
        }
    }
}

@Composable
fun VentixIntroSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    val ventixColors = LocalVentixColors.current
    val logoScale = remember { Animatable(0.84f) }
    val logoAlpha = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (visible) {
            logoAlpha.animateTo(1f, tween(320))
            logoScale.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            delay(650)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(380))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF10192D), Color(0xFF070A11))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_ventix_logo),
                    contentDescription = "VENTIX Logo",
                    modifier = Modifier.size(72.dp)
                )
                Column {
                    Text(
                        text = "VENTIX",
                        style = MaterialTheme.typography.displaySmall.copy(
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "LAUNCHER • © VEYRION",
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 2.sp
                        ),
                        color = ventixColors.primaryAccent
                    )
                }
            }
        }
    }
}

@Composable
fun MinecraftNotInstalledDialog(
    status: MinecraftStatus,
    onDismiss: () -> Unit,
    onOpenPlayStore: () -> Unit
) {
    val ventixColors = LocalVentixColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1525),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        icon = {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Minecraft Bedrock no detectado",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "No se encontró el paquete oficial de Minecraft Bedrock Edition (${status.packageName}) instalado en este dispositivo."
                )
                if (status.isTrialInstalled) {
                    Text(
                        text = "Nota: Se detectó Minecraft Trial, pero VENTIX requiere la versión completa oficial para jugar.",
                        color = Color(0xFFFBBF24),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "VENTIX Launcher ejecuta tu instalación original sin modificar el juego.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8)
                )
            }
        },
        confirmButton = {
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
                Text("Ver en Play Store", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = Color(0xFF94A3B8))
            }
        }
    )
}

@Composable
fun ConfirmLaunchDialog(
    versionName: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ventixColors = LocalVentixColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1525),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        title = {
            Text("Iniciar Minecraft Bedrock", fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                text = "Se abrirá Minecraft Bedrock Edition${
                    if (!versionName.isNullOrBlank()) " (v$versionName)" else ""
                } en tu dispositivo."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ventixColors.primaryAccent,
                    contentColor = Color(0xFF04101A)
                )
            ) {
                Text("Abrir ahora", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, Color(0x33FFFFFF))
            ) {
                Text("Cancelar", color = Color.White)
            }
        }
    )
}

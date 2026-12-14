package com.veyrion.ventixlauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veyrion.ventixlauncher.R
import com.veyrion.ventixlauncher.model.LauncherSection
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors

@Composable
fun VentixNavRail(
    currentSection: LauncherSection,
    onSelectSection: (LauncherSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current
    val railShape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .width(84.dp)
            .fillMaxHeight()
            .clip(railShape)
            .background(ventixColors.glassSurface)
            .border(1.dp, ventixColors.glassBorder, railShape)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Brand emblem at top
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, ventixColors.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .clickable { onSelectSection(LauncherSection.HOME) },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ventix_logo),
                contentDescription = "VENTIX",
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LauncherSection.entries.forEach { section ->
                NavRailItem(
                    section = section,
                    selected = currentSection == section,
                    onClick = { onSelectSection(section) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "VEYRION",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun NavRailItem(
    section: LauncherSection,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ventixColors = LocalVentixColors.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) ventixColors.primaryAccent.copy(alpha = 0.20f) else Color.Transparent,
        animationSpec = tween(200),
        label = "nav_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) ventixColors.primaryAccent else Color(0xFF94A3B8),
        animationSpec = tween(200),
        label = "nav_fg"
    )
    val borderColor = if (selected) ventixColors.primaryAccent.copy(alpha = 0.45f) else Color.Transparent

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = sectionIcon(section),
            contentDescription = section.label,
            tint = contentColor,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = section.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun sectionIcon(section: LauncherSection): ImageVector = when (section) {
    LauncherSection.HOME -> Icons.Rounded.Home
    LauncherSection.LIBRARY -> Icons.Rounded.Apps
    LauncherSection.WORLDS -> Icons.Rounded.Public
    LauncherSection.SERVERS -> Icons.Rounded.Dns
    LauncherSection.SETTINGS -> Icons.Rounded.Settings
    LauncherSection.ABOUT -> Icons.Rounded.Info
}

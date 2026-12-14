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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.veyrion.ventixlauncher.model.WorldEntry
import com.veyrion.ventixlauncher.model.WorldGameMode
import com.veyrion.ventixlauncher.ui.components.VentixGlassCard
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors

@Composable
fun WorldsScreen(
    worlds: List<WorldEntry>,
    onLaunchMinecraft: () -> Unit,
    onImportWorldClick: () -> Unit,
    onSaveWorld: (id: String?, name: String, seed: String, mode: WorldGameMode, notes: String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteWorld: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current
    var favoritesOnly by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingWorld by remember { mutableStateOf<WorldEntry?>(null) }

    val displayedWorlds = remember(worlds, favoritesOnly) {
        val list = if (favoritesOnly) worlds.filter { it.isFavorite } else worlds
        list.sortedByDescending { it.isFavorite }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Mundos",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Organiza tus mundos, semillas e importa archivos .mcworld",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    label = { Text("Favoritos") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (favoritesOnly) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ventixColors.primaryAccent.copy(alpha = 0.25f),
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = ventixColors.primaryAccent,
                        labelColor = Color(0xFFCBD5E1)
                    )
                )

                OutlinedButton(
                    onClick = onImportWorldClick,
                    border = BorderStroke(1.dp, ventixColors.glassBorder)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FileUpload,
                        contentDescription = null,
                        tint = ventixColors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Importar .mcworld", color = Color.White)
                }

                Button(
                    onClick = {
                        editingWorld = null
                        showEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ventixColors.primaryAccent,
                        contentColor = Color(0xFF04101A)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Honest Android / Bedrock limitation notice
        VentixGlassCard(
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            borderColor = ventixColors.primaryAccent.copy(alpha = 0.28f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = ventixColors.primaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Limitación de Android/Bedrock: Por privacidad de almacenamiento (Scoped Storage) y diseño del juego, Android impide leer /Android/data/com.mojang.minecraftpe o iniciar un mundo local concreto directamente. Aquí organizas tus accesos e importas .mcworld directo a Minecraft.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }

        if (displayedWorlds.isEmpty()) {
            VentixGlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp)
            ) {
                Text(
                    text = if (favoritesOnly) "No tienes mundos marcados como favoritos." else "Aún no has agregado accesos a mundos.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pulsa «Nuevo» para guardar tus mundos y semillas, o «Importar .mcworld» para cargar un mundo descargado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 270.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(displayedWorlds, key = { it.id }) { world ->
                    WorldItemCard(
                        world = world,
                        onOpen = onLaunchMinecraft,
                        onToggleFavorite = { onToggleFavorite(world.id) },
                        onEdit = {
                            editingWorld = world
                            showEditor = true
                        },
                        onDelete = { onDeleteWorld(world.id) }
                    )
                }
            }
        }
    }

    if (showEditor) {
        WorldEditorDialog(
            initial = editingWorld,
            onDismiss = { showEditor = false },
            onSave = { name, seed, mode, notes ->
                onSaveWorld(editingWorld?.id, name, seed, mode, notes)
                showEditor = false
            }
        )
    }
}

@Composable
private fun WorldItemCard(
    world: WorldEntry,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ventixColors = LocalVentixColors.current
    VentixGlassCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ventixColors.primaryAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = ventixColors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = world.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = world.gameMode.label + if (world.seed.isNotBlank()) " • Seed: ${world.seed}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = ventixColors.primaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (world.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorito",
                    tint = if (world.isFavorite) Color(0xFFFBBF24) else Color(0xFF94A3B8),
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        if (world.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = world.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Eliminar",
                        tint = Color(0xFFF43F5E),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Button(
                onClick = onOpen,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ventixColors.primaryAccent,
                    contentColor = Color(0xFF04101A)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Abrir Minecraft", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun WorldEditorDialog(
    initial: WorldEntry?,
    onDismiss: () -> Unit,
    onSave: (name: String, seed: String, mode: WorldGameMode, notes: String) -> Unit
) {
    val ventixColors = LocalVentixColors.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var seed by remember { mutableStateOf(initial?.seed ?: "") }
    var mode by remember { mutableStateOf(initial?.gameMode ?: WorldGameMode.SURVIVAL) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1525),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = {
            Text(
                text = if (initial == null) "Nuevo acceso a mundo" else "Editar mundo",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del mundo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = seed,
                    onValueChange = { seed = it },
                    label = { Text("Semilla (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorldGameMode.entries.forEach { option ->
                        val selected = option == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) ventixColors.primaryAccent.copy(alpha = 0.25f)
                                    else Color(0xFF172033)
                                )
                                .border(
                                    1.dp,
                                    if (selected) ventixColors.primaryAccent else Color(0x22FFFFFF),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { mode = option }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (opcional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, seed, mode, notes) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ventixColors.primaryAccent,
                    contentColor = Color(0xFF04101A)
                )
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color(0xFF94A3B8))
            }
        }
    )
}

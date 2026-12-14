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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.veyrion.ventixlauncher.model.ServerEntry
import com.veyrion.ventixlauncher.ui.components.VentixGlassCard
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors

@Composable
fun ServersScreen(
    servers: List<ServerEntry>,
    onLaunchServer: (ServerEntry, directConnect: Boolean) -> Unit,
    onSaveServer: (id: String?, name: String, host: String, port: Int, description: String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteServer: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current
    val clipboard = LocalClipboardManager.current
    var directConnectMode by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingServer by remember { mutableStateOf<ServerEntry?>(null) }

    val sortedServers = remember(servers) {
        servers.sortedByDescending { it.isFavorite }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Servidores",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Guarda tus servidores Bedrock y envíalos a Minecraft con minecraft://",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = directConnectMode,
                    onClick = { directConnectMode = !directConnectMode },
                    label = {
                        Text(if (directConnectMode) "Modo: Conexión directa" else "Modo: Añadir a lista")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ventixColors.secondaryAccent.copy(alpha = 0.28f),
                        selectedLabelColor = Color.White,
                        labelColor = Color(0xFFCBD5E1)
                    )
                )

                Button(
                    onClick = {
                        editingServer = null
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
                    Text("Añadir servidor", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (sortedServers.isEmpty()) {
            VentixGlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp)
            ) {
                Text(
                    text = "No hay servidores guardados",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pulsa «Añadir servidor» para registrar la IP y el puerto de tu servidor Bedrock.",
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
                items(sortedServers, key = { it.id }) { server ->
                    ServerItemCard(
                        server = server,
                        directConnectMode = directConnectMode,
                        onConnect = { onLaunchServer(server, directConnectMode) },
                        onCopyAddress = {
                            clipboard.setText(AnnotatedString("${server.host}:${server.port}"))
                            onShowMessage("Dirección copiada: ${server.host}:${server.port}")
                        },
                        onToggleFavorite = { onToggleFavorite(server.id) },
                        onEdit = {
                            editingServer = server
                            showEditor = true
                        },
                        onDelete = { onDeleteServer(server.id) }
                    )
                }
            }
        }
    }

    if (showEditor) {
        ServerEditorDialog(
            initial = editingServer,
            onDismiss = { showEditor = false },
            onSave = { name, host, port, desc ->
                onSaveServer(editingServer?.id, name, host, port, desc)
                showEditor = false
            }
        )
    }
}

@Composable
private fun ServerItemCard(
    server: ServerEntry,
    directConnectMode: Boolean,
    onConnect: () -> Unit,
    onCopyAddress: () -> Unit,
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
                        .background(ventixColors.secondaryAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Dns,
                        contentDescription = null,
                        tint = ventixColors.secondaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = server.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${server.host}:${server.port}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = ventixColors.primaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (server.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorito",
                    tint = if (server.isFavorite) Color(0xFFFBBF24) else Color(0xFF94A3B8),
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        if (server.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = server.description,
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
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onCopyAddress, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copiar IP",
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(17.dp)
                    )
                }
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
                onClick = onConnect,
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
                Text(
                    text = if (directConnectMode) "Conectar" else "Abrir en MC",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ServerEditorDialog(
    initial: ServerEntry?,
    onDismiss: () -> Unit,
    onSave: (name: String, host: String, port: Int, description: String) -> Unit
) {
    val ventixColors = LocalVentixColors.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var host by remember { mutableStateOf(initial?.host ?: "") }
    var portText by remember { mutableStateOf((initial?.port ?: 19132).toString()) }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    val parsedPort = portText.toIntOrNull()
    val isValid = name.isNotBlank() && host.isNotBlank() && parsedPort != null && parsedPort in 1..65535

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1525),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = {
            Text(
                text = if (initial == null) "Añadir servidor Bedrock" else "Editar servidor",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del servidor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        label = { Text("IP o dominio") },
                        singleLine = true,
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = portText,
                        onValueChange = { input ->
                            portText = input.filter { it.isDigit() }.take(5)
                        },
                        label = { Text("Puerto") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción (opcional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, host, parsedPort ?: 19132, description) },
                enabled = isValid,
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

package com.veyrion.ventixlauncher.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.veyrion.ventixlauncher.data.LauncherPreferencesRepository
import com.veyrion.ventixlauncher.data.MinecraftBridge
import com.veyrion.ventixlauncher.model.LauncherSection
import com.veyrion.ventixlauncher.model.LauncherSettings
import com.veyrion.ventixlauncher.model.MinecraftStatus
import com.veyrion.ventixlauncher.model.ServerEntry
import com.veyrion.ventixlauncher.model.VentixThemePreset
import com.veyrion.ventixlauncher.model.WorldEntry
import com.veyrion.ventixlauncher.model.WorldGameMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class LauncherUiState(
    val currentSection: LauncherSection = LauncherSection.HOME,
    val settings: LauncherSettings = LauncherSettings(),
    val minecraftStatus: MinecraftStatus = MinecraftStatus(),
    val worlds: List<WorldEntry> = emptyList(),
    val servers: List<ServerEntry> = emptyList(),
    val showNotInstalledDialog: Boolean = false,
    val showConfirmLaunchDialog: Boolean = false
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LauncherPreferencesRepository(application.applicationContext)

    private val currentSection = MutableStateFlow(LauncherSection.HOME)
    private val minecraftStatus = MutableStateFlow(
        MinecraftBridge.inspectInstallation(application.applicationContext)
    )
    private val showNotInstalledDialog = MutableStateFlow(false)
    private val showConfirmLaunchDialog = MutableStateFlow(false)

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    val uiState: StateFlow<LauncherUiState> = combine(
        currentSection,
        repository.settingsFlow,
        minecraftStatus,
        repository.worldsFlow,
        repository.serversFlow,
        showNotInstalledDialog,
        showConfirmLaunchDialog
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        LauncherUiState(
            currentSection = values[0] as LauncherSection,
            settings = values[1] as LauncherSettings,
            minecraftStatus = values[2] as MinecraftStatus,
            worlds = values[3] as List<WorldEntry>,
            servers = values[4] as List<ServerEntry>,
            showNotInstalledDialog = values[5] as Boolean,
            showConfirmLaunchDialog = values[6] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(
            minecraftStatus = minecraftStatus.value
        )
    )

    fun navigateTo(section: LauncherSection) {
        currentSection.value = section
    }

    fun showMessage(message: String) {
        _toastMessages.tryEmit(message)
    }

    fun refreshMinecraftStatus() {
        minecraftStatus.value = MinecraftBridge.inspectInstallation(getApplication())
    }

    fun onPlayClicked() {
        refreshMinecraftStatus()
        val status = minecraftStatus.value
        if (!status.isInstalled || !status.canLaunch) {
            showNotInstalledDialog.value = true
            return
        }
        if (uiState.value.settings.confirmBeforeLaunch) {
            showConfirmLaunchDialog.value = true
        } else {
            executeLaunchMinecraft()
        }
    }

    fun confirmAndLaunchMinecraft() {
        showConfirmLaunchDialog.value = false
        executeLaunchMinecraft()
    }

    fun dismissConfirmLaunchDialog() {
        showConfirmLaunchDialog.value = false
    }

    fun dismissNotInstalledDialog() {
        showNotInstalledDialog.value = false
    }

    private fun executeLaunchMinecraft() {
        val result = MinecraftBridge.launchMinecraft(getApplication())
        result.onFailure { error ->
            _toastMessages.tryEmit(error.message ?: "No se pudo abrir Minecraft Bedrock.")
            showNotInstalledDialog.value = true
        }
    }

    fun openPlayStore() {
        showNotInstalledDialog.value = false
        MinecraftBridge.openPlayStoreForMinecraft(getApplication()).onFailure {
            _toastMessages.tryEmit("No se encontró una tienda de aplicaciones disponible.")
        }
    }

    fun openMinecraftAppInfo() {
        MinecraftBridge.openMinecraftAppSettings(getApplication()).onFailure {
            _toastMessages.tryEmit("No se pudo abrir la información de la aplicación.")
        }
    }

    fun importFileToMinecraft(uri: Uri) {
        val result = MinecraftBridge.importFileIntoMinecraft(getApplication(), uri)
        result.onSuccess {
            _toastMessages.tryEmit("Archivo enviado a Minecraft Bedrock para importar.")
        }.onFailure { error ->
            _toastMessages.tryEmit(error.message ?: "Error al enviar el archivo a Minecraft.")
        }
    }

    fun launchServer(server: ServerEntry, directConnect: Boolean = false) {
        refreshMinecraftStatus()
        if (!minecraftStatus.value.isInstalled) {
            showNotInstalledDialog.value = true
            return
        }
        MinecraftBridge.launchServerInMinecraft(getApplication(), server, directConnect)
            .onSuccess { msg -> _toastMessages.tryEmit(msg) }
            .onFailure { err ->
                _toastMessages.tryEmit(err.message ?: "No se pudo abrir el servidor en Minecraft.")
            }
    }

    fun addOrUpdateWorld(
        existingId: String?,
        name: String,
        seed: String,
        gameMode: WorldGameMode,
        notes: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.worlds.toMutableList()
            if (existingId == null) {
                current.add(
                    0,
                    WorldEntry(
                        id = UUID.randomUUID().toString(),
                        name = cleanName,
                        seed = seed.trim(),
                        gameMode = gameMode,
                        notes = notes.trim(),
                        isFavorite = false
                    )
                )
            } else {
                val index = current.indexOfFirst { it.id == existingId }
                if (index >= 0) {
                    val prev = current[index]
                    current[index] = prev.copy(
                        name = cleanName,
                        seed = seed.trim(),
                        gameMode = gameMode,
                        notes = notes.trim()
                    )
                }
            }
            repository.saveWorlds(current)
        }
    }

    fun toggleWorldFavorite(worldId: String) {
        viewModelScope.launch {
            val updated = uiState.value.worlds.map {
                if (it.id == worldId) it.copy(isFavorite = !it.isFavorite) else it
            }
            repository.saveWorlds(updated)
        }
    }

    fun deleteWorld(worldId: String) {
        viewModelScope.launch {
            repository.saveWorlds(uiState.value.worlds.filterNot { it.id == worldId })
        }
    }

    fun addOrUpdateServer(
        existingId: String?,
        name: String,
        host: String,
        port: Int,
        description: String
    ) {
        val cleanName = name.trim()
        val cleanHost = host.trim()
        if (cleanName.isEmpty() || cleanHost.isEmpty()) return
        val safePort = port.coerceIn(1, 65535)
        viewModelScope.launch {
            val current = uiState.value.servers.toMutableList()
            if (existingId == null) {
                current.add(
                    0,
                    ServerEntry(
                        id = UUID.randomUUID().toString(),
                        name = cleanName,
                        host = cleanHost,
                        port = safePort,
                        description = description.trim(),
                        isFavorite = false
                    )
                )
            } else {
                val index = current.indexOfFirst { it.id == existingId }
                if (index >= 0) {
                    val prev = current[index]
                    current[index] = prev.copy(
                        name = cleanName,
                        host = cleanHost,
                        port = safePort,
                        description = description.trim()
                    )
                }
            }
            repository.saveServers(current)
        }
    }

    fun toggleServerFavorite(serverId: String) {
        viewModelScope.launch {
            val updated = uiState.value.servers.map {
                if (it.id == serverId) it.copy(isFavorite = !it.isFavorite) else it
            }
            repository.saveServers(updated)
        }
    }

    fun deleteServer(serverId: String) {
        viewModelScope.launch {
            repository.saveServers(uiState.value.servers.filterNot { it.id == serverId })
        }
    }

    fun selectThemePreset(preset: VentixThemePreset) {
        viewModelScope.launch { repository.setThemePreset(preset) }
    }

    fun selectCustomAccent(hex: Long?) {
        viewModelScope.launch { repository.setCustomAccent(hex) }
    }

    fun setVideoEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setVideoEnabled(enabled) }
    }

    fun setVideoMuted(muted: Boolean) {
        viewModelScope.launch { repository.setVideoMuted(muted) }
    }

    fun updateCustomVideoUri(uri: Uri) {
        val context = getApplication<Application>()
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Some document providers issue temporary grants; still store URI and handle fallback safely
        }
        viewModelScope.launch {
            repository.setCustomVideoUri(uri.toString())
            repository.setVideoEnabled(true)
            _toastMessages.tryEmit("Vídeo de fondo personalizado aplicado.")
        }
    }

    fun resetToDefaultVideo() {
        viewModelScope.launch {
            repository.setCustomVideoUri(null)
            repository.setVideoEnabled(true)
            _toastMessages.tryEmit("Se restauró el vídeo original de VENTIX.")
        }
    }

    fun setScrimAlpha(alpha: Float) {
        viewModelScope.launch { repository.setScrimAlpha(alpha) }
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch { repository.setGlassOpacity(opacity) }
    }

    fun setShowClockOnHome(show: Boolean) {
        viewModelScope.launch { repository.setShowClockOnHome(show) }
    }

    fun setConfirmBeforeLaunch(confirm: Boolean) {
        viewModelScope.launch { repository.setConfirmBeforeLaunch(confirm) }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            repository.resetSettingsToDefault()
            _toastMessages.tryEmit("Ajustes visuales restaurados.")
        }
    }
}

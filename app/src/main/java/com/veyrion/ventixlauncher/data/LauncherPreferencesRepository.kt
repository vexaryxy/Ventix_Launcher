package com.veyrion.ventixlauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.veyrion.ventixlauncher.model.LauncherSettings
import com.veyrion.ventixlauncher.model.ServerEntry
import com.veyrion.ventixlauncher.model.VentixThemePreset
import com.veyrion.ventixlauncher.model.WorldEntry
import com.veyrion.ventixlauncher.model.WorldGameMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.ventixDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ventix_launcher_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val CUSTOM_ACCENT = longPreferencesKey("custom_accent_hex")
        val HAS_CUSTOM_ACCENT = booleanPreferencesKey("has_custom_accent")
        val VIDEO_ENABLED = booleanPreferencesKey("video_bg_enabled")
        val VIDEO_MUTED = booleanPreferencesKey("video_muted")
        val CUSTOM_VIDEO_URI = stringPreferencesKey("custom_video_uri")
        val SCRIM_ALPHA = floatPreferencesKey("background_scrim_alpha")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val SHOW_CLOCK_HOME = booleanPreferencesKey("show_clock_home")
        val CONFIRM_BEFORE_LAUNCH = booleanPreferencesKey("confirm_before_launch")
        val WORLDS_JSON = stringPreferencesKey("worlds_json")
        val SERVERS_JSON = stringPreferencesKey("servers_json")
        val INITIALIZED_DEFAULTS = booleanPreferencesKey("initialized_defaults")
    }

    val settingsFlow: Flow<LauncherSettings> = context.ventixDataStore.data.map { prefs ->
        val hasCustomAccent = prefs[Keys.HAS_CUSTOM_ACCENT] ?: false
        LauncherSettings(
            themePreset = VentixThemePreset.fromId(prefs[Keys.THEME_PRESET]),
            customAccentHex = if (hasCustomAccent) prefs[Keys.CUSTOM_ACCENT] else null,
            videoBackgroundEnabled = prefs[Keys.VIDEO_ENABLED] ?: true,
            videoMuted = prefs[Keys.VIDEO_MUTED] ?: true,
            customVideoUri = prefs[Keys.CUSTOM_VIDEO_URI],
            backgroundScrimAlpha = (prefs[Keys.SCRIM_ALPHA] ?: 0.36f).coerceIn(0f, 0.8f),
            glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: 0.72f).coerceIn(0.35f, 0.95f),
            showClockOnHome = prefs[Keys.SHOW_CLOCK_HOME] ?: true,
            confirmBeforeLaunch = prefs[Keys.CONFIRM_BEFORE_LAUNCH] ?: false
        )
    }

    val worldsFlow: Flow<List<WorldEntry>> = context.ventixDataStore.data.map { prefs ->
        val raw = prefs[Keys.WORLDS_JSON]
        if (raw == null) {
            defaultWorlds()
        } else {
            decodeWorlds(raw)
        }
    }

    val serversFlow: Flow<List<ServerEntry>> = context.ventixDataStore.data.map { prefs ->
        val raw = prefs[Keys.SERVERS_JSON]
        if (raw == null) {
            defaultServers()
        } else {
            decodeServers(raw)
        }
    }

    suspend fun setThemePreset(preset: VentixThemePreset) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = preset.id
            prefs[Keys.HAS_CUSTOM_ACCENT] = false
        }
    }

    suspend fun setCustomAccent(hex: Long?) {
        context.ventixDataStore.edit { prefs ->
            if (hex == null) {
                prefs[Keys.HAS_CUSTOM_ACCENT] = false
                prefs.remove(Keys.CUSTOM_ACCENT)
            } else {
                prefs[Keys.HAS_CUSTOM_ACCENT] = true
                prefs[Keys.CUSTOM_ACCENT] = hex
            }
        }
    }

    suspend fun setVideoEnabled(enabled: Boolean) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.VIDEO_ENABLED] = enabled
        }
    }

    suspend fun setVideoMuted(muted: Boolean) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.VIDEO_MUTED] = muted
        }
    }

    suspend fun setCustomVideoUri(uri: String?) {
        context.ventixDataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(Keys.CUSTOM_VIDEO_URI)
            } else {
                prefs[Keys.CUSTOM_VIDEO_URI] = uri
            }
        }
    }

    suspend fun setScrimAlpha(alpha: Float) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.SCRIM_ALPHA] = alpha.coerceIn(0f, 0.8f)
        }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.GLASS_OPACITY] = opacity.coerceIn(0.35f, 0.95f)
        }
    }

    suspend fun setShowClockOnHome(show: Boolean) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.SHOW_CLOCK_HOME] = show
        }
    }

    suspend fun setConfirmBeforeLaunch(confirm: Boolean) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.CONFIRM_BEFORE_LAUNCH] = confirm
        }
    }

    suspend fun saveWorlds(worlds: List<WorldEntry>) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.WORLDS_JSON] = encodeWorlds(worlds)
            prefs[Keys.INITIALIZED_DEFAULTS] = true
        }
    }

    suspend fun saveServers(servers: List<ServerEntry>) {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.SERVERS_JSON] = encodeServers(servers)
            prefs[Keys.INITIALIZED_DEFAULTS] = true
        }
    }

    suspend fun resetSettingsToDefault() {
        context.ventixDataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = VentixThemePreset.VENTIX_CYAN.id
            prefs[Keys.HAS_CUSTOM_ACCENT] = false
            prefs.remove(Keys.CUSTOM_ACCENT)
            prefs[Keys.VIDEO_ENABLED] = true
            prefs[Keys.VIDEO_MUTED] = true
            prefs.remove(Keys.CUSTOM_VIDEO_URI)
            prefs[Keys.SCRIM_ALPHA] = 0.36f
            prefs[Keys.GLASS_OPACITY] = 0.72f
            prefs[Keys.SHOW_CLOCK_HOME] = true
            prefs[Keys.CONFIRM_BEFORE_LAUNCH] = false
        }
    }

    private fun encodeWorlds(worlds: List<WorldEntry>): String {
        val array = JSONArray()
        worlds.forEach { world ->
            array.put(
                JSONObject().apply {
                    put("id", world.id)
                    put("name", world.name)
                    put("seed", world.seed)
                    put("gameMode", world.gameMode.name)
                    put("notes", world.notes)
                    put("isFavorite", world.isFavorite)
                    put("createdAt", world.createdAt)
                }
            )
        }
        return array.toString()
    }

    private fun decodeWorlds(raw: String): List<WorldEntry> {
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        WorldEntry(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            seed = obj.optString("seed"),
                            gameMode = WorldGameMode.fromName(obj.optString("gameMode")),
                            notes = obj.optString("notes"),
                            isFavorite = obj.optBoolean("isFavorite", false),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeServers(servers: List<ServerEntry>): String {
        val array = JSONArray()
        servers.forEach { server ->
            array.put(
                JSONObject().apply {
                    put("id", server.id)
                    put("name", server.name)
                    put("host", server.host)
                    put("port", server.port)
                    put("description", server.description)
                    put("isFavorite", server.isFavorite)
                }
            )
        }
        return array.toString()
    }

    private fun decodeServers(raw: String): List<ServerEntry> {
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        ServerEntry(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            host = obj.optString("host"),
                            port = obj.optInt("port", 19132),
                            description = obj.optString("description"),
                            isFavorite = obj.optBoolean("isFavorite", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun defaultWorlds(): List<WorldEntry> = listOf(
        WorldEntry(
            id = "world_starter_survival",
            name = "Supervivencia Principal",
            seed = "VENTIX-2026",
            gameMode = WorldGameMode.SURVIVAL,
            notes = "Acceso rápido personalizado. Al pulsar abrir se iniciará Minecraft Bedrock.",
            isFavorite = true
        ),
        WorldEntry(
            id = "world_creative_lab",
            name = "Laboratorio Creativo",
            seed = "",
            gameMode = WorldGameMode.CREATIVE,
            notes = "Pruebas de construcción y redstone.",
            isFavorite = false
        )
    )

    private fun defaultServers(): List<ServerEntry> = listOf(
        ServerEntry(
            id = "srv_hive",
            name = "The Hive",
            host = "geo.hivebedrock.network",
            port = 19132,
            description = "Minijuegos destacados de Bedrock Edition",
            isFavorite = true
        ),
        ServerEntry(
            id = "srv_cubecraft",
            name = "CubeCraft Games",
            host = "play.cubecraft.net",
            port = 19132,
            description = "SkyWars, EggWars y modalidades competitivas",
            isFavorite = false
        )
    )
}

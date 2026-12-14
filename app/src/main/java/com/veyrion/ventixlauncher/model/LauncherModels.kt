package com.veyrion.ventixlauncher.model

enum class LauncherSection(val route: String, val label: String) {
    HOME("home", "Inicio"),
    LIBRARY("library", "Biblioteca"),
    WORLDS("worlds", "Mundos"),
    SERVERS("servers", "Servidores"),
    SETTINGS("settings", "Ajustes"),
    ABOUT("about", "Acerca de")
}

enum class VentixThemePreset(
    val id: String,
    val displayName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val surfaceTintHex: Long
) {
    VENTIX_CYAN(
        id = "ventix_cyan",
        displayName = "Ventix Cyan",
        primaryHex = 0xFF38BDF8,
        secondaryHex = 0xFF6366F1,
        surfaceTintHex = 0xFF0A1424
    ),
    VEYRION_VIOLET(
        id = "veyrion_violet",
        displayName = "Veyrion Violet",
        primaryHex = 0xFFA78BFA,
        secondaryHex = 0xFFEC4899,
        surfaceTintHex = 0xFF140D24
    ),
    EMERALD_BEDROCK(
        id = "emerald_bedrock",
        displayName = "Esmeralda",
        primaryHex = 0xFF34D399,
        secondaryHex = 0xFF10B981,
        surfaceTintHex = 0xFF081A15
    ),
    NETHER_CRIMSON(
        id = "nether_crimson",
        displayName = "Crimson",
        primaryHex = 0xFFFB7185,
        secondaryHex = 0xFFF97316,
        surfaceTintHex = 0xFF1D0D14
    ),
    OBSIDIAN_GOLD(
        id = "obsidian_gold",
        displayName = "Solar Gold",
        primaryHex = 0xFFFBBF24,
        secondaryHex = 0xFFF59E0B,
        surfaceTintHex = 0xFF19130A
    );

    companion object {
        fun fromId(id: String?): VentixThemePreset =
            entries.firstOrNull { it.id == id } ?: VENTIX_CYAN
    }
}

enum class WorldGameMode(val label: String) {
    SURVIVAL("Supervivencia"),
    CREATIVE("Creativo"),
    ADVENTURE("Aventura");

    companion object {
        fun fromName(name: String?): WorldGameMode =
            entries.firstOrNull { it.name == name } ?: SURVIVAL
    }
}

data class WorldEntry(
    val id: String,
    val name: String,
    val seed: String = "",
    val gameMode: WorldGameMode = WorldGameMode.SURVIVAL,
    val notes: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ServerEntry(
    val id: String,
    val name: String,
    val host: String,
    val port: Int = 19132,
    val description: String = "",
    val isFavorite: Boolean = false
)

data class LauncherSettings(
    val themePreset: VentixThemePreset = VentixThemePreset.VENTIX_CYAN,
    val customAccentHex: Long? = null,
    val videoBackgroundEnabled: Boolean = true,
    val videoMuted: Boolean = true,
    val customVideoUri: String? = null,
    val backgroundScrimAlpha: Float = 0.36f,
    val glassOpacity: Float = 0.72f,
    val showClockOnHome: Boolean = true,
    val confirmBeforeLaunch: Boolean = false
)

data class MinecraftStatus(
    val isInstalled: Boolean = false,
    val canLaunch: Boolean = false,
    val supportsDeepLink: Boolean = false,
    val packageName: String = MINECRAFT_PACKAGE,
    val versionName: String? = null,
    val versionCode: Long? = null,
    val lastUpdatedMillis: Long? = null,
    val isTrialInstalled: Boolean = false,
    val installerPackage: String? = null,
    val isFromPlayStore: Boolean = false,
    val primaryAbi: String? = null,
    val splitCount: Int = 0,
    val apkPaths: List<String> = emptyList()
)

const val MINECRAFT_PACKAGE = "com.mojang.minecraftpe"
const val MINECRAFT_TRIAL_PACKAGE = "com.mojang.minecrafttrialpe"
const val PLAY_STORE_PACKAGE = "com.android.vending"

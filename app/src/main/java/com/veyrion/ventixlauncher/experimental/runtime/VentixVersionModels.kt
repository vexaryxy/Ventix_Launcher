package com.veyrion.ventixlauncher.experimental.runtime

enum class VersionSourceType(val label: String) {
    INSTALLED_PLAY_STORE("Instalación Play Store"),
    IMPORTED_ARCHIVE("Paquete APK/APKS importado");

    companion object {
        fun fromName(name: String?): VersionSourceType =
            entries.firstOrNull { it.name == name } ?: IMPORTED_ARCHIVE
    }
}

data class VentixManagedVersion(
    val id: String,
    val displayName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val abi: String,
    val sourceType: VersionSourceType,
    val apkCount: Int,
    val apkPaths: List<String>,
    val profileRootPath: String,
    val libsDirPath: String,
    val createdAtMillis: Long,
    val lastPreparedAtMillis: Long? = null
)

data class PreparedNativeLibStatus(
    val libraryName: String,
    val present: Boolean,
    val readOnlyEnforced: Boolean,
    val sizeBytes: Long
)

data class RuntimePrepReport(
    val targetId: String,
    val targetLabel: String,
    val abi: String,
    val profileRootPath: String,
    val libsDirPath: String,
    val apkCount: Int,
    val assetPathReady: Boolean,
    val nativeLibsReady: Boolean,
    val readOnlyCompliance: Boolean,
    val isAndroid14Plus: Boolean,
    val libraries: List<PreparedNativeLibStatus>,
    val notes: List<String>,
    val stage2Blockers: List<String>
)

data class ImportProgressState(
    val isImporting: Boolean = false,
    val stageLabel: String = ""
)

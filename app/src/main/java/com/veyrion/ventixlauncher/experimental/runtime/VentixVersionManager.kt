package com.veyrion.ventixlauncher.experimental.runtime

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.veyrion.ventixlauncher.data.MinecraftBridge
import com.veyrion.ventixlauncher.model.MINECRAFT_PACKAGE
import com.veyrion.ventixlauncher.model.MinecraftStatus
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Properties
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

/**
 * Stage 1 version & environment storage manager inspired by LeviLauncher's VersionManager
 * and ApkImportManager. Keeps every profile isolated under VENTIX's private app storage
 * without altering the user's official Play Store installation.
 */
class VentixVersionManager internal constructor(
    private val versionsRootDir: File,
    private val libsRootDir: File,
    private val cacheRootDir: File
) {

    constructor(context: Context) : this(
        versionsRootDir = File(context.filesDir, "ventix_versions"),
        libsRootDir = File(context.filesDir, "ventix_libs"),
        cacheRootDir = File(context.cacheDir, "ventix_import_tmp")
    )

    init {
        versionsRootDir.mkdirs()
        libsRootDir.mkdirs()
    }

    fun listManagedVersions(): List<VentixManagedVersion> {
        val dirs = versionsRootDir.listFiles { file -> file.isDirectory } ?: return emptyList()
        return dirs.mapNotNull { dir ->
            val manifest = File(dir, PROFILE_MANIFEST_FILE)
            if (!manifest.isFile) null else readProfileManifest(manifest, dir)
        }.sortedWith(
            compareByDescending<VentixManagedVersion> { it.sourceType == VersionSourceType.INSTALLED_PLAY_STORE }
                .thenByDescending { it.createdAtMillis }
        )
    }

    fun getManagedVersion(versionId: String): VentixManagedVersion? {
        val safeId = sanitizeProfileId(versionId)
        val dir = File(versionsRootDir, safeId)
        val manifest = File(dir, PROFILE_MANIFEST_FILE)
        return if (manifest.isFile) readProfileManifest(manifest, dir) else null
    }

    fun registerOrUpdateInstalledPlayStoreProfile(status: MinecraftStatus): Result<VentixManagedVersion> {
        if (!status.isInstalled || status.apkPaths.isEmpty()) {
            return Result.failure(
                IllegalStateException("Minecraft Bedrock ($MINECRAFT_PACKAGE) no está instalado o no expone rutas APK.")
            )
        }
        val existingApks = status.apkPaths.filter { File(it).isFile }
        if (existingApks.isEmpty()) {
            return Result.failure(
                IllegalStateException("No se pudieron localizar los archivos APK de la instalación oficial.")
            )
        }

        val abi = status.primaryAbi ?: MinecraftBridge.detectPreferredAbi()
        val profileId = INSTALLED_PROFILE_ID
        val profileDir = File(versionsRootDir, profileId).apply { mkdirs() }
        ensureIsolatedGameSubdirs(profileDir)
        val libsDir = File(libsRootDir, "$profileId/$abi").apply { mkdirs() }

        val existing = getManagedVersion(profileId)
        val versionName = status.versionName ?: "Desconocida"
        val versionCode = status.versionCode ?: 0L
        val originLabel = if (status.isFromPlayStore) "Play Store" else "Instalación local"

        val profile = VentixManagedVersion(
            id = profileId,
            displayName = "Oficial $versionName ($originLabel)",
            packageName = MINECRAFT_PACKAGE,
            versionName = versionName,
            versionCode = versionCode,
            abi = abi,
            sourceType = VersionSourceType.INSTALLED_PLAY_STORE,
            apkCount = existingApks.size,
            apkPaths = existingApks,
            profileRootPath = profileDir.absolutePath,
            libsDirPath = libsDir.absolutePath,
            createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
            lastPreparedAtMillis = existing?.lastPreparedAtMillis
        )
        writeProfileManifest(File(profileDir, PROFILE_MANIFEST_FILE), profile)
        return Result.success(profile)
    }

    fun importOfficialArchive(
        context: Context,
        uri: Uri,
        onProgress: (String) -> Unit = {}
    ): Result<VentixManagedVersion> {
        cacheRootDir.mkdirs()
        val displayFileName = resolveDisplayName(context, uri) ?: "minecraft_import.apk"
        val tempArchive = File(cacheRootDir, "import_${System.currentTimeMillis()}.tmp")

        return try {
            onProgress("Copiando archivo seleccionado…")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempArchive).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            } ?: return Result.failure(IllegalStateException("No se pudo abrir el archivo seleccionado."))

            if (tempArchive.length() <= 0L) {
                return Result.failure(IllegalStateException("El archivo seleccionado está vacío."))
            }

            onProgress("Analizando contenido del paquete…")
            val entries = inspectZipEntries(tempArchive)
            val isSingleApk = entries.any { it == "AndroidManifest.xml" }
            val apkEntryNames = entries.filter { name ->
                name.endsWith(".apk", ignoreCase = true) && isSafeZipEntryName(name)
            }

            if (!isSingleApk && apkEntryNames.isEmpty()) {
                return Result.failure(
                    IllegalStateException(
                        "El archivo '$displayFileName' no es un APK válido ni un bundle .apks/.xapk con APKs."
                    )
                )
            }

            val stagingDir = File(cacheRootDir, "stage_${System.currentTimeMillis()}").apply { mkdirs() }
            try {
                val stagedApks = mutableListOf<File>()
                if (isSingleApk) {
                    val baseTarget = File(stagingDir, "base.apk")
                    tempArchive.copyTo(baseTarget, overwrite = true)
                    stagedApks += baseTarget
                } else {
                    onProgress("Extrayendo splits del paquete…")
                    ZipFile(tempArchive).use { zip ->
                        apkEntryNames.forEachIndexed { index, entryName ->
                            val zipEntry = zip.getEntry(entryName) ?: return@forEachIndexed
                            val safeLeaf = File(entryName).name.ifBlank { "split_$index.apk" }
                            val targetFile = File(stagingDir, safeLeaf)
                            zip.getInputStream(zipEntry).use { input ->
                                FileOutputStream(targetFile).use { output ->
                                    input.copyTo(output, bufferSize = 64 * 1024)
                                }
                            }
                            stagedApks += targetFile
                        }
                    }
                }

                onProgress("Validando paquete oficial de Minecraft…")
                val pm = context.packageManager
                var matchedInfo: PackageInfo? = null
                for (apkFile in stagedApks) {
                    val info = getArchiveInfoCompat(pm, apkFile.absolutePath)
                    if (info?.packageName == MINECRAFT_PACKAGE) {
                        matchedInfo = info
                        break
                    }
                }

                val verifiedInfo = matchedInfo ?: return Result.failure(
                    IllegalStateException(
                        "El archivo no pertenece a $MINECRAFT_PACKAGE. Solo se admiten copias oficiales de Minecraft Bedrock."
                    )
                )

                val versionName = verifiedInfo.versionName ?: "Desconocida"
                val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    verifiedInfo.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    verifiedInfo.versionCode.toLong()
                }
                val abi = MinecraftBridge.detectPreferredAbi()
                val profileId = sanitizeProfileId("mc_${versionName}_$versionCode")
                val profileDir = File(versionsRootDir, profileId)
                val apksDir = File(profileDir, "apks")
                val libsDir = File(libsRootDir, "$profileId/$abi")

                if (profileDir.exists()) {
                    profileDir.deleteRecursively()
                }
                if (libsDir.exists()) {
                    libsDir.deleteRecursively()
                }
                apksDir.mkdirs()
                libsDir.mkdirs()
                ensureIsolatedGameSubdirs(profileDir)

                onProgress("Guardando APKs en entorno aislado…")
                val storedApkPaths = stagedApks.map { staged ->
                    val dest = File(apksDir, staged.name)
                    staged.copyTo(dest, overwrite = true)
                    dest.setReadOnly()
                    dest.absolutePath
                }

                onProgress("Extrayendo librerías nativas ($abi) en modo solo lectura…")
                extractNativeLibsFromApks(storedApkPaths, abi, libsDir)

                val profile = VentixManagedVersion(
                    id = profileId,
                    displayName = "Bedrock $versionName",
                    packageName = MINECRAFT_PACKAGE,
                    versionName = versionName,
                    versionCode = versionCode,
                    abi = abi,
                    sourceType = VersionSourceType.IMPORTED_ARCHIVE,
                    apkCount = storedApkPaths.size,
                    apkPaths = storedApkPaths,
                    profileRootPath = profileDir.absolutePath,
                    libsDirPath = libsDir.absolutePath,
                    createdAtMillis = System.currentTimeMillis(),
                    lastPreparedAtMillis = null
                )
                writeProfileManifest(File(profileDir, PROFILE_MANIFEST_FILE), profile)
                Result.success(profile)
            } finally {
                stagingDir.deleteRecursively()
            }
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("Error al importar el paquete: ${e.message ?: "formato inválido"}", e)
            )
        } finally {
            tempArchive.delete()
        }
    }

    fun markProfilePrepared(versionId: String, timestampMillis: Long = System.currentTimeMillis()): VentixManagedVersion? {
        val current = getManagedVersion(versionId) ?: return null
        val updated = current.copy(lastPreparedAtMillis = timestampMillis)
        val manifest = File(File(versionsRootDir, sanitizeProfileId(versionId)), PROFILE_MANIFEST_FILE)
        writeProfileManifest(manifest, updated)
        return updated
    }

    fun deleteManagedVersion(versionId: String): Boolean {
        val safeId = sanitizeProfileId(versionId)
        val profileDeleted = File(versionsRootDir, safeId).let { dir ->
            !dir.exists() || dir.deleteRecursively()
        }
        val libsDeleted = File(libsRootDir, safeId).let { dir ->
            !dir.exists() || dir.deleteRecursively()
        }
        return profileDeleted && libsDeleted
    }

    internal fun ensureIsolatedGameSubdirs(profileDir: File) {
        listOf("files", "data", "cache", "databases").forEach { child ->
            File(profileDir, child).mkdirs()
        }
    }

    internal fun writeProfileManifest(file: File, profile: VentixManagedVersion) {
        file.parentFile?.mkdirs()
        val props = Properties().apply {
            setProperty("id", profile.id)
            setProperty("displayName", profile.displayName)
            setProperty("packageName", profile.packageName)
            setProperty("versionName", profile.versionName)
            setProperty("versionCode", profile.versionCode.toString())
            setProperty("abi", profile.abi)
            setProperty("sourceType", profile.sourceType.name)
            setProperty("apkPaths", profile.apkPaths.joinToString(PATH_SEPARATOR))
            setProperty("profileRootPath", profile.profileRootPath)
            setProperty("libsDirPath", profile.libsDirPath)
            setProperty("createdAtMillis", profile.createdAtMillis.toString())
            profile.lastPreparedAtMillis?.let { setProperty("lastPreparedAtMillis", it.toString()) }
        }
        FileOutputStream(file).use { out ->
            props.store(out, "VENTIX Launcher Stage 1 Managed Version Profile")
        }
    }

    internal fun readProfileManifest(file: File, profileDir: File): VentixManagedVersion? {
        return try {
            val props = Properties()
            FileInputStream(file).use { input ->
                props.load(input)
            }
            val id = props.getProperty("id") ?: profileDir.name
            val apkPaths = props.getProperty("apkPaths")
                ?.split(PATH_SEPARATOR)
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
            VentixManagedVersion(
                id = id,
                displayName = props.getProperty("displayName") ?: id,
                packageName = props.getProperty("packageName") ?: MINECRAFT_PACKAGE,
                versionName = props.getProperty("versionName") ?: "Desconocida",
                versionCode = props.getProperty("versionCode")?.toLongOrNull() ?: 0L,
                abi = props.getProperty("abi") ?: "arm64-v8a",
                sourceType = VersionSourceType.fromName(props.getProperty("sourceType")),
                apkCount = apkPaths.size,
                apkPaths = apkPaths,
                profileRootPath = props.getProperty("profileRootPath") ?: profileDir.absolutePath,
                libsDirPath = props.getProperty("libsDirPath")
                    ?: File(libsRootDir, "$id/${props.getProperty("abi") ?: "arm64-v8a"}").absolutePath,
                createdAtMillis = props.getProperty("createdAtMillis")?.toLongOrNull() ?: 0L,
                lastPreparedAtMillis = props.getProperty("lastPreparedAtMillis")?.toLongOrNull()
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun inspectZipEntries(archive: File): List<String> {
        val names = mutableListOf<String>()
        ZipInputStream(FileInputStream(archive).buffered()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    names += entry.name
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return names
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun getArchiveInfoCompat(pm: PackageManager, archivePath: String): PackageInfo? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    archivePath,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(archivePath, 0)
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val INSTALLED_PROFILE_ID = "installed_official"
        private const val PROFILE_MANIFEST_FILE = "ventix_profile.properties"
        private const val PATH_SEPARATOR = "|"

        fun sanitizeProfileId(raw: String): String {
            val cleaned = raw.lowercase()
                .replace(Regex("[^a-z0-9._-]"), "_")
                .trim('_')
            return cleaned.ifBlank { "profile_${System.currentTimeMillis()}" }
        }

        fun isSafeZipEntryName(entryName: String): Boolean {
            if (entryName.isBlank()) return false
            if (entryName.startsWith("/") || entryName.startsWith("\\")) return false
            val segments = entryName.replace('\\', '/').split('/')
            return segments.none { it == ".." }
        }

        /**
         * Extracts native `.so` files matching [targetAbi] from the supplied APK paths and enforces
         * read-only file permissions (`setReadOnly()`) so Android 14+ W^X dynamic code rules are respected.
         */
        fun extractNativeLibsFromApks(
            apkPaths: List<String>,
            targetAbi: String,
            destinationDir: File
        ): Int {
            destinationDir.mkdirs()
            val libPrefix = "lib/$targetAbi/"
            var extractedCount = 0

            apkPaths.forEach { apkPath ->
                val apkFile = File(apkPath)
                if (!apkFile.isFile) return@forEach
                ZipFile(apkFile).use { zip ->
                    val entries = zip.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        if (entry.isDirectory) continue
                        val name = entry.name
                        if (!name.startsWith(libPrefix) || !name.endsWith(".so")) continue
                        if (!isSafeZipEntryName(name)) continue
                        val leafName = name.removePrefix(libPrefix)
                        if (leafName.contains('/')) continue

                        val targetFile = File(destinationDir, leafName)
                        if (targetFile.exists()) {
                            targetFile.setWritable(true, true)
                        }
                        zip.getInputStream(entry).use { input ->
                            FileOutputStream(targetFile).use { output ->
                                input.copyTo(output, bufferSize = 32 * 1024)
                            }
                        }
                        targetFile.setReadOnly()
                        extractedCount++
                    }
                }
            }
            return extractedCount
        }
    }
}

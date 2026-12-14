package com.veyrion.ventixlauncher.experimental.runtime

import android.content.Context
import android.content.res.AssetManager
import android.os.Build
import com.veyrion.ventixlauncher.model.MINECRAFT_PACKAGE
import java.io.File

/**
 * Stage 1 runtime environment preparer & auditor (paralleling LeviLauncher's GamePackageManager
 * and MinecraftRuntimePreparer without closed `.so` binaries or license bypasses).
 *
 * It prepares isolated storage directories, extracts and verifies ABI native libraries as
 * read-only (Android 14+ W^X compliance), checks AssetManager mounting capability, and produces
 * an explicit report separating what works in Stage 1 from Stage 2 JNI host requirements.
 */
object VentixRuntimePreparer {

    val REQUIRED_CORE_LIBRARIES = listOf(
        "libc++_shared.so",
        "libfmod.so",
        "libMediaDecoders_Android.so",
        "libminecraftpe.so"
    )

    val OPTIONAL_AUX_LIBRARIES = listOf(
        "libHttpClient.Android.so",
        "libmaesdk.so",
        "libPlayFabMultiplayer.so"
    )

    fun prepareAndAudit(
        context: Context,
        versionManager: VentixVersionManager,
        profile: VentixManagedVersion
    ): RuntimePrepReport {
        val profileDir = File(profile.profileRootPath).apply { mkdirs() }
        versionManager.ensureIsolatedGameSubdirs(profileDir)
        val libsDir = File(profile.libsDirPath).apply { mkdirs() }

        val candidateApks = resolveCandidateApkPaths(context, profile)
        if (candidateApks.isNotEmpty()) {
            VentixVersionManager.extractNativeLibsFromApks(
                apkPaths = candidateApks,
                targetAbi = profile.abi,
                destinationDir = libsDir
            )
        }

        val assetPathReady = verifyAssetManagerMounting(candidateApks)
        versionManager.markProfilePrepared(profile.id)

        return auditPreparedDirectories(
            targetId = profile.id,
            targetLabel = profile.displayName,
            abi = profile.abi,
            profileRootDir = profileDir,
            libsDir = libsDir,
            apkCount = candidateApks.size,
            assetPathReady = assetPathReady,
            sdkInt = Build.VERSION.SDK_INT
        )
    }

    internal fun auditPreparedDirectories(
        targetId: String,
        targetLabel: String,
        abi: String,
        profileRootDir: File,
        libsDir: File,
        apkCount: Int,
        assetPathReady: Boolean,
        sdkInt: Int
    ): RuntimePrepReport {
        val inspectedNames = REQUIRED_CORE_LIBRARIES + OPTIONAL_AUX_LIBRARIES.filter {
            File(libsDir, it).isFile
        }
        val libraryStatuses = inspectedNames.map { libName ->
            val file = File(libsDir, libName)
            val exists = file.isFile && file.length() > 0L
            val readOnly = exists && isFileReadOnly(file)
            PreparedNativeLibStatus(
                libraryName = libName,
                present = exists,
                readOnlyEnforced = readOnly,
                sizeBytes = if (exists) file.length() else 0L
            )
        }

        val coreStatuses = libraryStatuses.filter { it.libraryName in REQUIRED_CORE_LIBRARIES }
        val nativeLibsReady = coreStatuses.all { it.present }
        val readOnlyCompliance = libraryStatuses.filter { it.present }.all { it.readOnlyEnforced }
        val isAndroid14Plus = sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

        val notes = buildList {
            add("Perfil aislado preparado en ${profileRootDir.name} (files, data, cache, databases).")
            if (nativeLibsReady) {
                add("Librerías núcleo de Minecraft ($abi) extraídas y verificadas.")
            } else {
                val missing = coreStatuses.filterNot { it.present }.joinToString { it.libraryName }
                add("Faltan librerías nativas para $abi ($missing). Revisa que el APK contenga splits de tu arquitectura.")
            }
            if (isAndroid14Plus) {
                add(
                    if (readOnlyCompliance) {
                        "Cumplimiento Android 14+ W^X activo: librerías marcadas como solo lectura."
                    } else {
                        "Advertencia Android 14+: alguna librería extraída sigue siendo escribible."
                    }
                )
            }
            add(
                if (assetPathReady) {
                    "AssetManager montó correctamente los recursos APK de lectura."
                } else {
                    "No fue posible verificar addAssetPath() sobre los APKs en este dispositivo."
                }
            )
        }

        val stage2Blockers = buildList {
            add("Etapa 2 pendiente: ejecutar libminecraftpe.so dentro de VENTIX exige una clase host Java/JNI compatible (GameActivity + callbacks de Minecraft/FMOD/Xbox) no incluida sin código propietario.")
            add("En Android 14+, el espacio de nombres del linker nativo bloquea dependencias entre .so fuera de APK sin un cargador/relocador nativo compilado con NDK (absent en este entorno sin módulos cerrados).")
            add("La separación de UID entre VENTIX y $MINECRAFT_PACKAGE aísla las partidas de /data/user/0/$MINECRAFT_PACKAGE y los servicios de Play Licensing/Xbox Auth.")
        }

        return RuntimePrepReport(
            targetId = targetId,
            targetLabel = targetLabel,
            abi = abi,
            profileRootPath = profileRootDir.absolutePath,
            libsDirPath = libsDir.absolutePath,
            apkCount = apkCount,
            assetPathReady = assetPathReady,
            nativeLibsReady = nativeLibsReady,
            readOnlyCompliance = readOnlyCompliance,
            isAndroid14Plus = isAndroid14Plus,
            libraries = libraryStatuses,
            notes = notes,
            stage2Blockers = stage2Blockers
        )
    }

    private fun resolveCandidateApkPaths(context: Context, profile: VentixManagedVersion): List<String> {
        val direct = profile.apkPaths.filter { File(it).isFile }
        if (direct.isNotEmpty() || profile.sourceType != VersionSourceType.INSTALLED_PLAY_STORE) {
            return direct
        }
        return try {
            val pkgCtx = context.createPackageContext(
                MINECRAFT_PACKAGE,
                Context.CONTEXT_IGNORE_SECURITY
            )
            val appInfo = pkgCtx.applicationInfo
            buildList {
                appInfo.sourceDir?.takeIf { File(it).isFile }?.let { add(it) }
                appInfo.splitSourceDirs?.forEach { split ->
                    if (!split.isNullOrBlank() && File(split).isFile) add(split)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun verifyAssetManagerMounting(apkPaths: List<String>): Boolean {
        if (apkPaths.isEmpty()) return false
        var assetManager: AssetManager? = null
        return try {
            val constructor = AssetManager::class.java.getDeclaredConstructor()
            constructor.isAccessible = true
            assetManager = constructor.newInstance()
            val addAssetPath = AssetManager::class.java.getMethod("addAssetPath", String::class.java)
            var loadedCount = 0
            apkPaths.forEach { path ->
                val cookie = addAssetPath.invoke(assetManager, path) as? Int ?: 0
                if (cookie != 0) loadedCount++
            }
            loadedCount > 0
        } catch (_: Exception) {
            false
        } finally {
            try {
                assetManager?.close()
            } catch (_: Exception) {
            }
        }
    }

    @android.annotation.SuppressLint("NewApi")
    private fun isFileReadOnly(file: File): Boolean {
        if (!file.exists()) return false
        if (!file.canWrite()) return true
        return try {
            val mode = android.system.Os.stat(file.absolutePath).st_mode
            (mode and 146) == 0 // 0222 octal: no write bits for owner, group, or others
        } catch (_: Throwable) {
            try {
                val perms = java.nio.file.Files.getPosixFilePermissions(file.toPath())
                java.nio.file.attribute.PosixFilePermission.OWNER_WRITE !in perms &&
                    java.nio.file.attribute.PosixFilePermission.GROUP_WRITE !in perms &&
                    java.nio.file.attribute.PosixFilePermission.OTHERS_WRITE !in perms
            } catch (_: Throwable) {
                false
            }
        }
    }
}

package com.veyrion.ventixlauncher.experimental

import com.veyrion.ventixlauncher.experimental.runtime.VentixManagedVersion
import com.veyrion.ventixlauncher.experimental.runtime.VentixRuntimePreparer
import com.veyrion.ventixlauncher.experimental.runtime.VentixVersionManager
import com.veyrion.ventixlauncher.experimental.runtime.VersionSourceType
import com.veyrion.ventixlauncher.model.MINECRAFT_PACKAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class VentixStage1RuntimeTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun zipEntryGuardRejectsTraversalPaths() {
        assertTrue(VentixVersionManager.isSafeZipEntryName("split_config.arm64_v8a.apk"))
        assertTrue(VentixVersionManager.isSafeZipEntryName("lib/arm64-v8a/libminecraftpe.so"))
        assertFalse(VentixVersionManager.isSafeZipEntryName("../evil.apk"))
        assertFalse(VentixVersionManager.isSafeZipEntryName("/etc/passwd"))
        assertFalse(VentixVersionManager.isSafeZipEntryName("splits/../../escape.so"))
    }

    @Test
    fun profilePersistenceAndDeletionRoundTripsCleanly() {
        val versionsRoot = tempFolder.newFolder("versions")
        val libsRoot = tempFolder.newFolder("libs")
        val cacheRoot = tempFolder.newFolder("cache")
        val manager = VentixVersionManager(versionsRoot, libsRoot, cacheRoot)

        val profileDir = File(versionsRoot, "mc_1_21_0").apply { mkdirs() }
        val libsDir = File(libsRoot, "mc_1_21_0/arm64-v8a").apply { mkdirs() }
        val profile = VentixManagedVersion(
            id = "mc_1_21_0",
            displayName = "Bedrock 1.21.0",
            packageName = MINECRAFT_PACKAGE,
            versionName = "1.21.0",
            versionCode = 982100001L,
            abi = "arm64-v8a",
            sourceType = VersionSourceType.IMPORTED_ARCHIVE,
            apkCount = 2,
            apkPaths = listOf("/data/base.apk", "/data/split.apk"),
            profileRootPath = profileDir.absolutePath,
            libsDirPath = libsDir.absolutePath,
            createdAtMillis = 1_700_000_000_000L
        )

        manager.writeProfileManifest(File(profileDir, "ventix_profile.properties"), profile)
        val loaded = manager.listManagedVersions()
        assertEquals(1, loaded.size)
        assertEquals("Bedrock 1.21.0", loaded[0].displayName)
        assertEquals(2, loaded[0].apkCount)
        assertEquals("arm64-v8a", loaded[0].abi)

        val updated = manager.markProfilePrepared("mc_1_21_0", 1_700_000_123_000L)
        assertNotNull(updated)
        assertEquals(1_700_000_123_000L, updated?.lastPreparedAtMillis)

        assertTrue(manager.deleteManagedVersion("mc_1_21_0"))
        assertTrue(manager.listManagedVersions().isEmpty())
    }

    @Test
    fun nativeLibraryExtractionFiltersAbiEnforcesReadOnlyAndAuditsReport() {
        val apkFile = tempFolder.newFile("split_arm64.apk")
        ZipOutputStream(FileOutputStream(apkFile)).use { zos ->
            VentixRuntimePreparer.REQUIRED_CORE_LIBRARIES.forEach { libName ->
                zos.putNextEntry(ZipEntry("lib/arm64-v8a/$libName"))
                zos.write("ELF_MOCK_$libName".toByteArray())
                zos.closeEntry()
            }
            // Also include an unrelated ABI entry that must not be extracted
            zos.putNextEntry(ZipEntry("lib/x86_64/libminecraftpe.so"))
            zos.write("WRONG_ABI".toByteArray())
            zos.closeEntry()
        }

        val profileDir = tempFolder.newFolder("profile")
        val libsDir = tempFolder.newFolder("extracted_libs")

        val extractedCount = VentixVersionManager.extractNativeLibsFromApks(
            apkPaths = listOf(apkFile.absolutePath),
            targetAbi = "arm64-v8a",
            destinationDir = libsDir
        )
        assertEquals(4, extractedCount)

        val report = VentixRuntimePreparer.auditPreparedDirectories(
            targetId = "test_profile",
            targetLabel = "Bedrock Test",
            abi = "arm64-v8a",
            profileRootDir = profileDir,
            libsDir = libsDir,
            apkCount = 1,
            assetPathReady = true,
            sdkInt = 34
        )

        assertTrue(report.nativeLibsReady)
        assertTrue(report.readOnlyCompliance)
        assertTrue(report.isAndroid14Plus)
        assertTrue(report.libraries.all { it.present && it.readOnlyEnforced })
        assertTrue(report.stage2Blockers.isNotEmpty())
    }
}

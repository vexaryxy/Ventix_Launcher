package com.veyrion.ventixlauncher.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.net.toUri
import com.veyrion.ventixlauncher.model.MINECRAFT_PACKAGE
import com.veyrion.ventixlauncher.model.MINECRAFT_TRIAL_PACKAGE
import com.veyrion.ventixlauncher.model.MinecraftStatus
import com.veyrion.ventixlauncher.model.ServerEntry

object MinecraftBridge {

    fun inspectInstallation(context: Context): MinecraftStatus {
        val pm = context.packageManager
        val mainPackageInfo = getPackageInfoCompat(pm, MINECRAFT_PACKAGE)
        val trialPackageInfo = if (mainPackageInfo == null) {
            getPackageInfoCompat(pm, MINECRAFT_TRIAL_PACKAGE)
        } else {
            null
        }

        val launchIntent = pm.getLaunchIntentForPackage(MINECRAFT_PACKAGE)
        val deepLinkIntent = Intent(Intent.ACTION_VIEW, "minecraft://".toUri())
        val supportsDeepLink = pm.resolveActivity(deepLinkIntent, PackageManager.MATCH_DEFAULT_ONLY) != null

        val versionCode = mainPackageInfo?.let { info ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
        }

        return MinecraftStatus(
            isInstalled = mainPackageInfo != null,
            canLaunch = launchIntent != null,
            supportsDeepLink = supportsDeepLink,
            packageName = MINECRAFT_PACKAGE,
            versionName = mainPackageInfo?.versionName,
            versionCode = versionCode,
            lastUpdatedMillis = mainPackageInfo?.lastUpdateTime,
            isTrialInstalled = trialPackageInfo != null
        )
    }

    fun launchMinecraft(context: Context): Result<Unit> {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(MINECRAFT_PACKAGE)
            ?: return Result.failure(
                IllegalStateException("Minecraft Bedrock Edition no está instalado o no tiene actividad principal.")
            )

        return try {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            Result.success(Unit)
        } catch (e: ActivityNotFoundException) {
            Result.failure(IllegalStateException("No se encontró la actividad de Minecraft.", e))
        } catch (e: SecurityException) {
            Result.failure(IllegalStateException("El sistema bloqueó el inicio de Minecraft.", e))
        }
    }

    fun openPlayStoreForMinecraft(context: Context): Result<Unit> {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            "market://details?id=$MINECRAFT_PACKAGE".toUri()
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(marketIntent)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=$MINECRAFT_PACKAGE".toUri()
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun openMinecraftAppSettings(context: Context): Result<Unit> {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", MINECRAFT_PACKAGE, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchServerInMinecraft(
        context: Context,
        server: ServerEntry,
        directConnect: Boolean
    ): Result<String> {
        val status = inspectInstallation(context)
        if (!status.isInstalled) {
            return Result.failure(IllegalStateException("Minecraft Bedrock no está instalado."))
        }

        val uriString = if (directConnect) {
            "minecraft://connect/?serverUrl=${Uri.encode(server.host)}&serverPort=${server.port}"
        } else {
            "minecraft://?addExternalServer=${Uri.encode(server.name)}|${Uri.encode(server.host)}:${server.port}"
        }

        val intent = Intent(Intent.ACTION_VIEW, uriString.toUri()).apply {
            setPackage(MINECRAFT_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(intent)
            val actionLabel = if (directConnect) {
                "Enviando conexión directa a ${server.name}"
            } else {
                "Abriendo ${server.name} en Minecraft Bedrock"
            }
            Result.success(actionLabel)
        } catch (e: ActivityNotFoundException) {
            Result.failure(
                IllegalStateException("Minecraft no aceptó el enlace deep-link ($uriString).", e)
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun importFileIntoMinecraft(context: Context, uri: Uri): Result<Unit> {
        val status = inspectInstallation(context)
        if (!status.isInstalled) {
            return Result.failure(IllegalStateException("Instala Minecraft Bedrock antes de importar archivos."))
        }

        val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val targetedIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            setPackage(MINECRAFT_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        return try {
            context.startActivity(targetedIntent)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            // Some Bedrock builds register generic octet-stream or zip MIME types
            val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/octet-stream")
                setPackage(MINECRAFT_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(fallbackIntent)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(
                        "Minecraft no pudo abrir este archivo. Asegúrate de que sea .mcworld, .mcpack o .mcaddon.",
                        e
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getPackageInfoCompat(pm: PackageManager, packageName: String): PackageInfo? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}

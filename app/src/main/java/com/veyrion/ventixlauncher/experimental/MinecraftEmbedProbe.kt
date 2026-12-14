package com.veyrion.ventixlauncher.experimental

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.ImageReader
import android.os.Build
import com.veyrion.ventixlauncher.model.MINECRAFT_PACKAGE

data class EmbedProbeReport(
    val minecraftInstalled: Boolean,
    val launchActivityName: String?,
    val launchMode: Int?,
    val usesSplitApks: Boolean,
    val hasInjectEventsPermission: Boolean,
    val virtualDisplayLaunchAllowed: Boolean?,
    val supportsInViewEmbedding: Boolean,
    val blockingReasons: List<String>
)

/**
 * Independent technical probe to evaluate whether unmodified Minecraft Bedrock Edition
 * (com.mojang.minecraftpe) can be embedded inside VENTIX's own Activity / Surface on Android.
 *
 * This does NOT modify Minecraft, bypass Android security boundaries, or alter VENTIX's UI.
 */
object MinecraftEmbedProbe {

    private const val PERMISSION_INJECT_EVENTS = "android.permission.INJECT_EVENTS"

    fun runDiagnostic(context: Context): EmbedProbeReport {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(MINECRAFT_PACKAGE)
        val packageInfo = getPackageWithActivities(pm, MINECRAFT_PACKAGE)

        val resolvedActivityInfo = launchIntent?.component?.let { component ->
            packageInfo?.activities?.firstOrNull { it.name == component.className }
        }

        val hasInjectEvents = pm.checkPermission(
            PERMISSION_INJECT_EVENTS,
            context.packageName
        ) == PackageManager.PERMISSION_GRANTED

        val usesSplitApks = !packageInfo?.applicationInfo?.splitSourceDirs.isNullOrEmpty()

        val virtualDisplayAllowed = if (launchIntent != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            probeVirtualDisplayEligibility(context, launchIntent)
        } else {
            null
        }

        return evaluateFeasibility(
            minecraftInstalled = packageInfo != null && launchIntent != null,
            launchActivityName = resolvedActivityInfo?.name ?: launchIntent?.component?.className,
            launchMode = resolvedActivityInfo?.launchMode,
            usesSplitApks = usesSplitApks,
            hasInjectEventsPermission = hasInjectEvents,
            virtualDisplayLaunchAllowed = virtualDisplayAllowed
        )
    }

    internal fun evaluateFeasibility(
        minecraftInstalled: Boolean,
        launchActivityName: String?,
        launchMode: Int?,
        usesSplitApks: Boolean,
        hasInjectEventsPermission: Boolean,
        virtualDisplayLaunchAllowed: Boolean?
    ): EmbedProbeReport {
        val blockers = mutableListOf<String>()

        if (!minecraftInstalled) {
            blockers += "Minecraft Bedrock ($MINECRAFT_PACKAGE) no está instalado en el dispositivo."
        }
        if (virtualDisplayLaunchAllowed != true) {
            blockers += "Android bloquea el lanzamiento de actividades de otro UID sobre un VirtualDisplay privado de terceros."
        }
        if (!hasInjectEventsPermission) {
            blockers += "Falta android.permission.INJECT_EVENTS (permiso de sistema/firma): no se pueden reenviar controles táctiles a otra app en un VirtualDisplay."
        }
        if (launchMode == ActivityInfo.LAUNCH_SINGLE_TASK || launchMode == ActivityInfo.LAUNCH_SINGLE_INSTANCE) {
            blockers += "La actividad principal de Minecraft declara launchMode singleTask/singleInstance, forzando su propia tarea independiente."
        }
        if (usesSplitApks) {
            blockers += "Minecraft está instalado como Split APKs (AAB), lo que impide carga directa monolítica sin desempacar ni alterar el entorno original."
        }

        // Cross-app ActivityEmbedding requires Mojang's manifest opt-in (allowUntrustedActivityEmbedding
        // or knownActivityEmbeddingCerts), and in-process native loading breaks UID/Play/Xbox isolation.
        val supportsInViewEmbedding = minecraftInstalled &&
            virtualDisplayLaunchAllowed == true &&
            hasInjectEventsPermission

        return EmbedProbeReport(
            minecraftInstalled = minecraftInstalled,
            launchActivityName = launchActivityName,
            launchMode = launchMode,
            usesSplitApks = usesSplitApks,
            hasInjectEventsPermission = hasInjectEventsPermission,
            virtualDisplayLaunchAllowed = virtualDisplayLaunchAllowed,
            supportsInViewEmbedding = supportsInViewEmbedding,
            blockingReasons = blockers
        )
    }

    private fun probeVirtualDisplayEligibility(context: Context, launchIntent: Intent): Boolean? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val displayManager = context.getSystemService(DisplayManager::class.java) ?: return null
        val activityManager = context.getSystemService(ActivityManager::class.java) ?: return null

        val imageReader = ImageReader.newInstance(640, 360, PixelFormat.RGBA_8888, 2)
        val virtualDisplay = try {
            displayManager.createVirtualDisplay(
                "ventix_embed_probe",
                640,
                360,
                160,
                imageReader.surface,
                0
            )
        } catch (_: SecurityException) {
            imageReader.close()
            return false
        }

        return try {
            if (virtualDisplay == null) {
                false
            } else {
                activityManager.isActivityStartAllowedOnDisplay(
                    context,
                    virtualDisplay.display.displayId,
                    launchIntent
                )
            }
        } catch (_: SecurityException) {
            false
        } finally {
            virtualDisplay?.release()
            imageReader.close()
        }
    }

    private fun getPackageWithActivities(pm: PackageManager, pkg: String): PackageInfo? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    pkg,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_ACTIVITIES.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES)
            }
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}

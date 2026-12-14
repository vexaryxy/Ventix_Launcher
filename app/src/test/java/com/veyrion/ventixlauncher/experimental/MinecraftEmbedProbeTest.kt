package com.veyrion.ventixlauncher.experimental

import android.content.pm.ActivityInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MinecraftEmbedProbeTest {

    @Test
    fun standardThirdPartyAppWithoutSystemPrivilegesCannotEmbedMinecraftInSurface() {
        val report = MinecraftEmbedProbe.evaluateFeasibility(
            minecraftInstalled = true,
            launchActivityName = "com.mojang.minecraftpe.MainActivity",
            launchMode = ActivityInfo.LAUNCH_SINGLE_TASK,
            usesSplitApks = true,
            hasInjectEventsPermission = false,
            virtualDisplayLaunchAllowed = false
        )

        assertFalse(report.supportsInViewEmbedding)
        assertTrue(report.blockingReasons.any { it.contains("INJECT_EVENTS") })
        assertTrue(report.blockingReasons.any { it.contains("VirtualDisplay") })
        assertTrue(report.blockingReasons.any { it.contains("singleTask") })
    }
}

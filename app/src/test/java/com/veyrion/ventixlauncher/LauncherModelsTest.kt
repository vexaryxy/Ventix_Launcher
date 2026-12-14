package com.veyrion.ventixlauncher

import com.veyrion.ventixlauncher.model.VentixThemePreset
import com.veyrion.ventixlauncher.model.WorldGameMode
import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherModelsTest {

    @Test
    fun themePresetLookupFallsBackToVentixCyan() {
        assertEquals(VentixThemePreset.VENTIX_CYAN, VentixThemePreset.fromId("unknown_id"))
        assertEquals(VentixThemePreset.VEYRION_VIOLET, VentixThemePreset.fromId("veyrion_violet"))
    }

    @Test
    fun worldGameModeLookupFallsBackToSurvival() {
        assertEquals(WorldGameMode.SURVIVAL, WorldGameMode.fromName("INVALID"))
        assertEquals(WorldGameMode.CREATIVE, WorldGameMode.fromName("CREATIVE"))
    }
}

package net.ankio.theme

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** materialkolor TonalSpot 取色：浅/深方案方向正确、种子影响主色 */
class ColorSchemeFromSeedTest {
    @Test fun lightAndDarkSchemesAreSane() {
        val seed = 0xFF3482FF.toInt()
        val light = colorSchemeFromSeed(seed, darkTheme = false)
        val dark = colorSchemeFromSeed(seed, darkTheme = true)
        assertTrue(light.surface.luminance() > 0.8f)
        assertTrue(dark.surface.luminance() < 0.1f)
        assertTrue(light.primary.luminance() < light.onPrimary.luminance())
        assertNotEquals(light.primary, colorSchemeFromSeed(0xFFE53935.toInt(), false).primary)
    }
}

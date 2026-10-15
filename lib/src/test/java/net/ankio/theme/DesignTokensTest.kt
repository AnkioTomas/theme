package net.ankio.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class DesignTokensTest {
    @Test
    fun accentIsSingleBrandBlue() {
        assertEquals(Color(0xFF3A7BFF), DesignPalette.light.accent)
        assertEquals(Color(0xFF5B92FF), DesignPalette.dark.accent)
    }

    @Test
    fun surfacesMatchMockup() {
        assertEquals(Color(0xFFF5F6F8), DesignPalette.light.bg)
        assertEquals(Color.White, DesignPalette.light.card)
        assertEquals(Color(0xFF0E0F12), DesignPalette.dark.bg)
        assertEquals(Color(0xFF1C1D21), DesignPalette.dark.card)
    }

    @Test
    fun materialSchemeUsesFixedPalette() {
        val s = DesignPalette.materialScheme(false)
        assertEquals(DesignPalette.light.accent, s.primary)
        assertEquals(DesignPalette.light.bg, s.background)
        assertEquals(DesignPalette.light.card, s.surfaceContainerLow)
        val d = DesignPalette.materialScheme(true)
        assertEquals(DesignPalette.dark.accent, d.primary)
        assertEquals(DesignPalette.dark.card, d.surfaceContainer)
    }

    @Test
    fun miuixColorsUseFixedPalette() {
        val c = DesignPalette.miuixColors(false)
        assertEquals(DesignPalette.light.accent, c.primary)
        assertEquals(DesignPalette.light.card, c.surfaceContainer)
        assertEquals(DesignPalette.dark.bg, DesignPalette.miuixColors(true).background)
    }

    @Test
    fun dimensAndType() {
        val t = DesignTokens(DesignPalette.light)
        assertEquals(16.dp, t.dimens.pageMargin)
        assertEquals(20.dp, t.dimens.cardRadius)
        assertEquals(30.sp, t.type.pageTitle.fontSize)
        assertEquals(32.sp, t.type.bigNumber.fontSize)
    }
}

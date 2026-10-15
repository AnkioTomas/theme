package net.ankio.theme.compat

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test

class AnchoredListPopupPositionProviderTest {
    private val window = IntSize(1000, 2000)
    private val popup = IntSize(400, 300)

    @Test fun placesBelowAnchorStartAligned() {
        val p = AnchoredListPopupPositionProvider(false, IntOffset.Zero, 0)
        assertEquals(IntOffset(50, 260), p.calculatePosition(IntRect(50, 200, 250, 260), window, LayoutDirection.Ltr, popup))
    }

    @Test fun endAlignedAndClampedInsideWindow() {
        val p = AnchoredListPopupPositionProvider(true, IntOffset.Zero, 0)
        assertEquals(IntOffset(550, 260), p.calculatePosition(IntRect(700, 200, 950, 260), window, LayoutDirection.Ltr, popup))
        val s = AnchoredListPopupPositionProvider(false, IntOffset.Zero, 0)
        assertEquals(600, s.calculatePosition(IntRect(900, 200, 990, 260), window, LayoutDirection.Ltr, popup).x)
    }

    @Test fun flipsAboveWhenNoRoomBelow() {
        val p = AnchoredListPopupPositionProvider(false, IntOffset.Zero, 0)
        assertEquals(1500, p.calculatePosition(IntRect(0, 1800, 200, 1900), window, LayoutDirection.Ltr, popup).y)
    }
}

package com.karasu256.karasulab.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShellPanesTest {
    @Test
    fun dragContentUsesTheWidthsAtGrabTimeExcludingTheDivider() {
        val panes = checkNotNull(shellPanes(1000.dp))
        assertEquals(ShellPaneWidths(400.dp, 568.dp), panes.resizeWidths(400.dp))
        assertEquals(ShellPaneWidths(580.dp, 388.dp), panes.resizeWidths(580.dp))
        assertEquals(ShellPaneWidths(240.dp, 320.dp), panes.resizeWidths(null))
    }

    @Test
    fun grabbingDuringAnEdgeTransitionPreservesTheVisibleWidths() {
        val panes = checkNotNull(shellPanes(1000.dp))
        assertEquals(ShellPaneWidths(0.dp, 984.dp), panes.resizeWidths(-16.dp))
        assertEquals(ShellPaneWidths(984.dp, 0.dp), panes.resizeWidths(984.dp))
    }

    @Test
    fun fixedFoldPositionDoesNotOverrideContentMeasurementDuringResize() {
        val panes = checkNotNull(shellPanes(720.dp, foldLeft = 360.dp))
        assertEquals(240.dp, panes.minNavigation)
        assertEquals(320.dp, panes.minContent)
        assertEquals(360.dp, panes.navigationWidth(0.5f))
    }

    @Test
    fun wideWindowsOnlySplitWhenADetailIsOpen() {
        val tablet = checkNotNull(shellPanes(1000.dp))
        val fold = checkNotNull(shellPanes(720.dp, foldLeft = 360.dp))
        for (panes in listOf(tablet, fold)) {
            assertEquals(ShellPaneMode.Navigation, panes.displayMode(false, ShellPaneMode.Both))
            assertEquals(ShellPaneMode.Both, panes.displayMode(true, ShellPaneMode.Both))
            assertEquals(ShellPaneMode.Navigation, panes.displayMode(false, ShellPaneMode.Content))
        }
        assertEquals(ShellPaneMode.Content, tablet.displayMode(true, ShellPaneMode.Content))
        assertEquals(ShellPaneMode.Content, fold.displayMode(true, ShellPaneMode.Content))
        assertEquals(ShellPaneMode.Navigation, fold.displayMode(true, ShellPaneMode.Navigation))
    }

    @Test
    fun draggingCanCrossBothMinimumWidthsButStaysInsideTheWindow() {
        val panes = checkNotNull(shellPanes(1000.dp))
        assertEquals(120.dp, panes.dragPosition(panes.minLeft, -120.dp))
        assertEquals(768.dp, panes.dragPosition(panes.maxLeft, 120.dp))
        assertEquals(0.dp, panes.dragPosition(panes.minLeft, -500.dp))
        assertEquals(panes.availableWidth, panes.dragPosition(panes.maxLeft, 500.dp))
    }

    @Test
    fun releasingNearTheLeftEdgeMaximizesContentIncludingTheDividerSpace() {
        val panes = checkNotNull(shellPanes(1000.dp))
        val mode = panes.releaseMode(24.dp)
        assertEquals(ShellPaneMode.Content, mode)
        assertEquals(0.dp, panes.targetPosition(24.dp, mode) + panes.dividerWidth)
    }

    @Test
    fun releasingNearTheRightEdgeClosesContentIncludingTheDividerSpace() {
        val panes = checkNotNull(shellPanes(1000.dp))
        val position = panes.availableWidth - 24.dp
        val mode = panes.releaseMode(position)
        assertEquals(ShellPaneMode.Navigation, mode)
        assertEquals(1000.dp, panes.targetPosition(position, mode))
    }

    @Test
    fun releasingJustOutsideEachSnapZoneRestoresTheMinimumWidth() {
        val panes = checkNotNull(shellPanes(1000.dp))
        val left = 25.dp
        val right = panes.availableWidth - 25.dp
        assertEquals(240.dp, panes.targetPosition(left, panes.releaseMode(left)))
        assertEquals(648.dp, panes.targetPosition(right, panes.releaseMode(right)))
        assertEquals(500.dp, panes.targetPosition(500.dp, panes.releaseMode(500.dp)))
    }

    @Test
    fun aFixedHingeNeverSnaps() {
        val panes = checkNotNull(shellPanes(720.dp, foldLeft = 360.dp))
        assertEquals(ShellPaneMode.Both, panes.releaseMode(0.dp))
        assertEquals(ShellPaneMode.Both, panes.releaseMode(panes.availableWidth))
    }

    @Test
    fun resizingStopsAtBothMinimumWidths() {
        val panes = checkNotNull(shellPanes(1000.dp))
        assertEquals(240.dp, panes.navigationWidth(0f))
        assertEquals(320.dp, 1000.dp - panes.dividerWidth - panes.navigationWidth(1f))
        assertEquals(484.dp, panes.navigationWidth(0.5f))
    }

    @Test
    fun singlePaneWhenBothMinimumWidthsAndDividerCannotFit() {
        assertNull(shellPanes(591.dp))
        val panes = checkNotNull(shellPanes(592.dp))
        assertEquals(240.dp, panes.navigationWidth(1f))
        assertEquals(panes.minLeft, panes.maxLeft)
    }

    @Test
    fun foldPositionOverridesTheSavedTabletWidth() {
        val panes = checkNotNull(shellPanes(720.dp, foldLeft = 350.dp, dividerWidth = 20.dp))
        assertEquals(350.dp, panes.navigationWidth(0f))
        assertEquals(350.dp, panes.navigationWidth(1f))
        assertEquals(370.dp, panes.navigationWidth(0.4f) + panes.dividerWidth)
    }

    @Test
    fun foldMustLeaveEnoughSpaceOnEachSide() {
        assertNull(shellPanes(720.dp, foldLeft = 239.dp))
        assertNull(shellPanes(720.dp, foldLeft = 390.dp, dividerWidth = 11.dp))
        val panes = checkNotNull(shellPanes(640.dp, foldLeft = 320.dp))
        assertEquals(320.dp, panes.navigationWidth(0.4f))
        assertEquals(0.dp, panes.dividerWidth)
    }
}

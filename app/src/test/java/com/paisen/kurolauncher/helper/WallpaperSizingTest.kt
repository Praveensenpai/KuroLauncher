package com.paisen.kurolauncher.helper

import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperSizingTest {
    @Test
    fun calculateSampleSizeUsesPowerOfTwoDownsampling() {
        assertEquals(1, calculateSampleSize(1080, 2400, 1080, 2400))
        assertEquals(1, calculateSampleSize(1800, 3600, 1080, 2400))
        assertEquals(2, calculateSampleSize(2160, 4800, 1080, 2400))
        assertEquals(4, calculateSampleSize(4320, 9600, 1080, 2400))
        assertEquals(8, calculateSampleSize(8640, 19200, 1080, 2400))
    }

    @Test
    fun calculateSampleSizeGuardsInvalidDimensions() {
        assertEquals(1, calculateSampleSize(0, 1000, 1080, 2400))
        assertEquals(1, calculateSampleSize(1000, 1000, 0, 2400))
    }

    @Test
    fun calculateTargetDimensionsPreservesAspectRatioForCenterCrop() {
        val (w, h) = calculateTargetDimensions(4000, 3000, 1080, 2400)
        assertEquals(3200, w)
        assertEquals(2400, h)
    }

    @Test
    fun calculateTargetDimensionsDoesNotUpscaleSmallerImages() {
        assertEquals(Pair(800, 600), calculateTargetDimensions(800, 600, 1080, 2400))
    }
}

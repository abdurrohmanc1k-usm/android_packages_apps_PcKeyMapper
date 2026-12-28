package org.lineageos.pckeymapper.core

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/** The game window in pixels. Controls keep their place as fractions of it. */
data class WindowSize(val width: Float, val height: Float) {
    val shortSide: Float get() = min(width, height)
    val isEmpty: Boolean get() = width <= 0f || height <= 0f
}

data class PxPoint(val x: Float, val y: Float)

data class PxRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun isContaining(x: Float, y: Float): Boolean = x in left..right && y in top..bottom
}

object Geometry {
    fun clampUnit(value: Float): Float = max(0f, min(1f, value))

    fun clampRange(value: Float, low: Float, high: Float): Float = max(low, min(high, value))

    fun buildCircle(x: Float, y: Float, radius: Float, window: WindowSize): PxRect {
        val cx = x * window.width
        val cy = y * window.height
        val r = radius * window.shortSide
        return PxRect(cx - r, cy - r, cx + r, cy + r)
    }

    /** Radius, as a fraction of the short side, of the circle at (x, y) that reaches the pixel. */
    fun findRadiusTo(x: Float, y: Float, px: Float, py: Float, window: WindowSize): Float {
        val distance = hypot(px - x * window.width, py - y * window.height)
        return clampRange(distance / window.shortSide, MIN_RADIUS, MAX_RADIUS)
    }

    // 1% of the short side: a circle about 22 px wide on a 1080 px screen, small enough for a row of toolbar
    // icons (#673). Saved layouts stay as they are: every older radius is above it.
    const val MIN_RADIUS = 0.01f
    const val MAX_RADIUS = 0.3f
}

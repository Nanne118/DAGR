package org.dagr.navigation

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal fun normalizeDegrees(value: Float): Float = ((value % 360f) + 360f) % 360f

/**
 * Heading in degrees clockwise from magnetic north of the direction the user is facing, from a
 * 3x3 rotation matrix (device to world East/North/Up) already remapped to the screen orientation.
 *
 * It uses the horizontal part of (screen-up axis minus screen-normal axis). Lying flat that is the
 * top edge of the phone, held upright it is the direction the back camera faces, and it blends
 * smoothly in between. The azimuth from SensorManager.getOrientation instead becomes unstable and
 * swings as the phone is raised towards upright.
 *
 * Returns null when the direction is undefined (screen tilted face-down past vertical).
 */
internal fun headingFromRotationMatrix(rotation: FloatArray): Float? {
    val east = rotation[1] - rotation[2]
    val north = rotation[4] - rotation[5]
    if (hypot(east, north) < 0.2f) return null
    return normalizeDegrees(Math.toDegrees(atan2(east, north).toDouble()).toFloat())
}

/**
 * Exponential low-pass filter on the heading's unit vector, so smoothing works across the
 * 359°/0° wrap. [smoothing] is the weight of each new sample (0 < smoothing <= 1).
 */
internal class HeadingSmoother(private val smoothing: Float) {
    private var x = Float.NaN
    private var y = Float.NaN

    fun update(heading: Float): Float {
        val radians = Math.toRadians(heading.toDouble())
        val sampleX = cos(radians).toFloat()
        val sampleY = sin(radians).toFloat()
        if (x.isNaN()) {
            x = sampleX
            y = sampleY
        } else {
            x += smoothing * (sampleX - x)
            y += smoothing * (sampleY - y)
        }
        return normalizeDegrees(Math.toDegrees(atan2(y, x).toDouble()).toFloat())
    }
}

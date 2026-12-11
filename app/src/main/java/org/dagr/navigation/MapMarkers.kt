package org.dagr.navigation

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface

private const val OUTLINE_COLOR = 0xFF111713.toInt()
private const val HIGHLIGHT_COLOR = 0xFFFFFFFF.toInt()

/**
 * Waypoint marker: the set's shape in the set's colour, with the waypoint number inside.
 * The active (selected) waypoint gets a white outline instead of a dark one.
 */
internal fun drawWaypointMarker(style: SetStyle, label: String?, sizePx: Int, active: Boolean = false): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val size = sizePx.toFloat()
    val stroke = size * if (active) 0.12f else 0.08f
    val inset = stroke / 2f + 1f
    val path = Path()
    var textCenterY = size / 2f
    when (style.shape) {
        MarkerShape.CIRCLE -> path.addCircle(size / 2f, size / 2f, size / 2f - inset, Path.Direction.CW)
        MarkerShape.KITE -> {
            path.moveTo(size / 2f, inset)
            path.lineTo(size - inset, size / 2f)
            path.lineTo(size / 2f, size - inset)
            path.lineTo(inset, size / 2f)
            path.close()
        }
        MarkerShape.TRIANGLE -> {
            val top = inset
            val bottom = size - inset
            path.moveTo(size / 2f, top)
            path.lineTo(size - inset, bottom)
            path.lineTo(inset, bottom)
            path.close()
            textCenterY = (top + 2f * bottom) / 3f
        }
    }
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.color.toInt() })
    canvas.drawPath(
        path,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeJoin = Paint.Join.ROUND
            color = if (active) HIGHLIGHT_COLOR else OUTLINE_COLOR
        }
    )

    if (!label.isNullOrEmpty()) {
        val textSize = size * when {
            label.length >= 3 -> 0.28f
            style.shape == MarkerShape.TRIANGLE -> 0.32f
            else -> 0.40f
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textAlign = Paint.Align.CENTER
            this.textSize = textSize
            typeface = Typeface.DEFAULT_BOLD
        }
        val halo = Paint(fill).apply {
            color = OUTLINE_COLOR
            this.style = Paint.Style.STROKE
            strokeWidth = textSize * 0.18f
            strokeJoin = Paint.Join.ROUND
        }
        val baseline = textCenterY - (fill.ascent() + fill.descent()) / 2f
        canvas.drawText(label, size / 2f, baseline, halo)
        canvas.drawText(label, size / 2f, baseline, fill)
    }
    return bitmap
}

/**
 * Own position marker: a white arrow pointing along the true heading, or a white bullseye when the
 * heading is unknown. White and black keep it distinct from every waypoint set colour.
 */
internal fun drawOwnshipMarker(trueHeading: Float?, sizePx: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val size = sizePx.toFloat()
    val center = size / 2f
    canvas.drawCircle(center, center, size / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55111713 })
    val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = size * 0.07f
        strokeJoin = Paint.Join.ROUND
        color = OUTLINE_COLOR
    }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = HIGHLIGHT_COLOR }
    if (trueHeading == null) {
        canvas.drawCircle(center, center, size * 0.28f, fill)
        canvas.drawCircle(center, center, size * 0.28f, outline)
        canvas.drawCircle(center, center, size * 0.09f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = OUTLINE_COLOR })
    } else {
        canvas.rotate(trueHeading, center, center)
        val arrow = Path().apply {
            moveTo(center, size * 0.10f)
            lineTo(size * 0.80f, size * 0.84f)
            lineTo(center, size * 0.64f)
            lineTo(size * 0.20f, size * 0.84f)
            close()
        }
        canvas.drawPath(arrow, fill)
        canvas.drawPath(arrow, outline)
    }
    return bitmap
}

package org.dagr.navigation

enum class MarkerShape { CIRCLE, KITE, TRIANGLE }

data class SetStyle(val shape: MarkerShape, val color: Long)

/** Marker colours for waypoint sets, chosen to stand out on OpenStreetMap tiles. */
internal val SET_COLORS = longArrayOf(
    0xFFF57C00, // orange
    0xFFD500F9, // magenta
    0xFF2979FF, // blue
    0xFFD50000, // red
    0xFF00BFA5  // teal
)

/** Number of distinct shape and colour combinations before styles repeat. */
internal val SET_STYLE_COUNT = MarkerShape.entries.size * SET_COLORS.size

/**
 * Style for a set's [styleIndex]. Shape and colour both change from one set to the next, and
 * because 3 shapes and 5 colours share no factor, the first 15 sets all get different combinations.
 */
internal fun setStyle(styleIndex: Int): SetStyle {
    val index = Math.floorMod(styleIndex, SET_STYLE_COUNT)
    return SetStyle(
        shape = MarkerShape.entries[index % MarkerShape.entries.size],
        color = SET_COLORS[index % SET_COLORS.size]
    )
}

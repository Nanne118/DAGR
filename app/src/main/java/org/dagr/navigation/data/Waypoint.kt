package org.dagr.navigation.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "collections")
data class WaypointCollection(
    @PrimaryKey val id: String,
    val name: String,
    /** Picks the set's map marker shape and colour (see SetStyle); assigned once, never reused. */
    @ColumnInfo(defaultValue = "0") val styleIndex: Int = 0
)

@Entity(
    tableName = "waypoints",
    foreignKeys = [
        ForeignKey(
            entity = WaypointCollection::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("collectionId")]
)
data class Waypoint(
    @PrimaryKey val id: String,
    val collectionId: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    /** Number shown on the waypoint's marker: 1, 2, 3… within its set, kept when edited. */
    @ColumnInfo(defaultValue = "0") val number: Int = 0
)

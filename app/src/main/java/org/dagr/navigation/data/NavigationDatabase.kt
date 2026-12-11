package org.dagr.navigation.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface NavigationDao {
    @Query("SELECT * FROM collections ORDER BY name COLLATE NOCASE")
    fun observeCollections(): Flow<List<WaypointCollection>>

    @Query("SELECT * FROM waypoints WHERE collectionId = :collectionId ORDER BY number, name COLLATE NOCASE")
    fun observeWaypoints(collectionId: String): Flow<List<Waypoint>>

    @Query("SELECT * FROM waypoints ORDER BY collectionId, number")
    fun observeAllWaypoints(): Flow<List<Waypoint>>

    /** Next free marker number in a set: one past the highest, so numbers are never reused. */
    @Query("SELECT COALESCE(MAX(number), 0) + 1 FROM waypoints WHERE collectionId = :collectionId")
    suspend fun nextWaypointNumber(collectionId: String): Int

    /** Next set style: one past the highest, so each new set gets a new shape/colour combination. */
    @Query("SELECT COALESCE(MAX(styleIndex), -1) + 1 FROM collections")
    suspend fun nextStyleIndex(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCollection(collection: WaypointCollection)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaypoint(waypoint: Waypoint)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaypoints(waypoints: List<Waypoint>)

    @Query("DELETE FROM waypoints WHERE id = :waypointId")
    suspend fun deleteWaypoint(waypointId: String)
}

/**
 * Version 2 adds the set marker style and per-set waypoint numbers. Existing sets get styles in
 * creation order and existing waypoints are numbered 1, 2, 3… per set in creation order
 * (rowid order; Room's REPLACE on edit gave edited waypoints a newer rowid).
 */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `collections` ADD COLUMN `styleIndex` INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "UPDATE `collections` SET `styleIndex` = " +
                "(SELECT COUNT(*) FROM `collections` AS c2 WHERE c2.rowid < `collections`.rowid)"
        )
        db.execSQL("ALTER TABLE `waypoints` ADD COLUMN `number` INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "UPDATE `waypoints` SET `number` = (SELECT COUNT(*) FROM `waypoints` AS w2 " +
                "WHERE w2.`collectionId` = `waypoints`.`collectionId` AND w2.rowid <= `waypoints`.rowid)"
        )
    }
}

@Database(
    entities = [WaypointCollection::class, Waypoint::class],
    version = 2,
    exportSchema = true
)
abstract class NavigationDatabase : RoomDatabase() {
    abstract fun navigationDao(): NavigationDao

    companion object {
        @Volatile
        private var instance: NavigationDatabase? = null

        fun get(context: Context): NavigationDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NavigationDatabase::class.java,
                    "dagr.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}

package kz.team.gymplanner.profile

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM measurements ORDER BY date DESC") fun all(): Flow<List<BodyMeasurement>>

    @Insert suspend fun add(item: BodyMeasurement): Long

    @Delete suspend fun delete(item: BodyMeasurement)
}

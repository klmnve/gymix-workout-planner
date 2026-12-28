package kz.team.gymplanner.profile

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

/** Әзірге оқу ғана. Қосу мен өшіруді 4-адам қосады. */
@Dao
interface MeasurementDao {
    @Query("SELECT * FROM measurements ORDER BY date DESC") fun all(): Flow<List<BodyMeasurement>>
}

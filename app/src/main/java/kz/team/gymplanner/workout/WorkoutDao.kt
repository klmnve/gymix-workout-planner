package kz.team.gymplanner.workout

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

/** Әзірге аяқталған жаттығуларды оқу ғана. Қалған сұрауларды 3-адам қосады. */
@Dao
interface WorkoutDao {
    @Query("SELECT * FROM sessions WHERE finishedAt IS NOT NULL ORDER BY startedAt DESC")
    fun history(): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM sets WHERE isDone = 1") fun doneSets(): Flow<List<WorkoutSet>>
}

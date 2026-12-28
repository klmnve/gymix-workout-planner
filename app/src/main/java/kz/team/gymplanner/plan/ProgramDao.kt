package kz.team.gymplanner.plan

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

/** Әзірге тек оқу сұраулары. Қосу, өзгерту және өшіру сұрауларын 1-адам қосады. */
@Dao
interface ProgramDao {
    @Query("SELECT * FROM programs ORDER BY id DESC") fun programs(): Flow<List<WorkoutProgram>>

    @Query("SELECT * FROM program_exercises ORDER BY position")
    fun exercises(): Flow<List<ProgramExercise>>

    @Query("SELECT * FROM plan_days ORDER BY day") fun plan(): Flow<List<PlanDay>>

    @Query("SELECT * FROM plan_dates ORDER BY date") fun dates(): Flow<List<PlanDate>>
}

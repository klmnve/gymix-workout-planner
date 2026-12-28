package kz.team.gymplanner.plan

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

@Dao
interface ProgramDao {
    @Query("SELECT * FROM programs ORDER BY id DESC") // жаңасы жоғарыда тұрады
    fun programs(): Flow<List<WorkoutProgram>>

    @Query("SELECT * FROM program_exercises ORDER BY position")
    fun exercises(): Flow<List<ProgramExercise>>

    @Query("SELECT * FROM plan_days ORDER BY day") fun plan(): Flow<List<PlanDay>>

    @Query("SELECT * FROM plan_dates ORDER BY date") fun dates(): Flow<List<PlanDate>>

    @Insert suspend fun addProgram(program: WorkoutProgram): Long

    @Update suspend fun updateProgram(program: WorkoutProgram)

    @Delete suspend fun deleteProgram(program: WorkoutProgram)

    @Query("DELETE FROM programs")
    suspend fun clearPrograms() // жаттығулары мен жоспары да бірге өшеді

    @Upsert suspend fun saveExercise(item: ProgramExercise)

    @Query("DELETE FROM program_exercises WHERE programId = :programId")
    suspend fun clearExercises(programId: Long)

    @Upsert suspend fun setPlanDay(item: PlanDay)

    @Query("DELETE FROM plan_days WHERE day = :day") suspend fun clearPlanDay(day: Int)

    @Upsert suspend fun setPlanDate(item: PlanDate)

    @Query("DELETE FROM plan_dates WHERE date = :date") suspend fun clearPlanDate(date: Long)
}

package kz.team.gymplanner.exercises

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

/** Әзірге тізімді сақтау мен оқу ғана. Іздеу, сүзгі және басқа сұрауларды 2-адам қосады. */
@Dao
interface ExerciseDao : ExerciseStore {
    @Query("SELECT * FROM exercises ORDER BY name") fun all(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercise_muscles") fun muscleLinks(): Flow<List<ExerciseMuscle>>

    @Query("SELECT * FROM exercises") suspend fun allExercises(): List<Exercise>

    @Upsert suspend fun saveExercises(items: List<Exercise>)

    @Upsert suspend fun saveMuscles(items: List<Muscle>)

    @Upsert suspend fun saveEquipment(items: List<Equipment>)

    @Upsert suspend fun saveMuscleLinks(items: List<ExerciseMuscle>)

    @Upsert suspend fun saveEquipmentLinks(items: List<ExerciseEquipment>)

    @Transaction
    override suspend fun saveChanged(
        exercises: List<Exercise>,
        muscles: List<Muscle>,
        tools: List<Equipment>,
        muscleLinks: List<ExerciseMuscle>,
        toolLinks: List<ExerciseEquipment>,
    ) {
        saveExercises(exercises)
        saveMuscles(muscles)
        saveEquipment(tools)
        saveMuscleLinks(muscleLinks)
        saveEquipmentLinks(toolLinks)
    }
}

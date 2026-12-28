package kz.team.gymplanner.exercises

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

data class ExerciseMuscleName(val id: Int, val name: String)

@Dao
interface ExerciseDao : ExerciseStore {
    @Query("SELECT * FROM exercises ORDER BY name") fun all(): Flow<List<Exercise>>

    /** Бұлшықет пен құрал бойынша сүзгі. null берілгені ескерілмейді. */
    @Query(
        """
        SELECT * FROM exercises
        WHERE (:muscleId IS NULL OR id IN
            (SELECT exerciseId FROM exercise_muscles WHERE muscleId = :muscleId))
        AND (:equipmentId IS NULL OR id IN
            (SELECT exerciseId FROM exercise_equipment WHERE equipmentId = :equipmentId))
        ORDER BY name
    """
    )
    fun filtered(muscleId: Int?, equipmentId: Int?): Flow<List<Exercise>>

    @Query(
        """
        SELECT e.exerciseId AS id, m.name AS name
        FROM exercise_muscles e JOIN muscles m ON m.id = e.muscleId
        ORDER BY m.id DESC
    """
    )
    fun muscleOf(): Flow<List<ExerciseMuscleName>>

    /** Ең жиі жасалған бес жаттығу */
    @Query(
        """
        SELECT e.* FROM exercises e JOIN sets s ON s.exerciseId = e.id
        WHERE s.isDone = 1 GROUP BY e.id
        ORDER BY COUNT(*) DESC LIMIT 5
    """
    )
    fun frequent(): Flow<List<Exercise>>

    @Query("SELECT * FROM muscles ORDER BY name") fun muscles(): Flow<List<Muscle>>

    @Query("SELECT * FROM equipment ORDER BY name") fun equipment(): Flow<List<Equipment>>

    @Upsert suspend fun saveExercises(items: List<Exercise>)

    @Upsert suspend fun saveMuscles(items: List<Muscle>)

    @Upsert suspend fun saveEquipment(items: List<Equipment>)

    @Upsert suspend fun saveMuscleLinks(items: List<ExerciseMuscle>)

    @Upsert suspend fun saveEquipmentLinks(items: List<ExerciseEquipment>)

    @Query("SELECT * FROM exercise_muscles") fun muscleLinks(): Flow<List<ExerciseMuscle>>

    @Query("SELECT * FROM exercises") suspend fun allExercises(): List<Exercise>

    @Query("SELECT * FROM muscles") suspend fun allMuscles(): List<Muscle>

    @Query("SELECT * FROM equipment") suspend fun allEquipment(): List<Equipment>

    @Query("SELECT * FROM exercise_muscles") suspend fun allMuscleLinks(): List<ExerciseMuscle>

    @Query("SELECT * FROM exercise_equipment")
    suspend fun allEquipmentLinks(): List<ExerciseEquipment>

    /**
     * Тек жаңа немесе өзгерген жолдарды жазады, сонда қосымша әр ашылғанда база бос жұмыс істемейді
     */
    @Transaction
    override suspend fun saveChanged(
        exercises: List<Exercise>,
        muscles: List<Muscle>,
        tools: List<Equipment>,
        muscleLinks: List<ExerciseMuscle>,
        toolLinks: List<ExerciseEquipment>,
    ) {
        (exercises - allExercises().toSet()).let { if (it.isNotEmpty()) saveExercises(it) }
        (muscles - allMuscles().toSet()).let { if (it.isNotEmpty()) saveMuscles(it) }
        (tools - allEquipment().toSet()).let { if (it.isNotEmpty()) saveEquipment(it) }
        (muscleLinks - allMuscleLinks().toSet()).let { if (it.isNotEmpty()) saveMuscleLinks(it) }
        (toolLinks - allEquipmentLinks().toSet()).let {
            if (it.isNotEmpty()) saveEquipmentLinks(it)
        }
    }
}

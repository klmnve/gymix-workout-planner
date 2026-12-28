package kz.team.gymplanner.workout

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kz.team.gymplanner.core.*

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM sessions WHERE finishedAt IS NULL LIMIT 1")
    suspend fun activeSession(): WorkoutSession?

    @Query("SELECT * FROM sessions WHERE id = :id") suspend fun session(id: Long): WorkoutSession?

    @Query("SELECT * FROM sessions WHERE finishedAt IS NOT NULL ORDER BY startedAt DESC")
    fun history(): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM sets WHERE sessionId = :sessionId ORDER BY id")
    fun setsOf(sessionId: Long): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY position")
    fun exercisesOf(sessionId: Long): Flow<List<SessionExercise>>

    @Upsert suspend fun saveExercise(item: SessionExercise)

    @Delete suspend fun deleteExercise(item: SessionExercise)

    @Query("DELETE FROM sets WHERE sessionId = :sessionId AND exerciseId = :exerciseId")
    suspend fun deleteSets(sessionId: Long, exerciseId: Int)

    /** Осы жаттығуға соңғы рет қойылған демалыс */
    @Query(
        """
        SELECT e.restSeconds FROM session_exercises e JOIN sessions s ON s.id = e.sessionId
        WHERE e.exerciseId = :exerciseId AND s.finishedAt IS NOT NULL
        ORDER BY s.startedAt DESC LIMIT 1
    """
    )
    suspend fun lastRest(exerciseId: Int): Int?

    /** Осы жаттығудың алдыңғы тренировкадағы орындалған сеттері */
    @Query(
        """
        SELECT * FROM sets WHERE isDone = 1 AND exerciseId = :exerciseId AND sessionId =
            (SELECT s.id FROM sessions s JOIN sets x ON x.sessionId = s.id
             WHERE s.finishedAt IS NOT NULL AND x.exerciseId = :exerciseId AND x.isDone = 1
             ORDER BY s.startedAt DESC LIMIT 1)
        ORDER BY id
    """
    )
    suspend fun previousSets(exerciseId: Int): List<WorkoutSet>

    @Query(
        """
        SELECT DISTINCT e.muscleId
        FROM sets s JOIN exercise_muscles e ON e.exerciseId = s.exerciseId
        WHERE s.sessionId = :sessionId AND s.isDone = 1
    """
    )
    fun musclesOf(sessionId: Long): Flow<List<Int>>

    @Query("SELECT * FROM sets WHERE isDone = 1") fun doneSets(): Flow<List<WorkoutSet>>

    @Delete suspend fun discard(session: WorkoutSession)

    @Insert suspend fun start(session: WorkoutSession): Long

    @Update suspend fun update(session: WorkoutSession)

    @Upsert suspend fun saveSet(set: WorkoutSet)

    @Delete suspend fun deleteSet(set: WorkoutSet)
}

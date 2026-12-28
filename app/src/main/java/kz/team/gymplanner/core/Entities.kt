package kz.team.gymplanner.core

import androidx.room.*

// ---------- Анықтамалық (2-адам) ----------
@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey val id: Int, // Wger id; өз жаттығуы үшін теріс сан
    val name: String,
    val description: String,
    val imageUrl: String?,
    val isCustom: Boolean = false,
    @ColumnInfo(defaultValue = "") val nameRu: String = "", // бос болса, name көрсетіледі
    @ColumnInfo(defaultValue = "") val nameKk: String = "",
)

@Entity(tableName = "muscles") data class Muscle(@PrimaryKey val id: Int, val name: String)

@Entity(tableName = "equipment") data class Equipment(@PrimaryKey val id: Int, val name: String)

@Entity(tableName = "exercise_muscles", primaryKeys = ["exerciseId", "muscleId"])
data class ExerciseMuscle(val exerciseId: Int, val muscleId: Int)

@Entity(tableName = "exercise_equipment", primaryKeys = ["exerciseId", "equipmentId"])
data class ExerciseEquipment(val exerciseId: Int, val equipmentId: Int)

// ---------- Бағдарлама (1-адам) ----------
@Entity(tableName = "programs")
data class WorkoutProgram(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /**
     * Қайдан шықты: OWN - өзі құрған, әйтпесе дайын үлгінің id-і (Templates.kt). Бос болса, бұрынғы
     * нұсқада қосылған.
     */
    @ColumnInfo(defaultValue = "") val source: String = OWN,
)

const val OWN = "own"

@Entity(
    tableName = "program_exercises",
    foreignKeys =
        [
            ForeignKey(
                entity = WorkoutProgram::class,
                parentColumns = ["id"],
                childColumns = ["programId"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
    indices = [Index("programId")],
)
data class ProgramExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val exerciseId: Int,
    val position: Int,
)

/** Апталық жоспар: 1 - дүйсенбі ... 7 - жексенбі. Жол жоқ болса, күнге бағдарлама таңдалмаған. */
@Entity(
    tableName = "plan_days",
    foreignKeys =
        [
            ForeignKey(
                entity = WorkoutProgram::class,
                parentColumns = ["id"],
                childColumns = ["programId"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
    indices = [Index("programId")],
)
data class PlanDay(
    @PrimaryKey val day: Int,
    val programId: Long,
    @ColumnInfo(defaultValue = "")
    val parts: String =
        "", // таңдалған дене бөліктері: "chest,triceps"; бос болса, жаттығуларынан анықталады
)

/**
 * Тек бір күнге қойылған жаттығу, апталық жоспардан жоғары тұрады. date - LocalDate.toEpochDay()
 */
@Entity(
    tableName = "plan_dates",
    foreignKeys =
        [
            ForeignKey(
                entity = WorkoutProgram::class,
                parentColumns = ["id"],
                childColumns = ["programId"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
    indices = [Index("programId")],
)
data class PlanDate(@PrimaryKey val date: Long, val programId: Long)

// ---------- Белсенді жаттығу (3-адам) ----------
@Entity(tableName = "sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long, // миллисекунд
    val finishedAt: Long? = null, // null болса, жаттығу жүріп жатыр
    @ColumnInfo(defaultValue = "") val title: String = "",
    @ColumnInfo(defaultValue = "") val note: String = "", // жаттығу қалай өтті
    val photo: String? = null, // қосымша ішіндегі файл жолы
)

/** Жаттығу ішіндегі бір жаттығудың реті, демалысы (0 - өшірулі) және ескертпесі */
@Entity(
    tableName = "session_exercises",
    primaryKeys = ["sessionId", "exerciseId"],
    foreignKeys =
        [
            ForeignKey(
                entity = WorkoutSession::class,
                parentColumns = ["id"],
                childColumns = ["sessionId"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
)
data class SessionExercise(
    val sessionId: Long,
    val exerciseId: Int,
    val position: Int,
    val restSeconds: Int,
    val note: String = "",
)

@Entity(
    tableName = "sets",
    foreignKeys =
        [
            ForeignKey(
                entity = WorkoutSession::class,
                parentColumns = ["id"],
                childColumns = ["sessionId"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
    indices = [Index("sessionId")],
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Int,
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val isDone: Boolean = false,
    val note: String = "",
    val supersetGroup: Int? = null,
)

// ---------- Профиль (4-адам) ----------
@Entity(tableName = "measurements")
data class BodyMeasurement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val weightKg: Double?,
    val waistCm: Double?,
    val photoUri: String? = null,
    val chestCm: Double? = null,
    val hipsCm: Double? = null,
    val armCm: Double? = null,
)

const val CATALOG_START = 1_000_000 // Wger нөмірлерімен қиылыспауы үшін

/** Қосымшаның өз тізімінен: суреті мен нұсқауы бар */
fun Exercise.inCatalog() = id > CATALOG_START

/** Wger API-ден келген */
fun Exercise.fromWger() = id in 1..CATALOG_START

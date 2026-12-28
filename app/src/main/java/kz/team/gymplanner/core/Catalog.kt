package kz.team.gymplanner.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kz.team.gymplanner.exercises.ExerciseDao

/**
 * Қосымшаның өз жаттығулар тізімі: assets/exercises.tsv. Бір жол - бір жаттығу: нөмірі, ағылшынша,
 * орысша, қазақша атауы, негізгі бұлшықет, құрал, көмекші бұлшықеттер. Суреттері assets/ex ішінде:
 * m - еркек, f - әйел, "022a.webp" - 22-жаттығудың басы, "022b.webp" - соңы. Жаңа жаттығуды
 * тізімнің соңына жаңа нөмірмен қосыңыз: нөмір өзгерсе, ескі тарих басқа жаттығуды көрсетеді.
 */
class CatalogRow(
    val exercise: Exercise,
    val muscleId: Int,
    val equipmentId: Int,
    val helpers: List<Int>,
)

/** 1-15 - Wger нөмірлері, 101-ден бастап өзіміз қосқан топтар */
val catalogMuscles =
    listOf(
        Muscle(1, "Biceps"),
        Muscle(2, "Shoulders"),
        Muscle(4, "Chest"),
        Muscle(5, "Triceps"),
        Muscle(6, "Abs"),
        Muscle(7, "Calves"),
        Muscle(8, "Glutes"),
        Muscle(9, "Trapezius"),
        Muscle(10, "Quads"),
        Muscle(11, "Hamstrings"),
        Muscle(12, "Lats"),
        Muscle(101, "Upper back"),
        Muscle(102, "Lower back"),
        Muscle(103, "Forearms"),
        Muscle(104, "Neck"),
        Muscle(105, "Abductors"),
        Muscle(106, "Adductors"),
        Muscle(107, "Cardio"),
        Muscle(108, "Full body"),
        Muscle(109, "Other"),
    )

val catalogEquipment =
    listOf(
        Equipment(1, "Barbell"),
        Equipment(2, "SZ-Bar"),
        Equipment(3, "Dumbbell"),
        Equipment(6, "Pull-up bar"),
        Equipment(7, "none (bodyweight exercise)"),
        Equipment(10, "Kettlebell"),
        Equipment(11, "Resistance band"),
        Equipment(12, "Cable machine"),
        Equipment(101, "Machine"),
        Equipment(102, "Smith machine"),
        Equipment(103, "Suspension"),
        Equipment(104, "Plate"),
        Equipment(105, "Other"),
    )

fun parseCatalog(lines: Sequence<String>): List<CatalogRow> =
    lines
        .filter { it.isNotBlank() }
        .map { line ->
            val p = line.split('\t')
            CatalogRow(
                Exercise(
                    CATALOG_START + p[0].toInt(),
                    p[1],
                    "",
                    null,
                    nameRu = p[2],
                    nameKk = p[3],
                ),
                p[4].toInt(),
                p[5].toInt(),
                p[6].split(',').mapNotNull { it.toIntOrNull() },
            )
        }
        .toList()

/** Тізімді базаға жазады. Файл өзгерсе, келесі ашылғанда өзі жаңарады. */
suspend fun loadCatalog(context: Context, dao: ExerciseDao) =
    withContext(Dispatchers.IO) {
        val rows =
            context.assets.open("exercises.tsv").bufferedReader().useLines { parseCatalog(it) }
        dao.saveChanged(
            rows.map { it.exercise },
            catalogMuscles,
            catalogEquipment,
            rows.map { ExerciseMuscle(it.exercise.id, it.muscleId) },
            rows.map { ExerciseEquipment(it.exercise.id, it.equipmentId) },
        )
    }

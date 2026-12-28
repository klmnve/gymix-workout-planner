package kz.team.gymplanner.core

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kz.team.gymplanner.exercises.*
import kz.team.gymplanner.plan.*
import kz.team.gymplanner.profile.*
import kz.team.gymplanner.workout.*

@Database(
    entities =
        [
            Exercise::class,
            Muscle::class,
            Equipment::class,
            ExerciseMuscle::class,
            ExerciseEquipment::class,
            WorkoutProgram::class,
            ProgramExercise::class,
            PlanDay::class,
            PlanDate::class,
            WorkoutSession::class,
            WorkoutSet::class,
            SessionExercise::class,
            BodyMeasurement::class,
        ],
    version = 6,
    exportSchema = false,
)
abstract class WorkoutDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao

    abstract fun programDao(): ProgramDao

    abstract fun workoutDao(): WorkoutDao

    abstract fun measurementDao(): MeasurementDao

    companion object {
        private const val TO_PROGRAM =
            "FOREIGN KEY(`programId`) REFERENCES `programs`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE "

        /** 1 -> 2: апталық жоспар кестесі. Бұрынғы жаттығулар сақталады. */
        val ADD_PLAN =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `plan_days` (" +
                            "`day` INTEGER NOT NULL, `programId` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`day`), $TO_PROGRAM)"
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_plan_days_programId` " +
                            "ON `plan_days` (`programId`)"
                    )
                }
            }

        /** 2 -> 3: жаттығудың атауы, сипаттамасы, суреті және әр жаттығудың баптауы */
        val ADD_HISTORY =
            object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE `sessions` ADD COLUMN `title` TEXT NOT NULL DEFAULT ''")
                    db.execSQL("ALTER TABLE `sessions` ADD COLUMN `note` TEXT NOT NULL DEFAULT ''")
                    db.execSQL("ALTER TABLE `sessions` ADD COLUMN `photo` TEXT")
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `session_exercises` (" +
                            "`sessionId` INTEGER NOT NULL, `exerciseId` INTEGER NOT NULL, " +
                            "`position` INTEGER NOT NULL, `restSeconds` INTEGER NOT NULL, " +
                            "`note` TEXT NOT NULL, PRIMARY KEY(`sessionId`, `exerciseId`), " +
                            "FOREIGN KEY(`sessionId`) REFERENCES `sessions`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE )"
                    )
                }
            }

        /** 3 -> 4: жаттығудың орысша және қазақша атауы */
        val ADD_NAMES =
            object : Migration(3, 4) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "ALTER TABLE `exercises` ADD COLUMN `nameRu` TEXT NOT NULL DEFAULT ''"
                    )
                    db.execSQL(
                        "ALTER TABLE `exercises` ADD COLUMN `nameKk` TEXT NOT NULL DEFAULT ''"
                    )
                }
            }

        /** 4 -> 5: күнге таңдалған дене бөліктері */
        val ADD_PARTS =
            object : Migration(4, 5) {
                override fun migrate(db: SupportSQLiteDatabase) =
                    db.execSQL(
                        "ALTER TABLE `plan_days` ADD COLUMN `parts` TEXT NOT NULL DEFAULT ''"
                    )
            }

        /** 5 -> 6: бағдарлама қайдан алынғаны, белгілі бір күнге жоспар, жаңа өлшемдер */
        val ADD_DATES =
            object : Migration(5, 6) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "ALTER TABLE `programs` ADD COLUMN `source` TEXT NOT NULL DEFAULT ''"
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `plan_dates` (" +
                            "`date` INTEGER NOT NULL, `programId` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`date`), $TO_PROGRAM)"
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_plan_dates_programId` " +
                            "ON `plan_dates` (`programId`)"
                    )
                    listOf("chestCm", "hipsCm", "armCm").forEach {
                        db.execSQL("ALTER TABLE `measurements` ADD COLUMN `$it` REAL")
                    }
                }
            }

        private val opened = mutableMapOf<String, WorkoutDatabase>()

        /** Қазір кіріп тұрған аккаунттың базасы */
        fun get(context: Context): WorkoutDatabase =
            synchronized(opened) {
                val name = Accounts.databaseName(context)
                opened.getOrPut(name) {
                    Room.databaseBuilder(
                            context.applicationContext,
                            WorkoutDatabase::class.java,
                            name,
                        )
                        .addMigrations(ADD_PLAN, ADD_HISTORY, ADD_NAMES, ADD_PARTS, ADD_DATES)
                        .build()
                }
            }
    }
}

package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.InitialData
import com.example.data.exercises.ExerciseCatalog
import com.example.data.local.GymDatabase
import com.example.data.local.UserProfileManager
import com.example.data.local.WeightUnit
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.repository.GymRepository
import com.example.ui.screens.home.computeWeeklyCompletedSessionsMonToSun
import com.example.ui.screens.home.computeWeeklyCompletedWeekdayIndices
import com.example.ui.screens.workouts.ActiveSetItem
import com.example.ui.screens.workouts.nextSetNumberFor
import com.example.ui.theme.GymThemeState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReleaseAuditVerificationTest {

    private lateinit var context: Context
    private val tempFiles = mutableListOf<File>()
    private val openDbs = mutableListOf<GymDatabase>()

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    @After
    fun tearDown() {
        openDbs.forEach { runCatching { it.close() } }
        openDbs.clear()
        tempFiles.forEach { file ->
            runCatching { file.delete() }
            runCatching { File("${file.absolutePath}-wal").delete() }
            runCatching { File("${file.absolutePath}-shm").delete() }
            runCatching { File("${file.absolutePath}-journal").delete() }
        }
        tempFiles.clear()
    }

    private fun newTempDbFile(prefix: String): File {
        return File(context.cacheDir, "${prefix}_${UUID.randomUUID()}.db").also {
            tempFiles.add(it)
        }
    }

    @Test
    fun `room migration 1 to 4 preserves exercises routines sessions sets and notes`() = runBlocking {
        val dbFile = newTempDbFile("mig_1_4")
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlDb ->
            sqlDb.execSQL(
                "CREATE TABLE exercises (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, muscleGroup TEXT NOT NULL, equipment TEXT NOT NULL, secondaryMuscles TEXT NOT NULL DEFAULT '', instructions TEXT NOT NULL DEFAULT '', isCustom INTEGER NOT NULL DEFAULT 0, visualAssetId TEXT NOT NULL DEFAULT '')"
            )
            sqlDb.execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, secondaryMuscles, instructions, isCustom, visualAssetId) VALUES ('custom_mig_1', 'Legacy Press', 'Chest', 'Barbell', 'Triceps', 'Press clean', 1, '')"
            )
            sqlDb.execSQL(
                "CREATE TABLE workout_routines (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, description TEXT NOT NULL, targetMuscles TEXT NOT NULL, exerciseIdsJson TEXT NOT NULL, estimatedMinutes INTEGER NOT NULL, isFavorite INTEGER NOT NULL DEFAULT 0, isCustom INTEGER NOT NULL DEFAULT 0)"
            )
            sqlDb.execSQL(
                "INSERT INTO workout_routines (id, name, description, targetMuscles, exerciseIdsJson, estimatedMinutes, isFavorite, isCustom) VALUES ('r_mig_1', 'Legacy Split', 'Desc', 'Chest', '[\"custom_mig_1\"]', 40, 1, 1)"
            )
            sqlDb.execSQL(
                "CREATE TABLE workout_sessions (id TEXT NOT NULL PRIMARY KEY, routineId TEXT, routineName TEXT NOT NULL, startTimeMillis INTEGER NOT NULL, endTimeMillis INTEGER NOT NULL, durationSeconds INTEGER NOT NULL, totalVolumeKg REAL NOT NULL, totalSetsCompleted INTEGER NOT NULL, notes TEXT NOT NULL)"
            )
            sqlDb.execSQL(
                "INSERT INTO workout_sessions (id, routineId, routineName, startTimeMillis, endTimeMillis, durationSeconds, totalVolumeKg, totalSetsCompleted, notes) VALUES ('s_mig_1', 'r_mig_1', 'Legacy Split', 1700000000000, 1700003600000, 3600, 5000.0, 12, 'Solid session')"
            )
            sqlDb.execSQL(
                "CREATE TABLE workout_sets (id TEXT NOT NULL PRIMARY KEY, sessionId TEXT NOT NULL, exerciseId TEXT NOT NULL, exerciseName TEXT NOT NULL, setOrder INTEGER NOT NULL, weightKg REAL NOT NULL, reps INTEGER NOT NULL, rpe REAL, isCompleted INTEGER NOT NULL, isPr INTEGER NOT NULL, timestamp INTEGER NOT NULL)"
            )
            sqlDb.execSQL(
                "INSERT INTO workout_sets (id, sessionId, exerciseId, exerciseName, setOrder, weightKg, reps, rpe, isCompleted, isPr, timestamp) VALUES ('set_mig_1', 's_mig_1', 'custom_mig_1', 'Legacy Press', 1, 100.0, 5, 8.5, 1, 1, 1700000100000)"
            )
            sqlDb.execSQL(
                "CREATE TABLE gym_notes (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, content TEXT NOT NULL, isPinned INTEGER NOT NULL DEFAULT 0, checklistItemsJson TEXT NOT NULL DEFAULT '[]', updatedAt INTEGER NOT NULL DEFAULT 0)"
            )
            sqlDb.execSQL(
                "INSERT INTO gym_notes (id, title, content, isPinned, checklistItemsJson, updatedAt) VALUES ('note_mig_1', 'Bench Cues', 'Keep arch', 1, '[]', 1700000000000)"
            )
            sqlDb.version = 1
        }

        val migratedDb = Room.databaseBuilder(context, GymDatabase::class.java, dbFile.absolutePath)
            .addMigrations(GymDatabase.MIGRATION_1_2, GymDatabase.MIGRATION_2_3, GymDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()
            .also { openDbs.add(it) }

        val customEx = migratedDb.exerciseDao().getExerciseById("custom_mig_1")
        assertNotNull(customEx)
        assertEquals("Legacy Press", customEx?.name)
        assertEquals(true, customEx?.isCustom)

        val routine = migratedDb.workoutDao().getRoutineById("r_mig_1")
        assertNotNull(routine)
        assertEquals("Legacy Split", routine?.name)

        val sessions = migratedDb.workoutDao().getCompletedSessions().first()
        assertEquals(1, sessions.size)
        assertEquals(1700000000000L, sessions[0].dateEpochMillis)
        assertEquals(5000.0, sessions[0].totalVolumeKg, 0.01)

        val sets = migratedDb.workoutDao().getSetsForSession("s_mig_1").first()
        assertEquals(1, sets.size)
        assertEquals(100.0, sets[0].weightKg, 0.01)

        val note = migratedDb.notesDao().getNoteById("note_mig_1")
        assertNotNull(note)
        assertEquals("Bench Cues", note?.title)
    }

    @Test
    fun `room migration 2 to 4 preserves records without destructive fallback`() = runBlocking {
        val dbFile = newTempDbFile("mig_2_4")
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlDb ->
            sqlDb.execSQL(
                "CREATE TABLE exercises (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, muscleGroup TEXT NOT NULL, equipment TEXT NOT NULL, secondaryMuscles TEXT NOT NULL DEFAULT '', instructions TEXT NOT NULL DEFAULT '', isCustom INTEGER NOT NULL DEFAULT 0, visualAssetId TEXT NOT NULL DEFAULT '', aliases TEXT NOT NULL DEFAULT '')"
            )
            sqlDb.execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, aliases) VALUES ('custom_v2', 'V2 Curl', 'Biceps', 'Dumbbell', 'V2 Alias')"
            )
            sqlDb.execSQL(
                "CREATE TABLE workout_routines (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, description TEXT NOT NULL, targetMuscles TEXT NOT NULL, exerciseIdsJson TEXT NOT NULL, estimatedMinutes INTEGER NOT NULL, isFavorite INTEGER NOT NULL DEFAULT 0, isCustom INTEGER NOT NULL DEFAULT 0)"
            )
            sqlDb.execSQL(
                "CREATE TABLE workout_sessions (id TEXT NOT NULL PRIMARY KEY, routineId TEXT, routineName TEXT NOT NULL, startTimeMillis INTEGER NOT NULL, endTimeMillis INTEGER NOT NULL, dateEpochMillis INTEGER NOT NULL DEFAULT 0, durationSeconds INTEGER NOT NULL, totalVolumeKg REAL NOT NULL, totalVolumeLbs REAL NOT NULL DEFAULT 0.0, totalSetsCompleted INTEGER NOT NULL, completedSetsCount INTEGER NOT NULL DEFAULT 0, totalPrCount INTEGER NOT NULL DEFAULT 0, notes TEXT NOT NULL, isCompleted INTEGER NOT NULL DEFAULT 1)"
            )
            sqlDb.execSQL(
                "INSERT INTO workout_sessions (id, routineId, routineName, startTimeMillis, endTimeMillis, dateEpochMillis, durationSeconds, totalVolumeKg, totalVolumeLbs, totalSetsCompleted, completedSetsCount, notes, isCompleted) VALUES ('s_v2', NULL, 'V2 Upper', 1710000000000, 1710002400000, 1710000000000, 2400, 3200.0, 7054.8, 10, 10, 'Good', 1)"
            )
            sqlDb.execSQL(
                "CREATE TABLE workout_sets (id TEXT NOT NULL PRIMARY KEY, sessionId TEXT NOT NULL, exerciseId TEXT NOT NULL, exerciseName TEXT NOT NULL, setNumber INTEGER NOT NULL DEFAULT 1, setOrder INTEGER NOT NULL, weightKg REAL NOT NULL, weightLbs REAL NOT NULL DEFAULT 0.0, reps INTEGER NOT NULL, rpe REAL, isCompleted INTEGER NOT NULL, isPr INTEGER NOT NULL, isPersonalRecord INTEGER NOT NULL DEFAULT 0, timestamp INTEGER NOT NULL)"
            )
            sqlDb.execSQL(
                "CREATE TABLE gym_notes (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, content TEXT NOT NULL, isPinned INTEGER NOT NULL DEFAULT 0, checklistItemsJson TEXT NOT NULL DEFAULT '[]', updatedAt INTEGER NOT NULL DEFAULT 0)"
            )
            sqlDb.version = 2
        }

        val migratedDb = Room.databaseBuilder(context, GymDatabase::class.java, dbFile.absolutePath)
            .addMigrations(GymDatabase.MIGRATION_1_2, GymDatabase.MIGRATION_2_3, GymDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()
            .also { openDbs.add(it) }

        val ex = migratedDb.exerciseDao().getExerciseById("custom_v2")
        assertNotNull(ex)
        assertEquals("V2 Alias", ex?.aliases)

        val sessions = migratedDb.workoutDao().getCompletedSessions().first()
        assertEquals(1, sessions.size)
        assertEquals("V2 Upper", sessions[0].routineName)
    }

    @Test
    fun `room migration 3 to 4 is idempotent even when some v4 columns already exist`() = runBlocking {
        val dbFile = newTempDbFile("mig_3_4")
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlDb ->
            sqlDb.execSQL(
                "CREATE TABLE exercises (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, muscleGroup TEXT NOT NULL, equipment TEXT NOT NULL, secondaryMuscles TEXT NOT NULL DEFAULT '', instructions TEXT NOT NULL DEFAULT '', isCustom INTEGER NOT NULL DEFAULT 0, visualAssetId TEXT NOT NULL DEFAULT '', aliases TEXT NOT NULL DEFAULT '', category TEXT NOT NULL DEFAULT 'Chest')"
            )
            sqlDb.execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, category) VALUES ('custom_v3', 'V3 Fly', 'Chest', 'Cable', 'Chest')"
            )
            sqlDb.version = 3
        }

        val migratedDb = Room.databaseBuilder(context, GymDatabase::class.java, dbFile.absolutePath)
            .addMigrations(GymDatabase.MIGRATION_1_2, GymDatabase.MIGRATION_2_3, GymDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()
            .also { openDbs.add(it) }

        val ex = migratedDb.exerciseDao().getExerciseById("custom_v3")
        assertNotNull(ex)
        assertEquals("V3 Fly", ex?.name)
        assertEquals("Chest", ex?.category)
    }

    @Test
    fun `exercise repository search handles all 10 required queries filters clearing and empty states`() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, GymDatabase::class.java)
            .allowMainThreadQueries()
            .build()
            .also { openDbs.add(it) }
        val repo = GymRepository(db)
        repo.ensureInitialDataLoaded()

        val requiredQueries = listOf(
            "Bayesian curl",
            "Barbell bench press",
            "Incline dumbbell press",
            "Lat pulldown",
            "Seated cable row",
            "Romanian deadlift",
            "Leg extension",
            "Pull-up",
            "Cable curl",
            "Goblet squat"
        )
        for (q in requiredQueries) {
            val results = repo.searchExercises(q).first()
            assertTrue("Expected non-empty search results for '$q'", results.isNotEmpty())
        }

        // Case-insensitivity & alias search
        val upperResults = repo.searchExercises("ROMANIAN DEADLIFT").first()
        assertTrue(upperResults.any { it.name.contains("Romanian Deadlift", ignoreCase = true) })

        val rdlAliasResults = repo.searchExercises("RDL").first()
        assertTrue(rdlAliasResults.isNotEmpty())

        // Combined muscle + equipment filter
        val cableBiceps = repo.searchExercises("", muscleFilter = "Biceps", equipmentFilter = "Cable").first()
        assertTrue(cableBiceps.isNotEmpty())
        assertTrue(cableBiceps.all {
            (it.muscleGroup.equals("Biceps", ignoreCase = true) || it.category.equals("Biceps", ignoreCase = true)) &&
                it.equipment.equals("Cable", ignoreCase = true)
        })

        // Clearing query restores full catalog (>= 638 exercises)
        val fullList = repo.searchExercises("   ").first()
        assertTrue("Catalog should have at least 638 exercises", fullList.size >= 638)

        // Non-matching query returns empty safely
        val noResults = repo.searchExercises("zzzz_nonexistent_movement_9999").first()
        assertTrue(noResults.isEmpty())

        // Every built-in default routine references existing exercises
        val catalogIds = ExerciseCatalog.allBuiltInExercises.map { it.id }.toSet()
        for (routine in InitialData.defaultRoutines) {
            val ids = routine.exerciseIdsJson
                .removePrefix("[").removeSuffix("]")
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
                .filter { it.isNotBlank() }
            assertTrue(ids.isNotEmpty())
            for (exId in ids) {
                assertTrue("Missing exercise id '$exId' in routine '${routine.name}'", catalogIds.contains(exId))
            }
        }
    }

    @Test
    fun `weight unit conversions are exact and persist cleanly`() {
        assertEquals(220.462262185, WeightUnit.kgToLbs(100.0), 1e-6)
        assertEquals(100.0, WeightUnit.lbsToKg(220.462262185), 1e-6)
        assertEquals(82.5, WeightUnit.convert(82.5, WeightUnit.KG, WeightUnit.KG), 1e-9)
        assertEquals(185.0, WeightUnit.convert(185.0, WeightUnit.LBS, WeightUnit.LBS), 1e-9)
        assertEquals("0", WeightUnit.formatWeight(0.0))
        assertEquals("100", WeightUnit.formatWeight(100.0))
        assertEquals("62.5", WeightUnit.formatWeight(62.5))

        val themeState1 = GymThemeState(context = context)
        themeState1.setWeightUnit(WeightUnit.KG)
        assertEquals(WeightUnit.KG, GymThemeState(context = context).weightUnit)

        themeState1.setWeightUnit(WeightUnit.LBS)
        assertEquals(WeightUnit.LBS, GymThemeState(context = context).weightUnit)
    }

    @Test
    fun `completed sessions dao excludes uncompleted drafts and handles leap year and midnight rollover`() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, GymDatabase::class.java)
            .allowMainThreadQueries()
            .build()
            .also { openDbs.add(it) }
        val repo = GymRepository(db)

        val leapCal = Calendar.getInstance().apply {
            set(2024, Calendar.FEBRUARY, 29, 23, 58, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val decRolloverCal = Calendar.getInstance().apply {
            set(2025, Calendar.DECEMBER, 31, 23, 59, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val janRolloverCal = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 1, 0, 2, 0)
            set(Calendar.MILLISECOND, 0)
        }

        repo.saveSession(
            WorkoutSessionEntity(
                id = "s_leap",
                routineName = "Leap Day Lift",
                startTimeMillis = leapCal.timeInMillis,
                endTimeMillis = leapCal.timeInMillis + 1200_000L,
                dateEpochMillis = leapCal.timeInMillis,
                isCompleted = true
            )
        )
        repo.saveSession(
            WorkoutSessionEntity(
                id = "s_nye",
                routineName = "NYE Lift",
                startTimeMillis = decRolloverCal.timeInMillis,
                endTimeMillis = decRolloverCal.timeInMillis + 600_000L,
                dateEpochMillis = decRolloverCal.timeInMillis,
                isCompleted = true
            )
        )
        repo.saveSession(
            WorkoutSessionEntity(
                id = "s_nyd",
                routineName = "NYD Lift",
                startTimeMillis = janRolloverCal.timeInMillis,
                endTimeMillis = janRolloverCal.timeInMillis + 600_000L,
                dateEpochMillis = janRolloverCal.timeInMillis,
                isCompleted = true
            )
        )
        repo.saveSession(
            WorkoutSessionEntity(
                id = "s_draft",
                routineName = "Unfinished Draft",
                startTimeMillis = janRolloverCal.timeInMillis,
                endTimeMillis = janRolloverCal.timeInMillis,
                dateEpochMillis = janRolloverCal.timeInMillis,
                isCompleted = false
            )
        )

        val completed = repo.completedSessions.first()
        assertEquals(3, completed.size)
        assertFalse(completed.any { it.id == "s_draft" })

        val cal = Calendar.getInstance(TimeZone.getDefault())
        val keys = completed.map { s ->
            cal.timeInMillis = s.dateEpochMillis
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
        }.toSet()
        assertTrue(keys.contains("2024-1-29"))
        assertTrue(keys.contains("2025-11-31"))
        assertTrue(keys.contains("2026-0-1"))
    }

    @Test
    fun `home weekly activity highlights exact active weekdays Monday through Sunday`() {
        val nowCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 25, 14, 0, 0) // Wednesday Nov 25, 2026
            set(Calendar.MILLISECOND, 0)
        }
        val monCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -2) } // Mon Nov 23
        val thuCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) } // Thu Nov 26
        val satCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 3) } // Sat Nov 28
        val prevSunCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -3) } // Sun Nov 22 (prev week)
        val curSunCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 4) } // Sun Nov 29 (this week)

        val sessions = listOf(
            WorkoutSessionEntity(id = "prev_sun", dateEpochMillis = prevSunCal.timeInMillis, isCompleted = true),
            WorkoutSessionEntity(id = "thu", dateEpochMillis = thuCal.timeInMillis, isCompleted = true),
            WorkoutSessionEntity(id = "sat", dateEpochMillis = satCal.timeInMillis, isCompleted = true),
            WorkoutSessionEntity(id = "sun", dateEpochMillis = curSunCal.timeInMillis, isCompleted = true),
            WorkoutSessionEntity(id = "incomplete_mon", dateEpochMillis = monCal.timeInMillis, isCompleted = false)
        )

        val weekly = computeWeeklyCompletedSessionsMonToSun(sessions, nowCal.timeInMillis)
        assertEquals(3, weekly.size)

        val indices = computeWeeklyCompletedWeekdayIndices(weekly)
        assertEquals(setOf(3, 5, 6), indices) // Thu=3, Sat=5, Sun=6; Mon(0) NOT falsely highlighted
    }

    @Test
    fun `active workout set numbering prevents duplicates after deleting earlier set`() {
        val sets = mutableListOf(
            ActiveSetItem(setNumber = 1),
            ActiveSetItem(setNumber = 2),
            ActiveSetItem(setNumber = 3)
        )
        sets.removeAt(1) // Delete set 2, leaving [1, 3]
        assertEquals(4, nextSetNumberFor(sets))
        assertEquals(1, nextSetNumberFor(emptyList()))
    }

    @Test
    fun `user profile avatar pipeline normalizes mirrored transposed EXIF orientation and handles bad uri`() {
        val jpegFile = File(context.cacheDir, "avatar_transpose_${UUID.randomUUID()}.jpg").also {
            tempFiles.add(it)
        }
        val srcBitmap = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888)
        Canvas(srcBitmap).drawColor(Color.CYAN)
        FileOutputStream(jpegFile).use { out ->
            srcBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        srcBitmap.recycle()

        val exif = ExifInterface(jpegFile.absolutePath)
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_TRANSPOSE.toString())
        exif.saveAttributes()

        val manager = UserProfileManager.getInstance(context)
        val savedPath = manager.saveAvatarFromUri(Uri.fromFile(jpegFile))
        assertNotNull(savedPath)
        val savedFile = File(savedPath!!)
        tempFiles.add(savedFile)
        assertTrue(savedFile.exists())

        val decoded = android.graphics.BitmapFactory.decodeFile(savedPath)
        assertNotNull(decoded)
        assertEquals(32, decoded.width)
        assertEquals(64, decoded.height)
        decoded.recycle()

        assertNull(manager.saveAvatarFromUri(Uri.parse("file:///nonexistent_avatar_${UUID.randomUUID()}.jpg")))
    }
}

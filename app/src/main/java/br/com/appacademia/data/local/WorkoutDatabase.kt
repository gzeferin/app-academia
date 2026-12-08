package br.com.appacademia.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import java.text.Normalizer
import java.util.Locale

@Entity(tableName = "exercises", indices = [Index(value = ["nameKey"], unique = true)])
internal data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameKey: String,
)

@Entity(
    tableName = "planned_exercises",
    indices = [Index(value = ["weekday", "exerciseId"], unique = true), Index("exerciseId")],
    foreignKeys = [ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exerciseId"])],
)
internal data class PlannedExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekday: Int,
    val exerciseId: Long,
)

@Dao
internal abstract class ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY nameKey, id")
    abstract fun observeCatalog(): Flow<List<Exercise>>

    @Query(
        """
        SELECT exercises.* FROM exercises
        INNER JOIN planned_exercises ON exercises.id = planned_exercises.exerciseId
        WHERE planned_exercises.weekday = :weekday
        ORDER BY planned_exercises.id
        """,
    )
    abstract fun observeDay(weekday: Int): Flow<List<Exercise>>

    @Query("SELECT id FROM exercises WHERE nameKey = :key")
    protected abstract suspend fun findExerciseId(key: String): Long?

    @Insert
    protected abstract suspend fun insertExercise(exercise: Exercise): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertPlannedExercise(exercise: PlannedExercise): Long

    @Transaction
    open suspend fun addToDay(weekday: Int, name: String): Boolean {
        val key = normalizedExerciseName(name)
        require(key.isNotEmpty())

        val exerciseId = findExerciseId(key) ?: insertExercise(Exercise(name = name.trim(), nameKey = key))
        return insertPlannedExercise(PlannedExercise(weekday = weekday, exerciseId = exerciseId)) != -1L
    }
}

internal fun normalizedExerciseName(name: String): String =
    Normalizer.normalize(name.trim().replace(Regex("[\\p{Z}\\s]+"), " "), Normalizer.Form.NFC)
        .lowercase(Locale.ROOT)

@Database(entities = [Exercise::class, PlannedExercise::class], version = 1)
internal abstract class WorkoutDatabase : RoomDatabase() {
    abstract fun exercises(): ExerciseDao
}

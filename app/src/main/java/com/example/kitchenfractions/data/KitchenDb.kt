package com.example.kitchenfractions.data

import androidx.room.*
import com.example.kitchenfractions.model.*
import kotlinx.coroutines.flow.Flow

@Entity
data class LessonRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val position: Int = 0, val completedAt: Long? = null
)

@Entity(primaryKeys = ["lessonId", "position"],
    foreignKeys = [ForeignKey(entity = LessonRow::class, parentColumns = ["id"],
        childColumns = ["lessonId"], onDelete = ForeignKey.CASCADE)])
data class QuestionRow(
    val lessonId: Long, val position: Int, val skill: String, val dish: String,
    val prompt: String, val first: String, val second: String, val third: String,
    val correct: Int, val why: String, val hint: String, val selected: Int? = null,
    val answerUnit: String? = null, val scoopSize: Int? = null
) {
    fun options() = listOf(first, second, third)
    fun answerLabel(value: Int): String = if (answerUnit != null) "$value $answerUnit" else options()[value]

    companion object {
        fun from(lessonId: Long, i: Int, q: Question) = QuestionRow(lessonId, i,
            q.skill.name, q.dish, q.prompt, q.options.getOrNull(0).orEmpty(), q.options.getOrNull(1).orEmpty(),
            q.options.getOrNull(2).orEmpty(), q.correct, q.why, q.hint, answerUnit = q.answerUnit, scoopSize = q.scoopSize)
    }
}

data class LessonWithQuestions(
    @Embedded val lesson: LessonRow,
    @Relation(parentColumn = "id", entityColumn = "lessonId") val questions: List<QuestionRow>
) {
    val current get() = questions.first { it.position == lesson.position }
    val score get() = questions.count { it.selected == it.correct }
}

@Entity
data class Preferences(@PrimaryKey val id: Int = 1, val hints: Boolean = true, val focus: String = "MIXED")
@Entity
data class RecipeCache(@PrimaryKey val id: Int = 1, val payload: String)
data class SkillTotal(val skill: String, val correct: Int, val attempts: Int)
data class PastLesson(val id: Long, val name: String, val completedAt: Long, val correct: Int, val total: Int)

@Dao
interface KitchenDao {
    @Transaction @Query("SELECT * FROM LessonRow ORDER BY id DESC LIMIT 1")
    fun latest(): Flow<LessonWithQuestions?>
    @Transaction @Query("SELECT * FROM LessonRow WHERE id = :id")
    fun lesson(id: Long): Flow<LessonWithQuestions?>
    @Query("SELECT id FROM LessonRow WHERE name = :name AND completedAt IS NULL ORDER BY id DESC LIMIT 1")
    suspend fun pending(name: String): Long?
    @Query("SELECT COUNT(*) FROM LessonRow WHERE completedAt IS NOT NULL")
    suspend fun finishedCount(): Int
    @Query("SELECT COUNT(*) FROM LessonRow WHERE name = :name AND completedAt IS NOT NULL")
    suspend fun completedFor(name: String): Int
    @Insert suspend fun addLesson(row: LessonRow): Long
    @Insert suspend fun addQuestions(rows: List<QuestionRow>)
    @Query("""UPDATE QuestionRow SET selected = :answer WHERE lessonId = :id AND position = :pos
        AND selected IS NULL AND EXISTS (SELECT 1 FROM LessonRow WHERE id = :id AND position = :pos AND completedAt IS NULL)""")
    suspend fun select(id: Long, pos: Int, answer: Int): Int
    @Query("SELECT * FROM QuestionRow WHERE lessonId = :id AND position = :pos")
    suspend fun question(id: Long, pos: Int): QuestionRow?
    @Query("SELECT COUNT(*) FROM QuestionRow WHERE lessonId = :id") suspend fun length(id: Long): Int
    @Query("UPDATE LessonRow SET position = :next, completedAt = :done WHERE id = :id AND position = :old AND completedAt IS NULL")
    suspend fun advance(id: Long, old: Int, next: Int, done: Long?): Int
    @Query("SELECT * FROM Preferences WHERE id = 1") fun preferences(): Flow<Preferences?>
    @Query("SELECT * FROM Preferences WHERE id = 1") suspend fun currentPreferences(): Preferences?
    @Upsert suspend fun save(prefs: Preferences)
    @Query("SELECT * FROM RecipeCache") fun recipes(): Flow<List<RecipeCache>>
    @Upsert suspend fun cache(recipe: RecipeCache)
    @Query("""SELECT skill, SUM(CASE WHEN selected = correct THEN 1 ELSE 0 END) AS correct, COUNT(*) AS attempts
        FROM QuestionRow JOIN LessonRow ON LessonRow.id = lessonId WHERE completedAt IS NOT NULL GROUP BY skill""")
    fun skillTotals(): Flow<List<SkillTotal>>
    @Query("""SELECT l.id, l.name, l.completedAt, SUM(CASE WHEN q.selected = q.correct THEN 1 ELSE 0 END) AS correct,
        COUNT(*) AS total FROM LessonRow l JOIN QuestionRow q ON l.id = q.lessonId
        WHERE l.completedAt IS NOT NULL GROUP BY l.id ORDER BY l.completedAt DESC, l.id DESC LIMIT 5""")
    fun recent(): Flow<List<PastLesson>>
    @Query("SELECT COUNT(*) FROM LessonRow WHERE completedAt IS NOT NULL") fun completed(): Flow<Int>
}

@Database(entities = [LessonRow::class, QuestionRow::class, Preferences::class, RecipeCache::class], version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)])
abstract class KitchenDb : RoomDatabase() {
    abstract fun kitchen(): KitchenDao
}

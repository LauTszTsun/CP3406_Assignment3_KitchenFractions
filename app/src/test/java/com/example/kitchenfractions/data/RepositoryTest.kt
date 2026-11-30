package com.example.kitchenfractions.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.kitchenfractions.model.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

fun recipeFixture(dish: Dish): String = checkNotNull(
    KitchenDb::class.java.getResourceAsStream("/recipes/${dish.mealId}.json")
).bufferedReader().use { it.readText() }

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RepositoryTest {
    private lateinit var db: KitchenDb
    private lateinit var repo: KitchenRepository
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private var payload: String? = null
    private fun open() {
        db = Room.databaseBuilder(context, KitchenDb::class.java, "repo-test").allowMainThreadQueries().build()
        repo = KitchenRepository(db, RecipeService { dish -> payload ?: recipeFixture(dish) })
    }
    @Before fun setup() { context.deleteDatabase("repo-test"); open() }
    @After fun close() { db.close(); context.deleteDatabase("repo-test") }

    @Test fun interruptedLessonResumesAndCompletionCountsOnce() = runBlocking {
        repo.start()
        val id = repo.latest.first()!!.lesson.id
        repo.advance(id, 0)
        assertEquals(0, repo.latest.first()!!.lesson.position)
        repo.answer(id, 0, 1)
        repo.answer(id, 0, 2)
        repo.start()
        db.close()
        open()
        val resumed = repo.latest.first()!!
        assertEquals(id, resumed.lesson.id)
        assertEquals(1, resumed.current.selected)
        assertEquals(0, repo.completed.first())
        repo.advance(id, 0)
        repo.advance(id, 0)
        repo.answer(id, 1, 0)
        repo.advance(id, 1)
        repo.answer(id, 2, 0)
        repo.advance(id, 2)
        repo.advance(id, 2)
        assertEquals(1, repo.completed.first())
        assertEquals(2, repo.recent.first().single().correct)
        assertEquals(3, repo.skillTotals.first().sumOf { it.attempts })
    }
    @Test fun savedPreferencesApplyToNextLesson() = runBlocking {
        repo.setFocus(Skill.HALVE)
        repo.setHints(false)
        db.close()
        open()
        repo.start()
        assertFalse(repo.preferences.first().hints)
        assertTrue(repo.latest.first()!!.questions.all { it.skill == "HALVE" })
    }
    @Test fun recommendedPracticeOverridesFocusForOneRoundOnly() = runBlocking {
        repo.setFocus(Skill.DOUBLE)
        val id = repo.start(focusOverride = Skill.HALVE)
        assertEquals("DOUBLE", repo.preferences.first().focus)
        assertTrue(repo.lesson(id).first()!!.questions.all { it.skill == "HALVE" })
    }
    @Test fun malformedRefreshKeepsUsableOfflineRecipe() = runBlocking {
        repo.refreshRecipe(Dish.PANCAKES)
        val first = repo.savedRecipes.first()[Dish.PANCAKES]!!
        payload = """{"meals":null}"""
        assertTrue(runCatching { repo.refreshRecipe(Dish.PANCAKES) }.isFailure)
        db.close()
        open()
        assertEquals(first, repo.savedRecipes.first()[Dish.PANCAKES])
        repo.start(repo.savedRecipes.first()[Dish.PANCAKES])
        assertTrue(repo.latest.first()!!.questions.all { it.dish == "Pancakes" })
    }
    @Test fun eachDishHasItsOwnDownloadAndAcceptsFractionalUnits() = runBlocking {
        val downloadable = Dish.entries.filter { it.mealId != null }
        downloadable.forEach { repo.refreshRecipe(it) }
        assertEquals(downloadable.associateWith { it.base }, repo.savedRecipes.first())
        payload = recipeFixture(Dish.CONGEE).replace("1/2 cup", "3/4 cup")
        repo.refreshRecipe(Dish.CONGEE)
        assertEquals("¾ cup", repo.savedRecipes.first().getValue(Dish.CONGEE).measures.first().label())
        payload = recipeFixture(Dish.CONGEE)
        assertTrue(runCatching { repo.refreshRecipe(Dish.PIZZA) }.isFailure)
        assertEquals(Dish.PIZZA.base, repo.savedRecipes.first()[Dish.PIZZA])
        db.close()
        open()
        assertEquals(4, repo.savedRecipes.first().size)
    }

    @Test fun originalPancakeCacheAndUnfinishedLessonSurviveUpgrade() = runBlocking {
        db.kitchen().cache(RecipeCache(id = 1, payload = recipeFixture(Dish.PANCAKES)))
        repo.start(Dish.PANCAKES.base)
        val id = repo.latest.first()!!.lesson.id
        repo.answer(id, 0, 1)
        repo.refreshRecipe(Dish.BROWNIES)
        repo.start(Dish.BROWNIES.base)
        db.close()
        open()
        assertEquals(id, repo.start(Dish.PANCAKES.base))
        assertEquals(1, repo.lesson(id).first()!!.current.selected)
        assertEquals(setOf(Dish.PANCAKES, Dish.BROWNIES), repo.savedRecipes.first().keys)
    }
    @Test fun installedVersionOneMigratesWithItsScoreAndSettings() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "upgrade-from-v1.db"
        context.deleteDatabase(name)
        val schemaName = "schemas/com.example.kitchenfractions.data.KitchenDb/1.json"
        val file = listOf(java.io.File(schemaName), java.io.File("app", schemaName)).first { it.isFile }
        val schema = org.json.JSONObject(file.readText()).getJSONObject("database")
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { old ->
            val tables = schema.getJSONArray("entities")
            for (i in 0 until tables.length()) {
                val table = tables.getJSONObject(i)
                old.execSQL(table.getString("createSql").replace("\${TABLE_NAME}", table.getString("tableName")))
            }
            val setup = schema.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) old.execSQL(setup.getString(i))
            old.execSQL("INSERT INTO Preferences VALUES (1, 0, 'HALVE')")
            old.execSQL("INSERT INTO LessonRow VALUES (12, 'Old lesson', 0, 100)")
            old.execSQL("""INSERT INTO QuestionRow
                (lessonId, position, skill, dish, prompt, first, second, third, correct, why, hint, selected)
                VALUES (12, 0, 'HALVE', 'Pancakes', 'Old prompt', 'A', 'B', 'C', 1, 'Old explanation', 'Old hint', 1)""")
            old.version = 1
        }
        val upgraded = Room.databaseBuilder(context, KitchenDb::class.java, name).allowMainThreadQueries().build()
        try {
            val dao = upgraded.kitchen()
            assertEquals("HALVE", dao.currentPreferences()!!.focus)
            assertFalse(dao.currentPreferences()!!.hints)
            assertEquals(1, dao.recent().first().single().correct)
            val item = dao.question(12, 0)!!
            assertNull(item.answerUnit)
            assertEquals("B", item.answerLabel(item.selected!!))
            assertEquals(12L, dao.lesson(12).first()!!.lesson.id)
        } finally {
            upgraded.close()
            context.deleteDatabase(name)
        }
        Unit
    }
}

package com.example.kitchenfractions.data

import androidx.room.withTransaction
import com.example.kitchenfractions.model.*
import kotlinx.coroutines.flow.map

class KitchenRepository(private val db: KitchenDb, private val service: RecipeService) {
    private val dao = db.kitchen()
    val preferences = dao.preferences().map { it ?: Preferences() }
    val latest = dao.latest()
    fun lesson(id: Long) = dao.lesson(id)
    val skillTotals = dao.skillTotals()
    val recent = dao.recent()
    val completed = dao.completed()
    val savedRecipes = dao.recipes().map { rows ->
        rows.mapNotNull { row ->
            val dish = Dish.entries.find { it.cacheId == row.id } ?: return@mapNotNull null
            runCatching { dish to readRecipe(dish, row.payload) }.getOrNull()
        }.toMap()
    }

    suspend fun refreshRecipe(dish: Dish) {
        require(dish.mealId != null)
        val json = service.load(dish)
        readRecipe(dish, json)
        dao.cache(RecipeCache(id = dish.cacheId, payload = json))
    }

    suspend fun start(recipe: Recipe? = null, beginner: Boolean = false,
                      focusOverride: Skill? = null) = db.withTransaction {
        val prefs = dao.currentPreferences() ?: Preferences()
        val focus = when {
            beginner -> Skill.BASICS
            focusOverride != null -> focusOverride
            else -> Skill.entries.find { it.name == prefs.focus }
        }
        val label = if (recipe == null) focus?.title ?: "Mixed practice" else "${recipe.title} challenge"
        dao.pending(label)?.let { return@withTransaction it }
        val questions = if (recipe == null) makeLesson(focus, dao.finishedCount())
            else recipeLesson(recipe, dao.completedFor(label))
        val id = dao.addLesson(LessonRow(name = label))
        dao.addQuestions(questions.mapIndexed { i, q -> QuestionRow.from(id, i, q) })
        id
    }

    suspend fun answer(id: Long, pos: Int, answer: Int) {
        val q = dao.question(id, pos) ?: return
        if (q.answerUnit == null) require(answer in q.options().indices)
        else require(answer >= 0 && (q.scoopSize == null || answer % q.scoopSize == 0))
        dao.select(id, pos, answer)
    }

    suspend fun advance(id: Long, pos: Int) = db.withTransaction {
        if (dao.question(id, pos)?.selected == null) return@withTransaction
        val final = pos == dao.length(id) - 1
        dao.advance(id, pos, if (final) pos else pos + 1, if (final) System.currentTimeMillis() else null)
        Unit
    }

    suspend fun setHints(enabled: Boolean) = updatePrefs { it.copy(hints = enabled) }
    suspend fun setFocus(skill: Skill?) = updatePrefs { it.copy(focus = skill?.name ?: "MIXED") }
    private suspend fun updatePrefs(change: (Preferences) -> Preferences) = db.withTransaction {
        dao.save(change(dao.currentPreferences() ?: Preferences()))
    }
}

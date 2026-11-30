package com.example.kitchenfractions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchenfractions.data.*
import com.example.kitchenfractions.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class Stats(val count: Int, val skills: List<SkillTotal>, val recent: List<PastLesson>)
data class KitchenState(val prefs: Preferences, val lesson: LessonWithQuestions?, val savedRecipes: Map<Dish, Recipe>, val stats: Stats)
enum class Download { IDLE, LOADING, UPDATED, FAILED }

class KitchenViewModel(private val repo: KitchenRepository) : ViewModel() {
    private val stats = combine(repo.completed, repo.skillTotals, repo.recent, ::Stats)
    val state = combine(repo.preferences, repo.latest, repo.savedRecipes, stats, ::KitchenState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    private val mutableDownload = MutableStateFlow<Map<Dish, Download>>(emptyMap())
    val download = mutableDownload.asStateFlow()

    fun fetch(dish: Dish) {
        if (mutableDownload.value[dish] == Download.LOADING) return
        mutableDownload.update { it + (dish to Download.LOADING) }
        viewModelScope.launch {
            try {
                repo.refreshRecipe(dish)
                mutableDownload.update { it + (dish to Download.UPDATED) }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableDownload.update { it + (dish to Download.FAILED) } }
        }
    }
    suspend fun start(recipe: Recipe? = null, beginner: Boolean = false,
                      focusOverride: Skill? = null): Long = repo.start(recipe, beginner, focusOverride)
    fun lesson(id: Long) = repo.lesson(id)
    fun answer(id: Long, pos: Int, option: Int) { viewModelScope.launch { repo.answer(id, pos, option) } }
    fun advance(id: Long, pos: Int) { viewModelScope.launch { repo.advance(id, pos) } }
    fun hints(value: Boolean) { viewModelScope.launch { repo.setHints(value) } }
    fun focus(skill: Skill?) { viewModelScope.launch { repo.setFocus(skill) } }
}

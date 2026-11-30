package com.example.kitchenfractions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import androidx.navigation.NavType
import androidx.navigation.navArgument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.kitchenfractions.ui.*
import com.example.kitchenfractions.model.Dish
import com.example.kitchenfractions.model.Skill

class MainActivity : ComponentActivity() {
    private val vm by viewModels<KitchenViewModel> {
        viewModelFactory { initializer { KitchenViewModel((application as KitchenApplication).repository) } }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KitchenTheme { KitchenApp(vm) } }
    }
}

private enum class Tab(val title: String) {
    HOME("Learning"), PRACTICE("Practice Quiz"), PROGRESS("Progress"), SETTINGS("Settings")
}

@Composable
fun KitchenApp(vm: KitchenViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val state by vm.state.collectAsStateWithLifecycle()
    val download by vm.download.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var opening by remember { mutableStateOf(false) }
    val s = state
    if (s == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val tabs = Tab.entries
    val route = entry?.destination?.route
    val activeTab = when (route) {
        "recipe/{dish}" -> Tab.HOME
        "quiz/{id}" -> Tab.PRACTICE
        else -> tabs.firstOrNull { it.name == route } ?: Tab.HOME
    }
    fun go(tab: Tab) {
        nav.navigate(tab.name) {
            popUpTo(nav.graph.findStartDestination().id)
            launchSingleTop = true
        }
    }
    fun openQuiz(dish: Dish?, beginner: Boolean = false) {
        if (opening) return
        opening = true
        val origin = nav.currentBackStackEntry
        scope.launch(Dispatchers.Main.immediate) {
            try {
                val id = vm.start(dish?.let { s.savedRecipes[it] ?: it.base }, beginner)
                if (nav.currentBackStackEntry == origin) {
                    go(Tab.PRACTICE)
                    nav.navigate("quiz/$id")
                }
            } finally { opening = false }
        }
    }
    Scaffold(bottomBar = {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEach { tab ->
                val icon = when (tab) {
                    Tab.HOME -> Icons.Default.Home
                    Tab.PRACTICE -> Icons.Default.PlayArrow
                    Tab.PROGRESS -> Icons.Default.Star
                    Tab.SETTINGS -> Icons.Default.Settings
                }
                NavigationBarItem(selected = activeTab == tab, onClick = { go(tab) },
                    icon = { Icon(icon, contentDescription = null) }, label = { Text(tab.title) })
            }
        }
    }) { padding ->
        NavHost(nav, Tab.HOME.name, Modifier.fillMaxSize().padding(padding)) {
            composable(Tab.HOME.name) {
                DishPicker(practice = false, beginner = { openQuiz(null, true) }, select = { nav.navigate("recipe/${it.name}") })
            }
            composable("recipe/{dish}") { page ->
                val dish = Dish.valueOf(requireNotNull(page.arguments?.getString("dish")))
                RecipePage(dish, s.savedRecipes[dish] ?: dish.base, download[dish] ?: Download.IDLE,
                    refresh = { vm.fetch(dish) }, practise = { openQuiz(dish) }, back = { go(Tab.HOME) })
            }
            composable(Tab.PRACTICE.name) {
                val pending = s.lesson?.lesson?.takeIf { it.completedAt == null }
                DishPicker(practice = true, beginner = { openQuiz(null, true) }, select = { openQuiz(it) }, mixed = { openQuiz(null) },
                    resumeTitle = pending?.name, resume = { pending?.let { nav.navigate("quiz/${it.id}") } })
            }
            composable("quiz/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { page ->
                val id = requireNotNull(page.arguments).getLong("id")
                val lesson by remember(id) { vm.lesson(id) }.collectAsStateWithLifecycle(initialValue = null)
                val current = lesson
                if (current == null) CircularProgressIndicator() else Practice(current, s.prefs.hints,
                    start = {
                        val dish = Dish.entries.firstOrNull { it.challengeName == current.lesson.name }
                        openQuiz(dish, beginner = current.lesson.name == Skill.BASICS.title)
                    },
                    answer = vm::answer, advance = vm::advance, progress = { go(Tab.PROGRESS) },
                    chooseRecipe = { go(Tab.PRACTICE) })
            }
            composable(Tab.PROGRESS.name) { Progress(s.stats) { go(Tab.PRACTICE) } }
            composable(Tab.SETTINGS.name) { Settings(s.prefs, vm::focus, vm::hints) }
        }
    }
}

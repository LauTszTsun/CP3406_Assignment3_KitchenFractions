package com.example.kitchenfractions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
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
    HOME("Learn"), PRACTICE("Practice"), PROGRESS("Progress"), SETTINGS("Settings")
}

@Composable
private fun TabSymbol(tab: Tab, active: Boolean) {
    val ink = if (active) Color(0xFF103C2B) else MaterialTheme.colorScheme.onSurfaceVariant
    when (tab) {
        Tab.HOME -> Canvas(Modifier.size(25.dp)) {
            val w = size.width
            val h = size.height
            val left = Path().apply {
                moveTo(w * .5f, h * .24f); quadraticTo(w * .30f, h * .10f, w * .12f, h * .22f)
                lineTo(w * .12f, h * .84f); quadraticTo(w * .31f, h * .76f, w * .5f, h * .89f)
            }
            val right = Path().apply {
                moveTo(w * .5f, h * .24f); quadraticTo(w * .70f, h * .10f, w * .88f, h * .22f)
                lineTo(w * .88f, h * .84f); quadraticTo(w * .69f, h * .76f, w * .5f, h * .89f)
            }
            drawPath(left, ink, style = Stroke(width = w / 12f))
            drawPath(right, ink, style = Stroke(width = w / 12f))
            drawLine(ink, Offset(w * .5f, h * .23f), Offset(w * .5f, h * .87f), w / 16f)
        }
        Tab.PRACTICE -> Box(Modifier.size(27.dp).border(2.dp, ink, CircleShape),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Default.PlayArrow, contentDescription = null,
                modifier = Modifier.size(19.dp), tint = ink)
        }
        Tab.PROGRESS -> Canvas(Modifier.size(25.dp)) {
            val w = size.width; val h = size.height
            listOf(.52f, .78f, 1f).forEachIndexed { index, fraction ->
                drawRect(ink, topLeft = Offset(w * (index * .34f), h * (1f - fraction)),
                    size = androidx.compose.ui.geometry.Size(w * .22f, h * fraction))
            }
        }
        Tab.SETTINGS -> Icon(Icons.Default.Settings, contentDescription = null,
            modifier = Modifier.size(27.dp), tint = ink)
    }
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
    fun openQuiz(dish: Dish?, beginner: Boolean = false, focusOverride: Skill? = null) {
        if (opening) return
        opening = true
        val origin = nav.currentBackStackEntry
        scope.launch(Dispatchers.Main.immediate) {
            try {
                val id = vm.start(dish?.let { s.savedRecipes[it] ?: it.base }, beginner, focusOverride)
                if (nav.currentBackStackEntry == origin) {
                    go(Tab.PRACTICE)
                    nav.navigate("quiz/$id")
                }
            } finally { opening = false }
        }
    }
    Scaffold(bottomBar = {
        NavigationBar(containerColor = Color(0xFFFFFDF8), tonalElevation = 0.dp) {
            tabs.forEach { tab ->
                NavigationBarItem(selected = activeTab == tab, onClick = { go(tab) },
                    icon = { TabSymbol(tab, activeTab == tab) },
                    label = { Text(tab.title, maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF103C2B), selectedTextColor = Color(0xFF103C2B),
                        indicatorColor = Color(0xFFDCE8C9)))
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
            composable(Tab.PROGRESS.name) {
                Progress(s.stats, practise = { go(Tab.PRACTICE) },
                    practiseSkill = { openQuiz(null, focusOverride = it) })
            }
            composable(Tab.SETTINGS.name) { Settings(s.prefs, vm::focus, vm::hints) }
        }
    }
}

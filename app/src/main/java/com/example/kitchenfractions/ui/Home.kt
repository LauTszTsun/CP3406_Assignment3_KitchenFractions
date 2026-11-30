package com.example.kitchenfractions.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kitchenfractions.Download
import com.example.kitchenfractions.R
import com.example.kitchenfractions.model.*

private val dishes = listOf(Dish.HAM_MACARONI, Dish.EGG_SANDWICH, Dish.ONIGIRI) +
    Dish.entries.filterNot { it in listOf(Dish.HAM_MACARONI, Dish.EGG_SANDWICH, Dish.ONIGIRI) }
private val batchSizes = listOf(Amount.of(1, 2), Amount.of(1), Amount.of(3, 2), Amount.of(2))

private val Dish.photo: Int get() = when (this) {
    Dish.PIZZA -> R.drawable.dish_pizza
    Dish.CONGEE -> R.drawable.dish_congee
    Dish.BROWNIES -> R.drawable.dish_brownies
    Dish.PANCAKES -> R.drawable.dish_pancakes
    Dish.HAM_MACARONI -> R.drawable.dish_ham_macaroni
    Dish.EGG_SANDWICH -> R.drawable.dish_egg_sandwich
    Dish.MILK_TOAST -> R.drawable.dish_milk_toast
    Dish.MANGO_PUDDING -> R.drawable.dish_mango_pudding
    Dish.TOMATO_EGG -> R.drawable.dish_tomato_egg
    Dish.STEAMED_EGG -> R.drawable.dish_steamed_egg
    Dish.ONIGIRI -> R.drawable.dish_onigiri
    Dish.MISO_SOUP -> R.drawable.dish_miso_soup
    Dish.CUCUMBER_SALAD -> R.drawable.dish_cucumber_salad
    Dish.KIMCHI_RICE -> R.drawable.dish_kimchi_rice
    Dish.BRUSCHETTA -> R.drawable.dish_bruschetta
    Dish.GARLIC_SPAGHETTI -> R.drawable.dish_garlic_spaghetti
    Dish.GRILLED_CHEESE -> R.drawable.dish_grilled_cheese
    Dish.MAC_CHEESE -> R.drawable.dish_mac_cheese
    Dish.BEANS_TOAST -> R.drawable.dish_beans_toast
    Dish.JACKET_POTATO -> R.drawable.dish_jacket_potato
}

@Composable
fun DishPicker(practice: Boolean, beginner: () -> Unit, select: (Dish) -> Unit, mixed: () -> Unit = {},
               resumeTitle: String? = null, resume: () -> Unit = {}) {
    var showGuide by rememberSaveable { mutableStateOf(false) }
    var cuisine by rememberSaveable { mutableStateOf("All") }
    val cuisines = remember {
        val preferred = listOf("Hong Kong", "Chinese", "Japanese", "Korean", "Italian", "American", "British")
        dishes.map { it.guide.cuisine }.distinct().sortedBy { name ->
            preferred.indexOf(name).takeIf { it >= 0 } ?: Int.MAX_VALUE
        }
    }
    val filtered = dishes.filter { cuisine == "All" || it.guide.cuisine == cuisine }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(0.dp)) {
            CookbookHero(practice)
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (practice) {
                    if (resumeTitle != null) ResumeLessonCard(resumeTitle, resume)
                    Section("Choose your challenge")
                    Text("Each round has three questions. You will see an explanation after every answer.",
                        style = MaterialTheme.typography.bodyMedium, color = Color(0xFF526057))
                    PracticeChoice("Beginner quiz", "LEVEL 1 · MEASURING",
                        "Practise quarters, measuring spoons and halving a serving.",
                        featured = true, onClick = beginner)
                    PracticeChoice("Skills practice", "LEVEL 2 · SCALING",
                        "Double, halve and scale recipes with fraction questions.",
                        featured = false, onClick = mixed)
                } else {
                    BeginnerGuideCard(showGuide) { showGuide = !showGuide }
                    if (showGuide) BeginnerGuide(beginner)
                }
                if (practice) {
                    Text("LEVEL 3 · REAL RECIPES", style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF476A57), fontWeight = FontWeight.Bold)
                    Text("Choose a dish to practise with its ingredients:",
                        style = MaterialTheme.typography.bodyMedium, color = Color(0xFF526057))
                }
                Row(Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    (listOf("All") + cuisines).forEach { name ->
                        if (cuisine == name) {
                            Button(onClick = { cuisine = name },
                                shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 18.dp),
                                modifier = Modifier.height(42.dp)) { Text(name) }
                        } else {
                            OutlinedButton(onClick = { cuisine = name },
                                shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 18.dp),
                                modifier = Modifier.height(42.dp),
                                border = BorderStroke(1.dp, Color(0xFF969C8D))) { Text(name) }
                        }
                    }
                }
                filtered.forEach { dish -> DishCard(dish) { select(dish) } }
                PhotoCredits()
            }
        }
    }
}

@Composable
private fun ResumeLessonCard(lessonName: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFFE5C5B2)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8E6D5))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(48.dp).background(Color(0xFFBD6745), CircleShape),
                contentAlignment = Alignment.Center) {
                Text("▶", style = MaterialTheme.typography.titleLarge,
                    color = Color.White)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("UNFINISHED LESSON", style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8D513C), fontWeight = FontWeight.Bold)
                Text("Continue learning", style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF15372B), fontWeight = FontWeight.Bold)
                Text(lessonName, style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF514E46))
            }
            Text("›", style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFFA85B3F))
        }
    }
}

@Composable
private fun PracticeChoice(title: String, level: String, description: String,
                           featured: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFD5DCCB)),
        colors = CardDefaults.cardColors(containerColor =
            if (featured) Color(0xFFDCE8C9) else Color.White)) {
        Column(Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(level, style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF476A57), fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = Color(0xFF15372B))
                Text("›", style = MaterialTheme.typography.headlineMedium, color = Pine)
            }
            Text(description, style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF425349))
        }
    }
}

@Composable
private fun CookbookHero(practice: Boolean) {
    Column(Modifier.fillMaxWidth().background(Color(0xFF103C2B))) {
        Row(Modifier.fillMaxWidth().heightIn(min = 92.dp).padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (practice) "Practice time" else "Recipe library",
                    Modifier.semantics { heading() }, maxLines = 1,
                    softWrap = false, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 31.sp),
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFF1D9))
                if (practice) Text("Try a kitchen challenge",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFFEAC4))
            }
            MeasuringJug(Modifier.size(width = 82.dp, height = 75.dp))
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFE5B763)))
    }
}

@Composable
private fun BeginnerGuideCard(open: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCE8C9))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MeasuringSpoons(Modifier.size(66.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(if (open) "Hide beginner guide" else "Beginner guide",
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                    color = Color(0xFF15372B))
                Text("Learn cups, spoons and fractions", style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF274237))
            }
            Text(if (open) "⌃" else "›", style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF15372B))
        }
    }
}

@Composable
private fun DishCard(dish: Dish, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFE0D8C8)),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(dish.photo), contentDescription = null,
                modifier = Modifier.size(110.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(dish.libraryTitle, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = Color(0xFF17392B), fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                dish.localName?.let { localName ->
                    Text(localName, style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF294C3D), maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                }
                Text(dish.libraryMeta, style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF56635A), maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
            Text("›", style = MaterialTheme.typography.headlineLarge, color = Pine)
        }
    }
}

@Composable
private fun MeasuringSpoons(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val ink = Color(0xFF547265)
        val w = size.width
        val h = size.height
        listOf(.27f, .49f, .70f).forEachIndexed { index, y ->
            val radius = (12 - 2 * index) * (w / 70f)
            drawCircle(ink, radius = radius, center = Offset(w * .28f, h * y),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = w / 42f))
            drawLine(ink, Offset(w * .28f + radius, h * y),
                Offset(w * .86f, h * (y - .13f)), strokeWidth = w / 42f)
        }
    }
}

@Composable
private fun BeginnerGuide(practise: () -> Unit) {
    Panel {
        Section("Start with fractions")
        Text("A fraction shows part of a whole. The bottom number tells you how many equal parts there are; the top number tells you how many parts you use.")
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp),
            color = Color(0xFFE9F0DD)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("½ = ¼ + ¼", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = Pine)
                Row(Modifier.fillMaxWidth().height(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(4) { index ->
                        Box(Modifier.weight(1f).fillMaxHeight().background(
                            if (index < 2) Pine else Color(0xFFCCD7C0), RoundedCornerShape(5.dp)))
                    }
                }
                Text("Two coloured quarters make one half.",
                    style = MaterialTheme.typography.bodySmall, color = Color(0xFF425349))
            }
        }
        Section("Measuring cups and spoons")
        Text("In these recipes, 1 cup is 240 mL, 1 tablespoon (tbsp) is 15 mL and 1 teaspoon (tsp) is 5 mL. Fill measuring spoons level with the rim.")
        Text("½ cup = two ¼-cup measures", fontWeight = FontWeight.Bold, color = Pine)
        Text("1 tbsp = 3 tsp = 15 mL", fontWeight = FontWeight.Bold, color = Pine)
        Text("Worked example: fill a ¼-cup scoop twice to measure ½ cup. Fill a 5 mL teaspoon three times to measure 1 tablespoon.")
        Section("Changing the batch")
        Text("1× means the original recipe. Choose ½× to make half the amount or 2× to make double.")
        Text("Example 1: Two servings need 80 g of cheese. One serving is half: 80 ÷ 2 = 40 g.")
        Text("Example 2: Two servings need ½ cup of oats. One serving needs ¼ cup, so three servings need ¼ + ¼ + ¼ = ¾ cup.")
        Section("Check the unit")
        Text("Use a scale for grams (g), a measuring jug for millilitres (mL), and level spoons for tsp or tbsp. Check whether a recipe asks for dry or cooked rice.")
        Text("Ready to try it? The beginner quiz has three questions based on these examples.",
            style = MaterialTheme.typography.bodyMedium)
        Button(onClick = practise, modifier = Modifier.fillMaxWidth()) {
            Text("Try the beginner quiz")
        }
    }
}

@Composable
private fun PhotoCredits() {
    var open by rememberSaveable { mutableStateOf(false) }
    var unavailableLink by rememberSaveable { mutableStateOf<String?>(null) }
    val uri = LocalUriHandler.current
    fun openLink(link: String) {
        unavailableLink = try { uri.openUri(link); null } catch (_: IllegalArgumentException) { link }
    }
    TextButton(onClick = { open = !open }) { Text(if (open) "Hide photo credits" else "Photo credits") }
    if (open) {
        Text("Photos from Wikimedia Commons were resized and converted to WebP.")
        val entries = listOf(R.array.photo_macaroni, R.array.photo_pizza, R.array.photo_congee,
            R.array.photo_brownies, R.array.photo_pancakes,
            R.array.photo_egg_sandwich, R.array.photo_milk_toast, R.array.photo_mango_pudding,
            R.array.photo_tomato_egg, R.array.photo_steamed_egg, R.array.photo_onigiri,
            R.array.photo_miso_soup, R.array.photo_cucumber_salad, R.array.photo_kimchi_rice,
            R.array.photo_bruschetta, R.array.photo_garlic_spaghetti, R.array.photo_grilled_cheese,
            R.array.photo_mac_cheese, R.array.photo_beans_toast, R.array.photo_jacket_potato)
        entries.forEach { entry ->
            val (title, author, source, licence, terms) = stringArrayResource(entry)
            Panel {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text("Photograph by $author")
                TextButton(onClick = { openLink(source) }) { Text("Original photograph") }
                TextButton(onClick = { openLink(terms) }) { Text(licence) }
            }
        }
        unavailableLink?.let { Text(it) }
    }
}

@Composable
fun RecipePage(dish: Dish, recipe: Recipe, download: Download, refresh: () -> Unit, practise: () -> Unit, back: () -> Unit) {
    val guide = dish.guide
    var sizeIndex by rememberSaveable(dish.name) { mutableIntStateOf(1) }
    var linkFailed by rememberSaveable(dish.name) { mutableStateOf(false) }
    val uri = LocalUriHandler.current
    val scale = batchSizes[sizeIndex]
    Page {
        TextButton(onClick = back, contentPadding = PaddingValues(0.dp)) { Text("← All recipes") }
        Image(painterResource(dish.photo), contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(23.dp)),
            contentScale = ContentScale.Crop)
        Text(guide.cuisine.uppercase(), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        PageTitle(recipe.title)
        dish.localName?.let { localName ->
            Text(localName, style = MaterialTheme.typography.titleLarge,
                color = Pine, fontWeight = FontWeight.Medium)
        }
        val summary = dish.localName?.let { guide.description.removePrefix("$it · ") }
            ?: guide.description
        Text(summary, style = MaterialTheme.typography.bodyLarge)
        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Text("ORIGINAL BATCH  ·  ${guide.baseYield}", Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                style = MaterialTheme.typography.labelMedium, color = Pine, fontWeight = FontWeight.Bold)
        }
        Section("Ingredients")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            batchSizes.forEachIndexed { index, amount ->
                FilterChip(selected = index == sizeIndex, onClick = { sizeIndex = index },
                    modifier = Modifier.semantics { stateDescription = "${amount.label()} times the original batch" },
                    label = { Text("${amount.label()}×") })
            }
        }
        Panel {
            (recipe.measures + guide.extras).forEach { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(item.ingredient.replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
                    Text(item.label(item.amount.scale(scale.top, scale.bottom)), color = Pine, fontWeight = FontWeight.Bold)
                }
            }
            guide.measuringTip?.let {
                Text("Beginner tip", fontWeight = FontWeight.Bold)
                Text(it)
            }
            if (guide.notes.isNotBlank()) Text(guide.notes, style = MaterialTheme.typography.bodyMedium)
        }
        Section("Cooking steps")
        guide.steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${index + 1}.", color = Pine, fontWeight = FontWeight.Bold)
                Text(step)
            }
        }
        OutlinedButton(onClick = {
            linkFailed = try { uri.openUri(guide.url); false } catch (_: IllegalArgumentException) { true }
        }) { Text(if (dish.world == null) "Original recipe · ${guide.source}" else "Recipe reference · ${guide.source}") }
        if (linkFailed) Text(guide.url)
        Button(onClick = practise, modifier = Modifier.fillMaxWidth()) { Text("Practise this dish") }
        if (dish.mealId != null) {
            when (download) {
                Download.LOADING -> Text("Refreshing ingredients…")
                Download.FAILED -> Text("Couldn't refresh. You can still use the ingredients shown.")
                Download.UPDATED -> Text("Updated ingredients saved on this device.")
                Download.IDLE -> Unit
            }
            TextButton(onClick = refresh, enabled = download != Download.LOADING) { Text("Refresh ingredients") }
        }
    }
}

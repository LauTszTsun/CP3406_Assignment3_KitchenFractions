package com.example.kitchenfractions.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kitchenfractions.Download
import com.example.kitchenfractions.R
import com.example.kitchenfractions.model.*

private val dishes = listOf(Dish.HAM_MACARONI) + Dish.entries.filterNot { it == Dish.HAM_MACARONI }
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
    Page {
        PageTitle(if (practice) "Choose a dish quiz" else "Recipe library")
        Text(if (practice) "Pick a dish for three fraction activities." else "Choose a dish to read its ingredients and cooking steps.")
        if (practice) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = beginner) { Text("Beginner quiz") }
                TextButton(onClick = mixed) { Text("Skills practice") }
            }
        } else {
            OutlinedButton(onClick = { showGuide = !showGuide }) {
                Text(if (showGuide) "Hide beginner guide" else "Beginner guide")
            }
            if (showGuide) BeginnerGuide(beginner)
        }
        if (practice && resumeTitle != null) {
            OutlinedButton(onClick = resume) { Text("Continue · $resumeTitle") }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("All") + dishes.map { it.guide.cuisine }.distinct()).forEach { name ->
                FilterChip(cuisine == name, onClick = { cuisine = name }, label = { Text(name) })
            }
        }
        dishes.filter { cuisine == "All" || it.guide.cuisine == cuisine }.forEach { dish ->
            Card(onClick = { select(dish) }, modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(dish.photo), null, Modifier.size(62.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop)
                    Column(Modifier.weight(1f)) {
                        Text(dish.base.title, style = MaterialTheme.typography.titleMedium, color = Pine, fontWeight = FontWeight.Bold)
                        Text(dish.guide.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        PhotoCredits()
    }
}

@Composable
private fun BeginnerGuide(practise: () -> Unit) {
    Panel {
        Section("Measuring cups and spoons")
        Text("Use a measuring cup and level spoons. In these recipes, 1 cup is 240 mL, 1 tablespoon (tbsp) is 15 mL and 1 teaspoon (tsp) is 5 mL.")
        Text("To measure ½ cup with a ¼-cup scoop, fill it twice. ¼ + ¼ = ½. For 1 tablespoon, use three teaspoons: 5 + 5 + 5 = 15 mL.")
        Section("Changing the batch")
        Text("1× is the recipe as written. For ½×, divide each ingredient by two. For 2×, double each ingredient. If two servings use 80 g of cheese, one serving uses 40 g.")
        Text("Two servings use ½ cup of oats. One serving uses ¼ cup. For three servings, measure ¼ + ¼ + ¼ = ¾ cup.")
        Section("Check the unit")
        Text("Use a scale for grams (g) and a jug for millilitres (mL). Check whether the ingredient calls for dry or cooked rice before measuring.")
        Button(onClick = practise) { Text("Try the beginner quiz") }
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
        TextButton(onClick = back) { Text("All recipes") }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(dish.photo), null, Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop)
            Column(Modifier.weight(1f)) {
                PageTitle(recipe.title)
                Text(guide.description, style = MaterialTheme.typography.titleMedium)
            }
        }
        Text("1× batch · ${guide.baseYield}")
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

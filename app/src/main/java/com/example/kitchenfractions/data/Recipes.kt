package com.example.kitchenfractions.data

import com.example.kitchenfractions.model.*
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

fun interface RecipeService {
    suspend fun load(dish: Dish): String
}

class MealDbService : RecipeService {
    override suspend fun load(dish: Dish): String = withContext(Dispatchers.IO) {
        val url = URL("https://www.themealdb.com/api/json/v1/1/lookup.php?i=${requireNotNull(dish.mealId)}")
        val connection = url.openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            if (connection.responseCode != 200) throw IOException("Recipe unavailable")
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally { connection.disconnect() }
    }
}

private val measurement = Regex("""(?:(\d{1,4})\s+)?(\d{1,4})(?:/(\d{1,2}))?\s*([a-z]+)""")

private fun parseMeasure(raw: String, ingredient: RecipeMeasure): RecipeMeasure {
    val text = raw.lowercase().replace("½", " 1/2").replace("¼", " 1/4").replace("¾", " 3/4").trim()
    val match = requireNotNull(measurement.matchEntire(text))
    val (whole, top, bottom, unit) = match.destructured
    val d = bottom.toIntOrNull() ?: 1
    require(d in 1..16 && (whole.isEmpty() || bottom.isNotEmpty()))
    val amount = Amount.of((whole.toIntOrNull() ?: 0) * d + top.toInt(), d)
    // Limit quantities to positive amounts suitable for these three-question lessons.
    require(amount.top in 1..10000)
    val canonical = when (unit) {
        "g", "grams" -> "g"
        "ml" -> "mL"
        "tbs", "tbls", "tbsp", "tablespoon", "tablespoons" -> "tbsp"
        "tsp", "teaspoon", "teaspoons" -> "tsp"
        "cup", "cups" -> "cup"
        else -> throw IllegalArgumentException("Unknown measurement")
    }
    require(canonical == ingredient.unit)
    return ingredient.copy(amount = amount)
}

fun readRecipe(dish: Dish, payload: String): Recipe {
    val item = JSONObject(payload).getJSONArray("meals").getJSONObject(0)
    require(item.getString("idMeal") == dish.mealId.toString())
    val measures = dish.base.measures.map { expected ->
        val index = (1..20).first { i ->
            item.optString("strIngredient$i").trim().equals(expected.ingredient, ignoreCase = true)
        }
        parseMeasure(item.getString("strMeasure$index"), expected)
    }
    return dish.base.copy(measures = measures)
}

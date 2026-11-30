package com.example.kitchenfractions.model

internal fun ingredient(name: String, n: Int, unit: String, d: Int = 1) =
    RecipeMeasure(name, Amount.of(n, d), unit)

/** Stable cache keys preserve previously downloaded recipes. */
enum class Dish(val cacheId: Int, val mealId: Int?, val base: Recipe, val world: WorldDish? = null) {
    PIZZA(53014, 53014, Recipe("Margherita pizza", listOf(
        ingredient("plain flour", 225, "g"), ingredient("mozzarella", 70, "g"), ingredient("salt", 3, "tsp", 2)))),
    CONGEE(52956, 52956, Recipe("Chicken congee", listOf(
        ingredient("rice", 1, "cup", 2), ingredient("ginger", 1, "tsp"), ingredient("water", 8, "cup")))),
    BROWNIES(52860, 52860, Recipe("Raspberry brownies", listOf(
        ingredient("cocoa", 50, "g"), ingredient("salted butter", 250, "g"), ingredient("raspberries", 200, "g")))),
    // The first release stored its downloaded pancake recipe under key 1.
    PANCAKES(1, 52854, Recipe("Pancakes", listOf(
        ingredient("flour", 100, "g"), ingredient("milk", 300, "mL"), ingredient("sunflower oil", 1, "tbsp")))),
    HAM_MACARONI(2, null, Recipe("Ham macaroni soup", listOf(
        ingredient("dry elbow macaroni", 250, "g"), ingredient("chicken stock", 500, "mL"),
        ingredient("water for the broth", 500, "mL"), ingredient("cooked ham", 200, "g"),
        ingredient("green peas", 70, "g"), ingredient("sweetcorn kernels", 60, "g")
    ))),
    EGG_SANDWICH(3, WorldDish.EGG_SANDWICH),
    MILK_TOAST(4, WorldDish.MILK_TOAST),
    MANGO_PUDDING(5, WorldDish.MANGO_PUDDING),
    TOMATO_EGG(6, WorldDish.TOMATO_EGG),
    STEAMED_EGG(7, WorldDish.STEAMED_EGG),
    ONIGIRI(8, WorldDish.ONIGIRI),
    MISO_SOUP(9, WorldDish.MISO_SOUP),
    CUCUMBER_SALAD(10, WorldDish.CUCUMBER_SALAD),
    KIMCHI_RICE(11, WorldDish.KIMCHI_RICE),
    BRUSCHETTA(12, WorldDish.BRUSCHETTA),
    GARLIC_SPAGHETTI(13, WorldDish.GARLIC_SPAGHETTI),
    GRILLED_CHEESE(14, WorldDish.GRILLED_CHEESE),
    MAC_CHEESE(15, WorldDish.MAC_CHEESE),
    BEANS_TOAST(16, WorldDish.BEANS_TOAST),
    JACKET_POTATO(17, WorldDish.JACKET_POTATO);

    constructor(cacheId: Int, data: WorldDish) : this(cacheId, null, data.recipe, data)

    val challengeName get() = "${base.title} challenge"
}

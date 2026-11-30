package com.example.kitchenfractions.model

/** Exact arithmetic for the small, positive quantities used in a lesson. */
@ConsistentCopyVisibility
data class Amount private constructor(val top: Int, val bottom: Int) {
    companion object {
        fun of(top: Int, bottom: Int = 1): Amount {
            require(top >= 0 && bottom > 0)
            var a = top
            var b = bottom
            while (b != 0) {
                val remainder = a % b
                a = b
                b = remainder
            }
            return Amount(top / a, bottom / a)
        }
    }
    fun scale(n: Int, d: Int) = of(top * n, bottom * d)

    fun label(): String {
        val whole = top / bottom
        val remainder = top % bottom
        if (remainder == 0) return whole.toString()
        val fraction = mapOf("1/2" to "½", "1/4" to "¼", "3/4" to "¾",
            "1/8" to "⅛", "3/8" to "⅜", "5/8" to "⅝", "7/8" to "⅞",
            "1/3" to "⅓", "2/3" to "⅔")[ "$remainder/$bottom" ]
        val part = fraction ?: "$remainder/$bottom"
        return if (whole == 0) part else if (fraction != null) "$whole$part" else "$whole $part"
    }
}

enum class Skill(val title: String, val from: Int, val to: Int, val hint: String) {
    DOUBLE("Double a recipe", 2, 4, "Four people need two batches. Add the original amount to itself."),
    HALVE("Halve a recipe", 4, 2, "Two people need half as much as four. Split the original amount into two equal parts."),
    SCALE("Scale from 2 to 3", 2, 3, "Find the amount for one person first. Then multiply that amount by three."),
    BASICS("Beginner quiz", 1, 1, "Use the worked examples in the beginner guide."),
    APPLY("Kitchen problems", 1, 1, "Identify what you have and what you need to find.");

    companion object {
        val scaling = listOf(DOUBLE, HALVE, SCALE)
    }
}

data class Question(
    val skill: Skill, val dish: String, val prompt: String, val options: List<String>,
    val correct: Int, val why: String, val hint: String = skill.hint,
    val answerUnit: String? = null, val scoopSize: Int? = null
)

private val originals = listOf(
    Question(Skill.DOUBLE, "Margherita pizza", "Pizza for 2 uses ¾ cup of grated cheese. How much cheese do you need for 4?",
        listOf("¾ cup", "1½ cups", "3 cups"), 1, "Two batches need ¾ + ¾ = 6/4 = 1½ cups."),
    Question(Skill.HALVE, "Pea soup", "Soup for 4 uses 1½ cups of peas. How much do you need for 2?",
        listOf("½ cup", "1 cup", "¾ cup"), 2, "1½ cups is six quarter-cups. Half of six is three, so you need ¾ cup."),
    Question(Skill.SCALE, "Raspberry brownies", "Brownies for 2 use ½ cup of raspberries. How much fruit do you need for 3?",
        listOf("¾ cup", "1 cup", "½ cup"), 0, "One person needs ¼ cup. Three people need three quarter-cups, or ¾ cup.")
)

private data class Ingredient(val dish: String, val food: String, val cups: Amount)
private val ingredients = listOf(
    Ingredient("Berry oats", "oats", Amount.of(3, 4)),
    Ingredient("Fruit salad", "berries", Amount.of(1, 2)),
    Ingredient("Rice bowls", "rice", Amount.of(3, 2)),
    Ingredient("Yoghurt bowls", "yoghurt", Amount.of(1, 4)),
    Ingredient("Lentil soup", "lentils", Amount.of(1)),
    Ingredient("Corn cakes", "corn", Amount.of(5, 4))
)

private fun cups(a: Amount) = a.label() + if (a.top <= a.bottom) " cup" else " cups"

private fun choices(correct: String, others: List<String>, slot: Int): List<String> =
    others.filter { it != correct }.distinct().take(2).toMutableList().apply { add(slot, correct) }

private fun kitchenQuestion(skill: Skill, item: Ingredient, slot: Int): Question {
    val base = item.cups
    val result = base.scale(skill.to, skill.from)
    val distractors = listOf(base, base.scale(2, 1), base.scale(1, 2), base.scale(3, 2)).map(::cups)
    val why = when (skill) {
        Skill.DOUBLE -> "Two batches use ${base.label()} + ${base.label()} = ${cups(result)}."
        Skill.HALVE -> "Divide ${cups(base)} into two equal portions. Each portion is ${cups(result)}."
        Skill.SCALE -> "One person needs ${cups(base.scale(1, 2))}. Three people need ${cups(result)}."
        Skill.BASICS, Skill.APPLY -> error("This activity requires a scaling skill")
    }
    return Question(skill, item.dish,
        "${item.dish} for ${skill.from} people uses ${cups(base)} of ${item.food}. How much do you need for ${skill.to}?",
        choices(cups(result), distractors, slot), slot, why)
}

fun makeLesson(focus: Skill?, round: Int): List<Question> {
    if (focus == Skill.BASICS) return beginnerQuestions(round)
    if (focus == Skill.APPLY) return List(3) { i ->
        val dish = WorldDish.entries[(round + i) % WorldDish.entries.size]
        dish.problem.question(Skill.APPLY, dish.recipe.title, round + i)
    }
    val skills = focus?.let { listOf(it, it, it) } ?: Skill.scaling
    return skills.mapIndexed { i, skill ->
        if (round == 0 && (focus == null || i == 0)) originals.first { it.skill == skill }
        else kitchenQuestion(skill, ingredients[(round + i * 2) % ingredients.size], (i + round) % 3)
    }
}

/** The remote service provides the quantities for one whole batch, not a serving count. */
data class RecipeMeasure(val ingredient: String, val amount: Amount, val unit: String) {
    fun label(quantity: Amount = amount): String {
        val suffix = when {
            unit == "cup" && quantity.top > quantity.bottom -> "cups"
            unit in listOf("sheet", "sheets") -> if (quantity.top <= quantity.bottom) "sheet" else "sheets"
            unit in listOf("clove", "cloves") -> if (quantity.top <= quantity.bottom) "clove" else "cloves"
            quantity.top <= quantity.bottom -> when (unit) {
                "eggs" -> "egg"
                "slices" -> "slice"
                "potatoes" -> "potato"
                "leaves" -> "leaf"
                else -> unit
            }
            else -> unit
        }
        return "${quantity.label()} $suffix"
    }
}
data class Recipe(val title: String, val measures: List<RecipeMeasure>)

fun recipeLesson(recipe: Recipe, round: Int = 0): List<Question> {
    if (recipe.title == Dish.HAM_MACARONI.base.title) return soupLesson(recipe, round)
    require(recipe.measures.size >= 3)
    val dish = WorldDish.entries.firstOrNull { it.recipe.title == recipe.title }
    return Skill.scaling.mapIndexed { i, skill ->
        if (i == 2 && dish != null) {
            return@mapIndexed dish.problem.question(Skill.APPLY, recipe.title, round + i)
        }
        val item = recipe.measures[(i + round) % recipe.measures.size]
        val base = item.amount
        val slot = (i + round + 1) % 3
        val result = base.scale(skill.to, skill.from)
        val target = listOf("two batches", "half a batch", "one and a half batches")[i]
        val distractors = listOf(base, base.scale(2, 1), base.scale(1, 2), base.scale(3, 2)).map(item::label)
        val factor = Amount.of(skill.to, skill.from).label()
        Question(skill, recipe.title,
            "One batch uses ${item.label(base)} of ${item.ingredient}. How much would you use for $target?",
            choices(item.label(result), distractors, slot), slot,
            "Multiply the amount for one batch by $factor. ${base.label()} × $factor = ${item.label(result)}.",
            listOf("Add the amount for one batch twice.", "Divide the amount for one batch by two.",
                "Add one full batch and half of the same batch.")[i])
    }
}

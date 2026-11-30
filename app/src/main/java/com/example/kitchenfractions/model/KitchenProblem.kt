package com.example.kitchenfractions.model

sealed interface KitchenProblem {
    fun question(skill: Skill, dish: String, round: Int): Question
}

/** The first authored answer is correct. Its displayed position changes between attempts. */
data class ChoiceProblem(
    val prompt: String,
    val answers: List<String>,
    val hint: String,
    val explanation: String
) : KitchenProblem {
    override fun question(skill: Skill, dish: String, round: Int): Question {
        val shift = round % answers.size
        val options = answers.drop(shift) + answers.take(shift)
        return Question(skill, dish, prompt, options, options.indexOf(answers.first()), explanation, hint)
    }
}

data class QuantityProblem(
    val prompt: String,
    val target: Int,
    val unit: String,
    val hint: String,
    val explanation: String,
    val jugSize: Int? = null
) : KitchenProblem {
    override fun question(skill: Skill, dish: String, round: Int) =
        Question(skill, dish, prompt, emptyList(), target, explanation, hint, answerUnit = unit, scoopSize = jugSize)
}

private val beginnerProblems = listOf(
    ChoiceProblem(
        "You need ½ cup of rice. How many level ¼-cup measures will fill it?",
        listOf("2 measures", "1 measure", "4 measures"),
        "Count up from zero in quarter-cups.",
        "¼ cup + ¼ cup = ½ cup. Fill the quarter-cup measure twice."
    ),
    ChoiceProblem(
        "Your tablespoon holds 15 mL. How many 5 mL teaspoons will fill it?",
        listOf("3 teaspoons", "2 teaspoons", "5 teaspoons"),
        "Count in steps of 5 mL until you reach 15 mL.",
        "5 + 5 + 5 = 15 mL. Three level teaspoons fill the tablespoon."
    ),
    ChoiceProblem(
        "Two servings use 80 g of cheese. How much cheese do you need for one serving?",
        listOf("40 g", "20 g", "160 g"),
        "One serving is half the original batch.",
        "80 ÷ 2 = 40. Weigh 40 g of cheese for one serving."
    )
)

internal fun beginnerQuestions(round: Int) = beginnerProblems.mapIndexed { index, problem ->
    problem.question(Skill.BASICS, "Kitchen basics", round + index)
}

package com.example.kitchenfractions.model

/** Targets are taken from the same one-batch quantities shown in Learning. */
internal fun soupLesson(recipe: Recipe, round: Int): List<Question> {
    val pasta = recipe.measures.first { it.ingredient == "dry elbow macaroni" }
    val stock = recipe.measures.first { it.ingredient == "chicken stock" }
    val scaleFood = if (round % 2 == 0) pasta else recipe.measures.first { it.ingredient == "cooked ham" }
    val half = scaleFood.amount.scale(1, 2)
    val target = stock.amount.scale(3, 2)
    val scoop = stock.amount.scale(1, 2)
    val onHand = if (round % 2 == 0) 600 else 550
    val shortfall = target.top - onHand
    return listOf(
        Question(Skill.HALVE, recipe.title,
            "One batch uses ${scaleFood.label()} of ${scaleFood.ingredient}. How many grams do you need for half a batch?",
            emptyList(), half.top, "${scaleFood.amount.label()} ÷ 2 = ${scaleFood.label(half)}.",
            "Split the one-batch weight into two equal parts.", answerUnit = scaleFood.unit),
        Question(Skill.SCALE, recipe.title,
            "One batch uses ${stock.label()} of stock. Measure enough for 1½ batches using the ${stock.label(scoop)} jug.",
            emptyList(), target.top, "${stock.amount.label()} + ${scoop.label()} = ${stock.label(target)}. Three jugfuls give that amount.",
            "Make one full batch first, then add half of that amount.", answerUnit = stock.unit, scoopSize = scoop.top),
        Question(Skill.SCALE, recipe.title,
            "You have $onHand mL of stock. One batch uses ${stock.label()}. How many more millilitres do you need for 1½ batches?",
            emptyList(), shortfall, "The recipe needs ${stock.label(target)}. Subtract the $onHand mL you already have to get $shortfall mL.",
            "Work out the total for 1½ batches, then subtract what is already in the jug.", answerUnit = stock.unit)
    )
}


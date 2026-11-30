package com.example.kitchenfractions.model

data class CookingGuide(
    val cuisine: String,
    val description: String,
    val baseYield: String,
    val source: String,
    val url: String,
    val steps: List<String>,
    val extras: List<RecipeMeasure> = emptyList(),
    val notes: String,
    val measuringTip: String? = null
)

val Dish.guide: CookingGuide get() = when (this) {
    Dish.HAM_MACARONI -> CookingGuide("Hong Kong", "火腿通粉 · Hong Kong café breakfast",
        "One batch serves 2–3 · Prep 10 min · Cook 25 min", "Christine Ho · Christine’s Recipes",
        "https://en.christinesrecipes.com/2011/01/macaroni-soup-with-ham-hong-kong-style.html",
        listOf(
            "Weigh the macaroni while dry. Dice the cooked ham into small pieces.",
            "Boil the pasta in a separate pot following its packet timing. Drain the pasta.",
            "Place the peas and sweetcorn in a bowl. Cover with boiling water for 3 minutes, then drain. If using frozen vegetables, follow any cooking directions on the bag.",
            "Bring the measured stock and broth water to a boil in a deep pot. Add the macaroni, ham, peas and corn. Once the soup comes back to a boil and everything is hot, taste and serve."
        ),
        notes = "Use extra water to cook the pasta and vegetables, then discard it. Salt, pepper and sesame oil are optional seasonings.",
        measuringTip = "Use a scale for the dry pasta, cooked ham and vegetables. Use a measuring jug for both broth liquids."
    )
    Dish.PIZZA -> CookingGuide("Italian", "Margherita · Tomato and mozzarella", "One batch makes one pizza",
        "TheMealDB · Pizza Express Margherita", "https://www.themealdb.com/meal/53014",
        listOf("Heat the oven to 230°C. Stir the sugar and fresh yeast into the lukewarm water. Rest for 10–15 minutes until foamy.",
            "Combine the flour and salt. Work in the yeast mixture and a drizzle of olive oil. Knead on a lightly floured surface for about 10 minutes until smooth.",
            "Stretch the dough onto a lightly oiled tray. Add passata and mozzarella, then season with oregano and black pepper.",
            "Bake for 10–12 minutes until the crust and cheese begin to brown. Finish with basil."),
        listOf(ingredient("lukewarm water",150,"mL"), ingredient("sugar",1,"tsp"), ingredient("fresh yeast",15,"g"), ingredient("passata",80,"g")),
        "Have a little olive oil and extra flour ready for shaping the dough. Oregano, black pepper and basil are optional toppings.")
    Dish.CONGEE -> CookingGuide("Chinese", "Rice porridge · Chicken and ginger", "One batch makes a pot of congee",
        "TheMealDB · Chicken Congee", "https://www.themealdb.com/meal/52956",
        listOf("Thinly slice the chicken. Mix with ginger juice and a pinch each of salt and white pepper.",
            "Rinse and drain the dry rice. Put it in a large pot with the measured water. Bring to a boil, then reduce to a gentle simmer.",
            "Cook for 20–25 minutes, stirring occasionally, until the rice is soft and the porridge thickens. Add a splash of water if needed.",
            "Stir in the sliced chicken and fresh ginger. Simmer, stirring to separate the pieces, until the thickest piece of chicken reaches 74°C on a food thermometer. Add the spring onion and coriander to serve."),
        listOf(ingredient("boneless chicken",225,"g"),ingredient("ginger juice",1,"tsp"),ingredient("sliced spring onion",1,"tbsp")),
        "Salt, white pepper and chopped coriander are optional. Use the same measuring cup for dry rice and water.")
    Dish.BROWNIES -> CookingGuide("American", "Chocolate tray bake · Raspberries", "One batch fills a 20 × 30 cm tin",
        "TheMealDB · Chocolate Raspberry Brownies", "https://www.themealdb.com/meal/52860",
        listOf("Line a 20 × 30 cm tin. Heat the oven to 180°C conventional or 160°C fan.",
            "Break up both chocolates. Warm them gently with the butter and sugar, stirring until melted. Take off the heat and let the mixture cool a little.",
            "Beat in the eggs one at a time. Fold in flour and cocoa, then half the raspberries. Pour into the tin and add the remaining berries on top.",
            "Bake for 30–35 minutes until the edges are set and the centre is just firm. Cool completely in the tin before cutting."),
        listOf(ingredient("dark chocolate",200,"g"),ingredient("milk chocolate",100,"g"),ingredient("light brown sugar",400,"g"),ingredient("large eggs",4,"eggs"),ingredient("plain flour",140,"g")),
        "For larger batches, divide the batter between tins so it stays the same depth.")
    Dish.PANCAKES -> CookingGuide("British", "Thin pancakes · Frying pan", "One batch of thin pancakes · Yield varies with pan size",
        "TheMealDB · Pancakes", "https://www.themealdb.com/meal/52854",
        listOf("Whisk the measured flour, eggs, milk and sunflower oil in a bowl until the batter is smooth.",
            "If time allows, rest the batter for 30 minutes. Heat a frying pan over medium heat and wipe it with a little oil.",
            "Pour in just enough batter to coat the base as you tilt the pan. Cook for about 1 minute per side, turning when the edge lifts and the underside is golden.",
            "Repeat with the remaining batter. Serve warm with fruit or a little sugar if desired."),
        listOf(ingredient("large eggs",2,"eggs")), "Allow a little extra oil for the pan. Fruit, sugar and a pinch of salt are optional.")
    else -> requireNotNull(world).guide
}


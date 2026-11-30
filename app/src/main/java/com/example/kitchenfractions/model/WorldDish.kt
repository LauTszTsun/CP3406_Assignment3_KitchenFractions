package com.example.kitchenfractions.model

/** Offline recipes and practice activities that use their ingredient measurements. */
enum class WorldDish(val recipe: Recipe, val guide: CookingGuide, val problem: KitchenProblem) {
    EGG_SANDWICH(
        Recipe("Hong Kong scrambled egg sandwich", listOf(
            ingredient("milk bread", 4, "slices"),
            ingredient("large eggs", 3, "eggs"),
            ingredient("whole milk", 1, "tbsp"),
            ingredient("butter", 2, "tsp"),
            ingredient("salt", 1, "tsp", 8)
        )),
        CookingGuide(
            cuisine = "Hong Kong",
            description = "港式炒蛋三文治 · Café breakfast",
            baseYield = "2 sandwiches · About 15 minutes",
            source = "Andy Liang · Food Network Kitchen",
            url = "https://www.foodnetwork.com/recipes/food-network-kitchen/hong-kong-style-egg-sandwiches-13960776",
            steps = listOf(
                "Whisk the eggs, milk and salt together.",
                "Melt half the butter in a nonstick frying pan on low heat. Add the eggs and gently push the edges towards the centre until set.",
                "Spread the remaining butter over the bread. Share the egg between pairs of slices, then cut each sandwich in half."
            ),
            notes = "",
            measuringTip = "Count the slices in pairs. If a scaled batch needs part of an egg, beat one egg and divide it by weight."
        ),
        ChoiceProblem(
            "Each sandwich needs 2 slices of bread. With 7 slices, how many complete sandwiches can you make and what remains?",
            listOf("3 sandwiches and 1 slice", "3 sandwiches and 2 slices", "4 sandwiches and no slices"),
            "Make pairs until you cannot form another pair.",
            "Three pairs use 6 slices. The seventh slice remains."
        )
    ),
    MILK_TOAST(
        Recipe("Condensed milk toast", listOf(
            ingredient("thick milk bread", 2, "slices"),
            ingredient("unsalted butter", 1, "tbsp"),
            ingredient("sweetened condensed milk", 2, "tbsp")
        )),
        CookingGuide(
            cuisine = "Hong Kong",
            description = "奶油多士 · Café toast",
            baseYield = "2 thick slices · About 8 minutes",
            source = "Lucas Sin · VICE",
            url = "https://www.vice.com/en/article/cha-chaan-teng-hong-kong-style-breakfast-recipe/",
            steps = listOf(
                "Measure the butter and melt it over medium heat in a wide frying pan.",
                "Put the bread in the butter and turn once. Toast for about 2–3 minutes in total, until both sides are golden.",
                "Transfer to a plate, divide the condensed milk evenly among the slices and serve warm."
            ),
            notes = "",
            measuringTip = "One level tablespoon holds 3 teaspoons. Half a tablespoon is 1½ teaspoons."
        ),
        ChoiceProblem(
            "One tablespoon of butter is shared between two slices. How many teaspoons is each slice’s share?",
            listOf("1½ tsp", "½ tsp", "3 tsp"),
            "Convert the tablespoon into teaspoons before splitting it.",
            "1 tablespoon = 3 teaspoons. Half of 3 is 1½ teaspoons."
        )
    ),
    MANGO_PUDDING(
        Recipe("Mango pudding", listOf(
            ingredient("ripe mango purée", 250, "mL"),
            ingredient("evaporated milk", 125, "mL"),
            ingredient("water", 125, "mL"),
            ingredient("caster sugar", 30, "g"),
            ingredient("powdered gelatin", 7, "g")
        )),
        CookingGuide(
            cuisine = "Hong Kong",
            description = "芒果布甸 · Chilled dessert",
            baseYield = "4 small cups · 15 minutes plus at least 4 hours to chill",
            source = "The Woks of Life",
            url = "https://thewoksoflife.com/mango-pudding/",
            steps = listOf(
                "Peel and blend the mango flesh, then measure the purée. Set out four small cups per full batch.",
                "Sprinkle the gelatin over half the cold water. Leave for 5 minutes to soften.",
                "Warm the remaining water with the sugar until dissolved. Remove from the heat, add the softened gelatin and stir until dissolved.",
                "Whisk in the milk and purée. Divide evenly among the cups and refrigerate for at least 4 hours, until set."
            ),
            notes = "",
            measuringTip = "To count full moulds, divide the measured volume of mixture by the capacity of one mould."
        ),
        QuantityProblem(
            "You have measured 750 mL of pudding mixture for a party. How many 125 mL moulds can you fill?",
            6, "moulds",
            "Two moulds hold 250 mL. Count in pairs.",
            "6 × 125 mL = 750 mL."
        )
    ),
    TOMATO_EGG(
        Recipe("Tomato and egg stir-fry", listOf(
            ingredient("ripe tomatoes", 300, "g"),
            ingredient("large eggs", 3, "eggs"),
            ingredient("neutral oil", 2, "tsp"),
            ingredient("water", 2, "tbsp"),
            ingredient("sugar", 1, "tsp", 2),
            ingredient("salt", 1, "tsp", 4)
        )),
        CookingGuide(
            cuisine = "Chinese",
            description = "番茄炒蛋 · One-pan meal",
            baseYield = "2 servings · About 15 minutes",
            source = "The Woks of Life",
            url = "https://thewoksoflife.com/stir-fried-tomato-and-egg/",
            steps = listOf(
                "Cut the tomatoes into wedges. Beat the eggs with half the salt.",
                "Warm half the oil in a frying pan. Scramble the eggs until set, then transfer them to a plate.",
                "Cook the tomatoes in the remaining oil with the water, sugar and remaining salt for 3–5 minutes until juicy.",
                "Return the eggs to the pan and fold them through the tomatoes. Serve once warmed through."
            ),
            notes = "",
            measuringTip = "Weigh tomatoes before cutting. Subtract the amount already on the scale from the recipe target."
        ),
        QuantityProblem(
            "One batch uses 300 g of tomatoes. You have measured 200 g. How much more do you need?",
            100, "g",
            "Find the difference between your target and your scale reading.",
            "300 − 200 = 100 g."
        )
    ),
    STEAMED_EGG(
        Recipe("Steamed egg custard", listOf(
            ingredient("beaten egg without shell", 100, "mL"),
            ingredient("warm water", 100, "mL"),
            ingredient("warm unsalted stock", 100, "mL"),
            ingredient("soy sauce", 1, "tsp"),
            ingredient("sesame oil", 1, "tsp", 2)
        )),
        CookingGuide(
            cuisine = "Chinese",
            description = "蒸水蛋 · Savoury steamed eggs",
            baseYield = "2 bowls · About 20 minutes",
            source = "The Woks of Life",
            url = "https://thewoksoflife.com/steamed-egg/",
            steps = listOf(
                "Beat about two large eggs per original batch, then measure the beaten egg in a jug. Set a steaming rack above gently simmering water in a covered pot.",
                "Mix the egg, water and stock gently. Strain into shallow heatproof bowls and skim off foam.",
                "Cover each bowl loosely with a heatproof plate. Steam gently for 10–15 minutes until the centres are set. Deep bowls may take longer.",
                "Lift the bowls out with oven gloves. Divide the soy sauce and sesame oil over the custard."
            ),
            notes = "",
            measuringTip = "Egg, water and stock each contribute one equal part. Measure them separately in the same jug."
        ),
        QuantityProblem(
            "You have 75 mL of beaten egg. Using equal volumes of egg, water and stock, how much water and stock together?",
            150, "mL",
            "Count only the two liquid additions.",
            "75 mL water + 75 mL stock = 150 mL of added liquid."
        )
    ),
    ONIGIRI(
        Recipe("Onigiri rice balls", listOf(
            ingredient("warm cooked Japanese short-grain rice", 3, "cup", 2),
            ingredient("nori", 1, "sheet"),
            ingredient("salt", 1, "tsp", 4)
        )),
        CookingGuide(
            cuisine = "Japanese",
            description = "おにぎり · Hand-shaped rice balls",
            baseYield = "6 small balls · About 15 minutes with cooked rice",
            source = "Just One Cookbook",
            url = "https://www.justonecookbook.com/onigiri-rice-balls/",
            steps = listOf(
                "Cook the rice according to its packet. Measure it after cooking and let it cool until comfortable to handle.",
                "Cut each nori sheet into six strips. Dip clean hands in water and season the rice lightly with the measured salt.",
                "Measure ¼ cup of rice for each small ball. Press gently into a triangle or round with damp hands.",
                "Wrap each portion in a nori strip just before serving."
            ),
            notes = "",
            measuringTip = "One cup has four quarter-cups. Half a cup has two. Count the quarter-cups to find the number of balls."
        ),
        QuantityProblem(
            "You have 1½ cups of cooked rice and use ¼ cup per ball. How many balls can you shape?",
            6, "balls",
            "Count the quarter-cups in one whole cup first.",
            "The whole cup gives 4 portions and the half cup gives 2. Together they make 6."
        )
    ),
    MISO_SOUP(
        Recipe("Tofu miso soup", listOf(
            ingredient("prepared dashi stock", 600, "mL"),
            ingredient("soft tofu", 120, "g"),
            ingredient("miso paste", 2, "tbsp"),
            ingredient("sliced spring onion", 1, "tbsp")
        )),
        CookingGuide(
            cuisine = "Japanese",
            description = "豆腐の味噌汁 · Dashi and tofu",
            baseYield = "2 bowls · About 12 minutes",
            source = "Just One Cookbook",
            url = "https://www.justonecookbook.com/homemade-miso-soup/",
            steps = listOf(
                "Cut the tofu into small cubes. Bring the prepared dashi to a gentle simmer.",
                "Add the tofu, warm for 2–3 minutes, then take the pan off the heat.",
                "Loosen the miso with a ladleful of warm stock in a bowl until smooth, then stir it back into the pot.",
                "Scatter the spring onion over the soup and share the tofu and broth evenly among the bowls."
            ),
            notes = "",
            measuringTip = "To scale from two bowls to three, find the stock for one bowl first. Read the jug at eye level on a flat surface."
        ),
        QuantityProblem(
            "Two bowls use 600 mL of stock. Measure the stock for three bowls with a 150 mL jug.",
            900, "mL",
            "One bowl needs half the two-bowl amount.",
            "600 ÷ 2 = 300 mL per bowl. Three bowls use 900 mL, which is six 150 mL jugfuls.",
            jugSize = 150
        )
    ),
    CUCUMBER_SALAD(
        Recipe("Korean cucumber salad", listOf(
            ingredient("cucumber", 200, "g"),
            ingredient("soy sauce", 2, "tsp"),
            ingredient("sesame oil", 3, "tsp", 4),
            ingredient("gochugaru chilli flakes", 1, "tsp", 2),
            ingredient("sesame seeds", 1, "tsp"),
            ingredient("minced garlic", 1, "tsp", 2)
        )),
        CookingGuide(
            cuisine = "Korean",
            description = "오이무침 · Sesame cucumber side",
            baseYield = "2 side portions · About 10 minutes",
            source = "Maangchi",
            url = "https://www.maangchi.com/recipe/oi-muchim",
            steps = listOf(
                "Wash and trim the cucumber and cut it into thin rounds.",
                "Stir the soy sauce, sesame oil, chilli flakes and garlic together in a bowl.",
                "Toss the cucumber in the dressing until evenly coated. Scatter the seeds over the top and serve promptly."
            ),
            notes = "",
            measuringTip = "Fill a measuring spoon to the rim. Three level ¼-teaspoon measures make ¾ teaspoon."
        ),
        ChoiceProblem(
            "The dressing needs ¾ tsp of sesame oil. How many level ¼-teaspoon measures do you use?",
            listOf("3 measures", "2 measures", "4 measures"),
            "Count upwards in quarters until you reach three quarters.",
            "¼ + ¼ + ¼ = ¾ tsp."
        )
    ),
    KIMCHI_RICE(
        Recipe("Kimchi fried rice", listOf(
            ingredient("cooked rice", 3, "cup", 2),
            ingredient("chopped kimchi", 1, "cup", 2),
            ingredient("kimchi juice", 2, "tbsp"),
            ingredient("water", 2, "tbsp"),
            ingredient("gochujang", 1, "tsp"),
            ingredient("neutral oil", 1, "tsp"),
            ingredient("sesame oil", 1, "tsp"),
            ingredient("sesame seeds", 1, "tsp")
        )),
        CookingGuide(
            cuisine = "Korean",
            description = "김치볶음밥 · Pan-fried rice",
            baseYield = "2 small servings · About 15 minutes with cooked rice",
            source = "Maangchi",
            url = "https://www.maangchi.com/recipe/kimchi-bokkeumbap-",
            steps = listOf(
                "Measure the cooked rice. Chop the kimchi and reserve the juice.",
                "Heat the neutral oil in a frying pan and stir-fry the kimchi for about a minute. Add the rice.",
                "Stir in the juice, water and gochujang. Break up the rice and stir until steaming hot throughout.",
                "Take off the heat and stir in the sesame oil. Divide into bowls and sprinkle with sesame seeds."
            ),
            notes = "",
            measuringTip = "Read 1½ as one whole cup plus half a cup. If one cup is in the pan, only the half cup remains."
        ),
        ChoiceProblem(
            "You need 1½ cups of cooked rice and have measured 1 cup. How much more goes into the pan?",
            listOf("½ cup", "¼ cup", "1 cup"),
            "Remove the whole cup from the target.",
            "1½ − 1 = ½ cup."
        )
    ),
    BRUSCHETTA(
        Recipe("Tomato bruschetta", listOf(
            ingredient("baguette", 4, "slices"),
            ingredient("ripe tomatoes", 200, "g"),
            ingredient("olive oil", 2, "tsp"),
            ingredient("garlic", 1, "clove"),
            ingredient("fresh basil", 4, "leaves"),
            ingredient("salt", 1, "tsp", 8)
        )),
        CookingGuide(
            cuisine = "Italian",
            description = "Bruschetta al pomodoro · Tomato toast",
            baseYield = "4 small toasts · About 15 minutes",
            source = "Good Food",
            url = "https://www.bbcgoodfood.com/recipes/tomato-bruschetta",
            steps = listOf(
                "Dice the tomatoes, tear the basil and mix them with the salt and half the oil.",
                "Toast the bread on both sides until crisp. Halve the garlic clove and rub the cut side lightly over each warm slice.",
                "Drizzle with the remaining oil. Divide the tomato mixture equally among the toasts just before serving."
            ),
            notes = "",
            measuringTip = "Divide the tomato weight by the number of toasts to get the topping for one slice."
        ),
        QuantityProblem(
            "Four toasts share 200 g of tomatoes. How many extra grams are needed for two more toasts with the same topping?",
            100, "g",
            "Find the amount for one toast and count two more.",
            "200 ÷ 4 = 50 g per slice. Two extra slices need 100 g."
        )
    ),
    GARLIC_SPAGHETTI(
        Recipe("Garlic and olive oil spaghetti", listOf(
            ingredient("dry spaghetti", 160, "g"),
            ingredient("extra virgin olive oil", 2, "tbsp"),
            ingredient("garlic", 2, "cloves"),
            ingredient("chilli flakes", 1, "tsp", 4),
            ingredient("reserved pasta water", 60, "mL"),
            ingredient("chopped parsley", 1, "tbsp")
        )),
        CookingGuide(
            cuisine = "Italian",
            description = "Spaghetti aglio e olio · Garlic pasta",
            baseYield = "2 servings · About 20 minutes",
            source = "James Beard Foundation",
            url = "https://www.jamesbeard.org/recipes/spaghetti-aglio-e-olio",
            steps = listOf(
                "Boil the spaghetti following the packet timing. Before draining, measure out the required pasta water.",
                "Thinly slice the garlic and warm gently in the oil until fragrant and lightly golden. Stir in the chilli flakes.",
                "Add the drained spaghetti and carefully add the reserved water. Toss over low heat until the sauce coats the pasta.",
                "Fold in the parsley and divide between plates."
            ),
            notes = "",
            measuringTip = "Dry pasta gains water when cooked. Weigh the spaghetti before boiling so the scale matches the recipe."
        ),
        QuantityProblem(
            "Two plates use 160 g of dry spaghetti. How many 80 g portions can you measure from a 400 g packet?",
            5, "portions",
            "Count groups of 80 until you reach 400.",
            "5 × 80 g = 400 g."
        )
    ),
    GRILLED_CHEESE(
        Recipe("Grilled cheese sandwich", listOf(
            ingredient("bread", 4, "slices"),
            ingredient("grated cheddar", 80, "g"),
            ingredient("softened butter", 2, "tsp")
        )),
        CookingGuide(
            cuisine = "American",
            description = "Cheddar · Pan-toasted bread",
            baseYield = "2 sandwiches · About 12 minutes",
            source = "Martha Stewart",
            url = "https://www.marthastewart.com/341752/grilled-cheese-sandwich",
            steps = listOf(
                "Set out the bread in pairs. Butter one face of each slice.",
                "Divide the cheddar evenly between the pairs, keeping the buttered faces on the outside.",
                "Cook in a frying pan over medium-low heat for about 3–4 minutes per side, until golden and the cheese has melted.",
                "Lower the heat if the bread browns too quickly. Cut each sandwich in half to serve."
            ),
            notes = "",
            measuringTip = "Grate the cheese before weighing it. Divide the weight equally to give each sandwich the same filling."
        ),
        QuantityProblem(
            "Two sandwiches use 80 g of cheddar. You have 100 g. How much cheese remains after making both?",
            20, "g",
            "Subtract the amount used from the amount available.",
            "100 − 80 = 20 g left."
        )
    ),
    MAC_CHEESE(
        Recipe("Stovetop mac and cheese", listOf(
            ingredient("dry elbow macaroni", 150, "g"),
            ingredient("evaporated milk", 150, "g"),
            ingredient("grated cheddar", 150, "g")
        )),
        CookingGuide(
            cuisine = "American",
            description = "Macaroni · Creamy cheddar sauce",
            baseYield = "2 servings · About 18 minutes",
            source = "Serious Eats",
            url = "https://www.seriouseats.com/ingredient-stovetop-mac-and-cheese-recipe",
            steps = listOf(
                "Put the macaroni in a small saucepan. Add just enough cold water to cover it and bring to a boil.",
                "Cook for the packet time, stirring often, until tender with a little starchy water left. Add a splash of water if the pan dries out early.",
                "Add the weighed milk and bring to a gentle simmer. Reduce the heat and stir in the cheese in handfuls.",
                "Once the cheese melts into a smooth sauce, take off the heat and serve."
            ),
            notes = "",
            measuringTip = "The three main ingredients use equal weights. Weigh the milk in grams for this recipe, as you do with the pasta and cheese."
        ),
        QuantityProblem(
            "You weigh 100 g each of macaroni, cheese and evaporated milk for a smaller batch. What is their combined weight?",
            300, "g",
            "Count how many equal 100 g amounts there are.",
            "100 + 100 + 100 = 300 g."
        )
    ),
    BEANS_TOAST(
        Recipe("Beans on toast", listOf(
            ingredient("baked beans in tomato sauce", 400, "g"),
            ingredient("bread", 2, "slices"),
            ingredient("butter", 2, "tsp"),
            ingredient("smoked paprika", 1, "tsp", 4)
        )),
        CookingGuide(
            cuisine = "British",
            description = "Baked beans · Buttered toast",
            baseYield = "2 servings · About 10 minutes",
            source = "Good Food",
            url = "https://www.bbcgoodfood.com/recipes/spicy-beans-toast",
            steps = listOf(
                "Tip the beans and their sauce into a saucepan. Stir in the paprika.",
                "Warm gently for about 5–7 minutes, stirring occasionally until piping hot.",
                "Toast the bread and spread evenly with butter. Put a slice on each plate and spoon an equal share of the beans over it."
            ),
            notes = "",
            measuringTip = "The bean weight includes the sauce. Halve the total for one serving."
        ),
        QuantityProblem(
            "A 400 g tin supplies two identical toasts. For three toasts, how many extra grams do you need beyond the first tin?",
            200, "g",
            "Find one toast’s share. You need just one extra share.",
            "400 ÷ 2 = 200 g per toast. The extra toast needs another 200 g."
        )
    ),
    JACKET_POTATO(
        Recipe("Jacket potato with cheese", listOf(
            ingredient("medium baking potatoes", 2, "potatoes"),
            ingredient("grated cheddar", 60, "g"),
            ingredient("butter", 2, "tsp"),
            ingredient("olive oil", 1, "tsp")
        )),
        CookingGuide(
            cuisine = "British",
            description = "Baked potato · Cheddar topping",
            baseYield = "2 potatoes · About 65–80 minutes",
            source = "Good Food",
            url = "https://www.bbcgoodfood.com/recipes/stuffed-jacket-potatoes",
            steps = listOf(
                "Heat the oven to 200°C conventional or 180°C fan. Scrub and dry roughly equal potatoes and prick each several times with a fork.",
                "Rub with the oil and bake on a tray for 60–75 minutes until a knife slides easily into the centre.",
                "Carefully slit each top to release steam. Loosen the flesh with a fork, then share the butter and cheese evenly among the potatoes.",
                "Bake for a further 2–3 minutes until the cheese melts. Remove with oven gloves."
            ),
            notes = "",
            measuringTip = "Portion the topping separately. Three equal servings take one full two-serving batch plus half a batch."
        ),
        QuantityProblem(
            "Two potatoes share 60 g of cheddar. How much cheese do three potatoes need for the same topping each?",
            90, "g",
            "Find one potato’s share and add it to the two-potato amount.",
            "60 ÷ 2 = 30 g each. Three potatoes need 90 g."
        )
    )
}

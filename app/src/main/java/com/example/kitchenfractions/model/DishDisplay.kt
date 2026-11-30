package com.example.kitchenfractions.model

/**
 * Names used alongside English recipe titles.
 *
 * British and American recipes already use their original language (English),
 * so their cards omit a duplicate translation.
 */
val Dish.localName: String? get() = when (this) {
    Dish.HAM_MACARONI -> "火腿通粉"
    Dish.EGG_SANDWICH -> "港式炒蛋三文治"
    Dish.MILK_TOAST -> "奶油多士"
    Dish.MANGO_PUDDING -> "芒果布甸"
    Dish.CONGEE -> "鸡肉粥"
    Dish.TOMATO_EGG -> "番茄炒蛋"
    Dish.STEAMED_EGG -> "蒸水蛋"
    Dish.ONIGIRI -> "おにぎり"
    Dish.MISO_SOUP -> "豆腐の味噌汁"
    Dish.CUCUMBER_SALAD -> "오이무침"
    Dish.KIMCHI_RICE -> "김치볶음밥"
    Dish.PIZZA -> "Pizza Margherita"
    Dish.BRUSCHETTA -> "Bruschetta al pomodoro"
    Dish.GARLIC_SPAGHETTI -> "Spaghetti aglio e olio"
    Dish.BROWNIES, Dish.PANCAKES, Dish.GRILLED_CHEESE,
    Dish.MAC_CHEESE, Dish.BEANS_TOAST, Dish.JACKET_POTATO -> null
}

/** Keep compact card titles readable without altering recipe names or cache keys. */
val Dish.libraryTitle: String get() = when (this) {
    Dish.EGG_SANDWICH -> "Scrambled egg sandwich"
    Dish.GARLIC_SPAGHETTI -> "Garlic spaghetti"
    else -> base.title
}

private val minutesInYield = Regex("""(\d+(?:[–-]\d+)?)\s+minutes?""")

/** Short metadata for a card; complete yield and cooking notes stay on the recipe page. */
val Dish.libraryMeta: String get() {
    val duration = if (this == Dish.HAM_MACARONI) "35 min"
        else minutesInYield.find(guide.baseYield)?.groupValues?.get(1)?.let { "$it min" }
    val extra = if (this == Dish.MANGO_PUDDING && duration != null) "$duration + chill" else duration
    return listOfNotNull(guide.cuisine, extra).joinToString(" · ")
}

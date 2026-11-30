package com.example.kitchenfractions.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DishDisplayTest {
    @Test fun nonEnglishCuisinesHaveOriginalLanguageNames() {
        val localDishes = Dish.entries.filterNot { it.guide.cuisine in listOf("American", "British") }
        assertEquals(14, localDishes.size)
        assertTrue(localDishes.all { !it.localName.isNullOrBlank() })
        assertEquals("港式炒蛋三文治", Dish.EGG_SANDWICH.localName)
        assertEquals("豆腐の味噌汁", Dish.MISO_SOUP.localName)
        assertEquals("김치볶음밥", Dish.KIMCHI_RICE.localName)
        assertEquals("Spaghetti aglio e olio", Dish.GARLIC_SPAGHETTI.localName)
    }

    @Test fun englishNamesAreNotRepeated() {
        assertNull(Dish.BROWNIES.localName)
        assertNull(Dish.PANCAKES.localName)
        assertNull(Dish.GRILLED_CHEESE.localName)
        assertNull(Dish.MAC_CHEESE.localName)
        assertNull(Dish.BEANS_TOAST.localName)
        assertNull(Dish.JACKET_POTATO.localName)
    }

    @Test fun libraryCardsUseShortReadableNamesAndDetails() {
        assertEquals("Scrambled egg sandwich", Dish.EGG_SANDWICH.libraryTitle)
        assertEquals("Garlic spaghetti", Dish.GARLIC_SPAGHETTI.libraryTitle)
        assertEquals("Hong Kong · 15 min", Dish.EGG_SANDWICH.libraryMeta)
        assertEquals("Hong Kong · 15 min + chill", Dish.MANGO_PUDDING.libraryMeta)
        assertEquals("Japanese · 12 min", Dish.MISO_SOUP.libraryMeta)
        assertEquals("Italian", Dish.PIZZA.libraryMeta)
    }
}

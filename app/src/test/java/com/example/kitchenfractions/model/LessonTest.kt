package com.example.kitchenfractions.model

import org.junit.Assert.*
import org.junit.Test

class LessonTest {
    @Test fun originalAnswersAndOrder() {
        val qs = makeLesson(null, 0)
        assertEquals(Skill.scaling, qs.map { it.skill })
        assertEquals(listOf("1½ cups", "¾ cup", "¾ cup"), qs.map { it.options[it.correct] })
    }
    @Test fun halvesAndThirdsStayExact() {
        assertEquals(Amount.of(3,4), Amount.of(1,2).scale(3,2))
        assertEquals("1⅞", Amount.of(5,4).scale(3,2).label())
        assertEquals("6", Amount.of(12,2).label())
        assertEquals("⅓", Amount.of(2,6).label())
        assertEquals("1 1/5", Amount.of(6,5).label())
    }
    @Test fun allPracticeModesGiveThreeDifferentChoicesAndStayOnTopic() {
        for (focus in listOf<Skill?>(null) + Skill.entries) {
            for (round in 0..12) {
                val qs = makeLesson(focus, round)
                assertEquals(3, qs.size)
                assertEquals(3, qs.map { it.prompt }.distinct().size)
                for (q in qs) {
                    if (q.answerUnit == null) {
                        assertEquals(3, q.options.distinct().size)
                        assertTrue(q.correct in q.options.indices)
                    } else {
                        assertTrue(q.options.isEmpty() && q.correct > 0)
                    }
                    assertTrue(focus == null || q.skill == focus)
                }
            }
        }
    }
    @Test fun remoteChallengeUsesActualBatchMeasures() {
        val r = Recipe("Pancakes", listOf(RecipeMeasure("flour", Amount.of(80), "g"),
            RecipeMeasure("milk", Amount.of(250), "mL"), RecipeMeasure("sunflower oil", Amount.of(1), "tbsp")))
        val qs = recipeLesson(r)
        assertEquals(listOf("160 g","125 mL","1½ tbsp"), qs.map { it.options[it.correct] })
        assertTrue(qs.all { "batch" in it.prompt && it.options.distinct().size == 3 })
    }
    @Test fun allFourRecipeLessonsRotateIngredientsOnReplay() {
        for (dish in Dish.entries.filter { it.mealId != null }) {
            val rounds = (0..2).map { recipeLesson(dish.base, it) }
            assertEquals(3, rounds.map { it.first().prompt }.distinct().size)
            for (lesson in rounds) {
                assertEquals(Skill.scaling, lesson.map { it.skill })
                assertTrue(lesson.all { it.dish == dish.base.title && it.options.distinct().size == 3 })
            }
        }
    }

    @Test fun congeeScalesFromHalfACupToThreeQuarters() {
        val rice = Dish.CONGEE.base.measures.first()
        assertEquals("¾ cup", rice.label(rice.amount.scale(3, 2)))
        assertEquals("¼ cup", rice.label(rice.amount.scale(1, 2)))
        val salt = Dish.PIZZA.base.measures.last()
        assertEquals("2¼ tsp", salt.label(salt.amount.scale(3, 2)))
    }
    @Test fun soupUsesItsDisplayedMeasuresForAllThreeActivities() {
        val dish = Dish.HAM_MACARONI
        val tasks = recipeLesson(dish.base)
        assertEquals(listOf(125, 750, 150), tasks.map { it.correct })
        assertEquals(listOf("g", "mL", "mL"), tasks.map { it.answerUnit })
        assertEquals(250, tasks[1].scoopSize)
        assertEquals(3, tasks[1].correct / tasks[1].scoopSize!!)
        assertEquals(100, recipeLesson(dish.base, 1)[0].correct)
    }

    @Test fun everyNewDishHasMeasuredIngredientsAReferenceAndItsOwnAppliedProblem() {
        assertEquals(20, Dish.entries.size)
        assertEquals(20, Dish.entries.map { it.cacheId }.distinct().size)
        assertEquals(mapOf("Hong Kong" to 4, "Chinese" to 3, "Japanese" to 2, "Korean" to 2,
            "Italian" to 3, "American" to 3, "British" to 3), Dish.entries.groupingBy { it.guide.cuisine }.eachCount())
        val dishes = Dish.entries.filter { it.world != null }
        assertEquals(15, dishes.map { it.guide.url }.distinct().size)
        for (dish in dishes) {
            assertTrue(dish.guide.url.startsWith("https://"))
            assertTrue(dish.guide.steps.size >= 3 && !dish.guide.measuringTip.isNullOrBlank())
            assertTrue(dish.base.measures.all { it.amount.top > 0 && it.unit.isNotBlank() })
            for (round in 0..3) {
                val qs = recipeLesson(dish.base, round)
                assertEquals(listOf(Skill.DOUBLE, Skill.HALVE, Skill.APPLY), qs.map { it.skill })
                assertTrue(qs.all { it.hint.isNotBlank() && it.why.isNotBlank() })
                assertTrue(qs.take(2).all { it.options.distinct().size == 3 })
                val last = qs.last()
                when (val problem = dish.world!!.problem) {
                    is ChoiceProblem -> assertEquals(problem.answers.first(), last.options[last.correct])
                    is QuantityProblem -> {
                        assertEquals(problem.target, last.correct)
                        assertEquals(problem.unit, last.answerUnit)
                    }
                }
            }
        }
        val rice = recipeLesson(Dish.ONIGIRI.base).last()
        assertEquals(6, rice.correct)
        assertEquals("balls", rice.answerUnit)
        val stock = recipeLesson(Dish.MISO_SOUP.base).last()
        assertEquals(900, stock.correct)
        assertEquals(150, stock.scoopSize)
        val toast = recipeLesson(Dish.MILK_TOAST.base).last()
        assertEquals("1½ tsp", toast.options[toast.correct])
    }
}

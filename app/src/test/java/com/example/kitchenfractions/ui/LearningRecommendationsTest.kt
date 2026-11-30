package com.example.kitchenfractions.ui

import com.example.kitchenfractions.Stats
import com.example.kitchenfractions.data.SkillTotal
import com.example.kitchenfractions.model.Skill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningRecommendationsTest {
    @Test fun weakestCompletedSkillIsSuggestedFirst() {
        val stats = Stats(2, listOf(
            SkillTotal(Skill.DOUBLE.name, 1, 3),
            SkillTotal(Skill.HALVE.name, 2, 3)), emptyList())
        val advice = suggestPractice(stats)
        assertEquals(Skill.DOUBLE, advice.skill)
        assertTrue(advice.description.contains("1 of 3"))
    }

    @Test fun aNewSkillIsSuggestedAfterPerfectAnswers() {
        val stats = Stats(1, listOf(SkillTotal(Skill.BASICS.name, 3, 3)), emptyList())
        assertEquals(Skill.DOUBLE, suggestPractice(stats).skill)
    }

    @Test fun completedPerfectSkillSetLeadsToKitchenProblems() {
        val stats = Stats(5, Skill.entries.map { SkillTotal(it.name, 3, 3) }, emptyList())
        assertEquals(Skill.APPLY, suggestPractice(stats).skill)
    }
}

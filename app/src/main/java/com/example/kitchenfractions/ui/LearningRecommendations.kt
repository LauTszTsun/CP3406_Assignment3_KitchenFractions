package com.example.kitchenfractions.ui

import com.example.kitchenfractions.Stats
import com.example.kitchenfractions.model.Skill

/** A small, actionable goal based only on completed answers on this device. */
internal data class PracticeSuggestion(val skill: Skill, val title: String, val description: String)

internal fun suggestPractice(stats: Stats): PracticeSuggestion {
    val practised = Skill.entries.mapNotNull { skill ->
        stats.skills.firstOrNull { it.skill == skill.name && it.attempts > 0 }
            ?.let { skill to it }
    }
    val toReview = practised.filter { (_, total) -> total.correct < total.attempts }
        .minByOrNull { (_, total) -> total.correct.toDouble() / total.attempts }
    if (toReview != null) {
        val (skill, total) = toReview
        return PracticeSuggestion(skill, "Let's revisit ${skill.title.lowercase()}",
            "You answered ${total.correct} of ${total.attempts} correctly in this skill. Try another short round to build confidence.")
    }

    val learningOrder = listOf(Skill.BASICS, Skill.DOUBLE, Skill.HALVE, Skill.SCALE, Skill.APPLY)
    val newSkill = learningOrder.firstOrNull { target -> practised.none { it.first == target } }
    if (newSkill != null) {
        return PracticeSuggestion(newSkill, "Explore ${newSkill.title.lowercase()}",
            "You haven't completed questions in this skill yet. Give three new questions a try.")
    }

    return PracticeSuggestion(Skill.APPLY, "Ready for a kitchen challenge?",
        "You've answered every skill correctly so far. Keep growing with real kitchen problems.")
}

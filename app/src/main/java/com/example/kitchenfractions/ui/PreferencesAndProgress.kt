package com.example.kitchenfractions.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kitchenfractions.Stats
import com.example.kitchenfractions.data.Preferences
import com.example.kitchenfractions.model.Skill
import java.text.DateFormat
import java.util.Date

private val Forest = Color(0xFF103C2B)
private val Sage = Color(0xFFDCE8C9)
private val Gold = Color(0xFFE5B763)
private val Paper = Color(0xFFFFFDF7)

/** Same full-width header and cream canvas as the recipe library. */
@Composable
private fun LearningPage(title: String, eyebrow: String, subtitle: String, settingsIcon: Boolean,
                         content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth()
            .verticalScroll(rememberScrollState())) {
            Column(Modifier.fillMaxWidth().background(Forest)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 17.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(eyebrow, style = MaterialTheme.typography.labelSmall,
                            color = Gold, fontWeight = FontWeight.Bold)
                        Text(title, Modifier.semantics { heading() }, maxLines = 1,
                            fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                            fontSize = 31.sp, color = Color(0xFFFFF1D9))
                        Text(subtitle, style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE1EDE5))
                    }
                    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF285844)) {
                        Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                            if (settingsIcon) {
                                Icon(Icons.Default.Settings, contentDescription = null,
                                    modifier = Modifier.size(39.dp), tint = Gold)
                            } else ProgressBars()
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(Gold))
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
        }
    }
}

@Composable
private fun ProgressBars() {
    Canvas(Modifier.size(38.dp)) {
        listOf(.38f, .64f, .88f).forEachIndexed { index, height ->
            drawRect(Gold, topLeft = Offset(size.width * (.08f + index * .33f),
                size.height * (1f - height)),
                size = Size(size.width * .22f, size.height * height))
        }
    }
}

private fun focusDescription(skill: Skill?): String = when (skill) {
    null -> "A mix of different fraction skills"
    Skill.DOUBLE -> "Make twice the original recipe"
    Skill.HALVE -> "Divide ingredient quantities by two"
    Skill.SCALE -> "Change two servings into three"
    Skill.BASICS -> "Understand cups, spoons and fractions"
    Skill.APPLY -> "Solve practical kitchen questions"
}

@Composable
fun Settings(prefs: Preferences, focus: (Skill?) -> Unit, hints: (Boolean) -> Unit) {
    LearningPage("Settings", "YOUR LEARNING", "Make each lesson yours", settingsIcon = true) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = Sage) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Choose your learning style", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = Forest)
                Text("Focus on one skill or try a mixture. You can change this anytime.",
                    style = MaterialTheme.typography.bodyMedium, color = Color(0xFF355142))
            }
        }
        Section("Practice focus")
        Panel {
            Text("Choose the skill for your next regular lesson.",
                style = MaterialTheme.typography.bodyMedium)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf<Skill?>(null) + Skill.entries).forEach { skill ->
                    val selected = prefs.focus == (skill?.name ?: "MIXED")
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp),
                        color = if (selected) Sage else Paper,
                        border = BorderStroke(1.dp, if (selected) Pine else Color(0xFFD9D8CA))) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp)
                            .selectable(selected = selected, role = Role.RadioButton,
                                onClick = { focus(skill) })
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected, onClick = null)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(skill?.title ?: "Mixed practice",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Forest, fontWeight =
                                        if (selected) FontWeight.Bold else FontWeight.Medium)
                                Text(focusDescription(skill),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF526057))
                            }
                        }
                    }
                }
            }
        }
        Section("Help while answering")
        Panel {
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp)
                .toggleable(value = prefs.hints, role = Role.Switch, onValueChange = hints),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Show hint button", style = MaterialTheme.typography.titleMedium,
                        color = Forest, fontWeight = FontWeight.Bold)
                    Text("Read a clue before answering.",
                        style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = prefs.hints, onCheckedChange = null)
            }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
            color = Color(0xFFF1EBDD)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Your data stays yours", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = Forest)
                Text("Your answers and settings stay on this device. Refreshing ingredients contacts TheMealDB. Original recipe links open in your browser.",
                    style = MaterialTheme.typography.bodySmall, color = Color(0xFF51594F))
            }
        }
    }
}

@Composable
private fun ProgressTile(label: String, value: String, colour: Color, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(18.dp), color = colour) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold, color = Color(0xFF41604F))
            Text(value, style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Forest)
        }
    }
}

@Composable
fun Progress(stats: Stats, practise: () -> Unit, practiseSkill: (Skill) -> Unit) {
    LearningPage("Your progress", "YOUR JOURNEY", "Every lesson counts", settingsIcon = false) {
        if (stats.count == 0) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                color = Sage) {
                Column(Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Your first lesson starts here",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, color = Forest)
                    Text("Finish all three questions and tap See result to record your score here.",
                        style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = practise, modifier = Modifier.fillMaxWidth()) {
                        Text("Go to practice")
                    }
                }
            }
            Panel {
                Section("How progress works")
                Text("1. Choose a beginner, skills or recipe activity.")
                Text("2. Answer all three questions and read the explanations.")
                Text("3. Tap See result to save the lesson here.")
            }
        } else {
            val total = stats.skills.sumOf { it.attempts }
            val correct = stats.skills.sumOf { it.correct }
            val accuracy = if (total == 0) 0 else correct * 100 / total
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProgressTile("COMPLETED LESSONS", stats.count.toString(), Sage,
                    modifier = Modifier.weight(1f))
                ProgressTile("ACCURACY", "$accuracy%", Color(0xFFF3E4CC),
                    modifier = Modifier.weight(1f))
            }
            Text("$correct of $total answers correct",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF526057))
            val suggestion = suggestPractice(stats)
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(19.dp),
                color = Color(0xFFF8E6D5),
                border = BorderStroke(1.dp, Color(0xFFE5C5B2))) {
                Column(Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR NEXT STEP", style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8D513C), fontWeight = FontWeight.Bold)
                    Text(suggestion.title, style = MaterialTheme.typography.titleLarge,
                        color = Forest, fontWeight = FontWeight.Bold)
                    Text(suggestion.description, style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF514E46))
                    Button(onClick = { practiseSkill(suggestion.skill) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF39765D))) {
                        Text("Start this practice")
                    }
                }
            }
            Section("By skill")
            Panel {
                Skill.entries.forEachIndexed { index, skill ->
                    if (index > 0) HorizontalDivider()
                    val row = stats.skills.find { it.skill == skill.name }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(skill.title, Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold, color = Forest)
                        if (row != null && row.attempts > 0) {
                            Text(row.correct.toString() + "/" + row.attempts,
                                color = Pine, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (row == null || row.attempts == 0) {
                        Text("No completed practice yet",
                            style = MaterialTheme.typography.bodySmall)
                    } else {
                        LinearProgressIndicator(
                            progress = { row.correct.toFloat() / row.attempts },
                            modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            Section("Recent lessons")
            Panel {
                stats.recent.forEachIndexed { index, lesson ->
                    if (index > 0) HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(lesson.name, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold, color = Forest)
                            val date = DateFormat.getDateTimeInstance(
                                DateFormat.SHORT, DateFormat.SHORT)
                            Text(date.format(Date(lesson.completedAt)),
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = Sage) {
                            Text(lesson.correct.toString() + " / " + lesson.total + " correct",
                                Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelMedium, color = Forest)
                        }
                    }
                }
            }
            OutlinedButton(onClick = practise, modifier = Modifier.fillMaxWidth()) {
                Text("Practise again")
            }
        }
    }
}

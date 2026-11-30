package com.example.kitchenfractions.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kitchenfractions.Stats
import com.example.kitchenfractions.data.Preferences
import com.example.kitchenfractions.model.Skill
import java.text.DateFormat
import java.util.Date

@Composable
fun Settings(prefs: Preferences, focus: (Skill?) -> Unit, hints: (Boolean) -> Unit) {
    Page {
        PageTitle("Settings")
        Panel {
            Section("Practice focus")
            Text("Choose the skill for your next regular lesson.")
            Column(Modifier.selectableGroup()) {
                (listOf<Skill?>(null) + Skill.entries).forEach { skill ->
                    val selected = prefs.focus == (skill?.name ?: "MIXED")
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                        selected = selected, role = Role.RadioButton, onClick = { focus(skill) }),
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(skill?.title ?: "Mixed practice")
                    }
                }
            }
        }
        Panel {
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).toggleable(value = prefs.hints,
                role = Role.Switch, onValueChange = hints), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Show hint button", style = MaterialTheme.typography.titleMedium)
                    Text("Read a clue before answering.")
                }
                Switch(checked = prefs.hints, onCheckedChange = null)
            }
        }
        Text("Your answers and settings stay on this device. Refreshing ingredients contacts TheMealDB. Original recipe links open in your browser.",
            style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun Progress(stats: Stats, practise: () -> Unit) {
    Page {
        PageTitle("Your progress")
        if (stats.count == 0) {
            Panel {
                Text("Your first lesson starts here", style = MaterialTheme.typography.titleLarge)
                Text("Finish all three questions and tap See result to record your score here.")
                Button(onClick = practise) { Text("Go to practice") }
            }
        } else {
            val total = stats.skills.sumOf { it.attempts }
            val correct = stats.skills.sumOf { it.correct }
            Panel {
                Text("Completed lessons", style = MaterialTheme.typography.titleMedium)
                Text(stats.count.toString(), color = Pine, style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold)
                Text("$correct of $total answers correct")
            }
            Section("By skill")
            Panel {
                Skill.entries.forEach { skill ->
                    val row = stats.skills.find { it.skill == skill.name }
                    Text(skill.title, style = MaterialTheme.typography.titleMedium)
                    if (row == null) Text("No completed practice yet")
                    else {
                        Text("${row.correct} of ${row.attempts} correct")
                        LinearProgressIndicator(progress = { row.correct.toFloat() / row.attempts }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            Section("Recent lessons")
            Panel {
                stats.recent.forEachIndexed { index, lesson ->
                    if (index > 0) HorizontalDivider()
                    Text(lesson.name, style = MaterialTheme.typography.titleMedium)
                    val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    Text("${lesson.correct} / ${lesson.total} correct · ${date.format(Date(lesson.completedAt))}")
                }
            }
        }
    }
}

package com.example.kitchenfractions.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.kitchenfractions.data.LessonWithQuestions
import com.example.kitchenfractions.data.QuestionRow
import com.example.kitchenfractions.model.Skill

@Composable
fun Practice(lesson: LessonWithQuestions, hints: Boolean, start: () -> Unit, answer: (Long, Int, Int) -> Unit,
             advance: (Long, Int) -> Unit, progress: () -> Unit, chooseRecipe: () -> Unit) {
    // Each question starts at the top, including on small screens and at large font scales.
    key(lesson.lesson.id, lesson.lesson.position, lesson.lesson.completedAt) {
        Page {
            if (lesson.lesson.completedAt != null) {
                PageTitle("Lesson complete")
                Panel {
                    Text("${lesson.score} of ${lesson.questions.size} correct", style = MaterialTheme.typography.headlineMedium, color = Pine)
                    Text("Your answers are saved in Progress.")
                    Button(onClick = progress) { Text("View progress") }
                    OutlinedButton(onClick = chooseRecipe) { Text("Choose another recipe") }
                    TextButton(onClick = start) { Text("Practise again") }
                }
                Section("Your answers")
                lesson.questions.sortedBy { it.position }.forEach { q ->
                    Panel {
                        Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                        Text("Your answer was ${q.answerLabel(requireNotNull(q.selected))}.")
                        Text(q.why)
                    }
                }
            } else {
                val q = lesson.current
                var hintOpen by rememberSaveable { mutableStateOf(false) }
                PageTitle(q.dish)
                val activity = when {
                    q.scoopSize != null -> "Measure it"
                    q.answerUnit != null && q.position == 2 -> "Solve a kitchen problem"
                    q.answerUnit != null -> "Scale the recipe"
                    else -> Skill.valueOf(q.skill).title
                }
                Text("Question ${q.position + 1} of ${lesson.questions.size} · $activity")
                LinearProgressIndicator(progress = { (q.position + 1f) / lesson.questions.size }, modifier = Modifier.fillMaxWidth())
                Panel {
                    Text(q.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    if (hints && q.selected == null) {
                        TextButton(onClick = { hintOpen = !hintOpen }) { Text(if (hintOpen) "Hide hint" else "Show hint") }
                        if (hintOpen) {
                            Surface(shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer) {
                                Column(Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Hint", style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold)
                                    Text(q.hint)
                                }
                            }
                        }
                    }
                }
                if (q.answerUnit != null) {
                    if (q.selected == null) QuantityInput(q) { answer(q.lessonId, q.position, it) }
                    else Text("Your answer was ${q.answerLabel(q.selected)}.")
                } else q.options().forEachIndexed { i, option ->
                    if (q.selected == null) {
                        OutlinedButton(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            onClick = { answer(q.lessonId, q.position, i) }) { Text(option) }
                    } else {
                        val suffix = when {
                            i == q.correct && i == q.selected -> " · Your answer, correct"
                            i == q.correct -> " · Correct answer"
                            i == q.selected -> " · Your answer"
                            else -> ""
                        }
                        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                            color = if (i == q.correct) MaterialTheme.colorScheme.primaryContainer else Cream,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Text(option + suffix, Modifier.padding(14.dp))
                        }
                    }
                }
                if (q.selected != null) {
                    Surface(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                        shape = RoundedCornerShape(16.dp),
                        color = if (q.correct == q.selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(if (q.correct == q.selected) "Correct!" else "Let's work it out",
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Why this works", style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold)
                            Text(q.why)
                            if (q.correct != q.selected) {
                                Text("Review the explanation before the next question.",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Button(onClick = { advance(q.lessonId, q.position) }) {
                        Text(if (q.position == lesson.questions.lastIndex) "See result" else "Next question")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuantityInput(q: QuestionRow, submit: (Int) -> Unit) {
    var typed by rememberSaveable { mutableStateOf("") }
    var fills by rememberSaveable { mutableIntStateOf(0) }
    val scoop = q.scoopSize
    if (scoop == null) {
        OutlinedTextField(value = typed, onValueChange = { raw ->
            if (raw.length <= 7 && raw.all { it in '0'..'9' }) typed = raw
        }, singleLine = true, label = { Text("Amount (${q.answerUnit})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth())
        Button(onClick = { typed.toIntOrNull()?.let(submit) }, enabled = typed.isNotEmpty()) { Text("Check answer") }
    } else {
        val amount = fills * scoop
        Panel {
            Text("In the pot", style = MaterialTheme.typography.titleMedium)
            Text(q.answerLabel(amount), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.headlineMedium, color = Pine)
            Text(if (fills == 1) "1 jugful" else "$fills jugfuls")
            Button(onClick = { fills++ }, enabled = fills < Int.MAX_VALUE / scoop) { Text("Pour ${q.answerLabel(scoop)}") }
            TextButton(onClick = { fills-- }, enabled = fills > 0) { Text("Undo last pour") }
        }
        Button(onClick = { submit(amount) }) { Text("Check amount") }
    }
}

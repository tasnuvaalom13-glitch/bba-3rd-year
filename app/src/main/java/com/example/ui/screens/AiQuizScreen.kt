package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExamDifficulty
import com.example.model.QuizFormat
import com.example.ui.components.SectionCard
import com.example.ui.components.SubjectPickerRow
import com.example.viewmodel.QuizSessionState

@Composable
fun AiQuizScreen(
    state: QuizSessionState,
    onUpdateConfig: (String, String, QuizFormat, ExamDifficulty, Int) -> Unit,
    onStartQuiz: () -> Unit,
    onSelectAnswer: (String, String) -> Unit,
    onSubmitQuestion: (String) -> Unit,
    onMoveIndex: (Int) -> Unit,
    onFinishQuiz: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("ইন্টারেক্টিভ AI কুইজ সিস্টেম", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "MCQ, সত্য/মিথ্যা, শূন্যস্থান, সংক্ষিপ্ত ও গাণিতিক সমস্যা — তাৎক্ষণিক বাংলা ব্যাখ্যা ও দুর্বল টপিক বিশ্লেষণসহ।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.questions.isEmpty()) {
            item {
                SectionCard(title = "কুইজ সেটআপ") {
                    SubjectPickerRow(
                        selectedCode = state.subjectCode,
                        onSelect = { subj ->
                            onUpdateConfig(subj.code, state.chapter, state.format, state.difficulty, state.count)
                        }
                    )
                    OutlinedTextField(
                        value = state.chapter,
                        onValueChange = { ch ->
                            onUpdateConfig(state.subjectCode, ch, state.format, state.difficulty, state.count)
                        },
                        label = { Text("অধ্যায় / টপিক (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("প্রশ্নের ধরন", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuizFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = fmt == state.format,
                                onClick = {
                                    onUpdateConfig(state.subjectCode, state.chapter, fmt, state.difficulty, state.count)
                                },
                                label = { Text(fmt.labelBn) }
                            )
                        }
                    }

                    Text("কঠিনতার মান ও প্রশ্ন সংখ্যা", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExamDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = diff == state.difficulty,
                                onClick = {
                                    onUpdateConfig(state.subjectCode, state.chapter, state.format, diff, state.count)
                                },
                                label = { Text(diff.labelBn) }
                            )
                        }
                        listOf(3, 5, 10).forEach { cnt ->
                            FilterChip(
                                selected = cnt == state.count,
                                onClick = {
                                    onUpdateConfig(state.subjectCode, state.chapter, state.format, state.difficulty, cnt)
                                },
                                label = { Text("$cnt টি") }
                            )
                        }
                    }

                    Button(
                        onClick = onStartQuiz,
                        enabled = !state.isGenerating,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_quiz_button")
                    ) {
                        if (state.isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("কুইজ প্রশ্ন তৈরি হচ্ছে...")
                        } else {
                            Icon(Icons.Filled.Quiz, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("কুইজ শুরু করুন")
                        }
                    }
                }
            }
        } else {
            val currentQ = state.questions.getOrNull(state.currentIndex)
            if (currentQ != null) {
                val userAns = state.userAnswers[currentQ.id].orEmpty()
                val isSubmitted = currentQ.id in state.submittedIds
                val isCorrect = userAns.trim().equals(currentQ.correctAnswer.trim(), ignoreCase = true) ||
                    (userAns.isNotBlank() && currentQ.correctAnswer.contains(userAns.trim(), ignoreCase = true) && currentQ.format != QuizFormat.MCQ)

                item {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "প্রশ্ন ${state.currentIndex + 1} / ${state.questions.size}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = currentQ.topicTag,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (state.currentIndex + 1).toFloat() / state.questions.size },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                        )
                        Text(
                            text = currentQ.questionBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (currentQ.options.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                currentQ.options.forEach { option ->
                                    val selected = userAns == option
                                    Surface(
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !isSubmitted) {
                                                onSelectAnswer(currentQ.id, option)
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            RadioButton(
                                                selected = selected,
                                                onClick = if (!isSubmitted) ({ onSelectAnswer(currentQ.id, option) }) else null
                                            )
                                            Text(option, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = userAns,
                                onValueChange = { if (!isSubmitted) onSelectAnswer(currentQ.id, it) },
                                label = { Text("আপনার উত্তর লিখুন") },
                                enabled = !isSubmitted,
                                minLines = 2,
                                maxLines = 5,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (!isSubmitted) {
                            Button(
                                onClick = { onSubmitQuestion(currentQ.id) },
                                enabled = userAns.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("উত্তর যাচাই করুন")
                            }
                        } else {
                            Surface(
                                color = if (isCorrect) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                            contentDescription = null
                                        )
                                        Text(
                                            text = if (isCorrect) "সঠিক উত্তর!" else "সঠিক উত্তর: ${currentQ.correctAnswer}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "বাংলা ব্যাখ্যা: ${currentQ.explanationBn}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { onMoveIndex(state.currentIndex - 1) },
                                enabled = state.currentIndex > 0
                            ) { Text("পূর্ববর্তী") }

                            if (state.currentIndex < state.questions.size - 1) {
                                Button(onClick = { onMoveIndex(state.currentIndex + 1) }) {
                                    Text("পরবর্তী প্রশ্ন")
                                }
                            } else if (!state.isCompleted) {
                                Button(onClick = onFinishQuiz) {
                                    Text("কুইজ সমাপ্ত ও স্কোর দেখুন")
                                }
                            }
                        }
                    }
                }
            }

            if (state.isCompleted) {
                val correct = state.questions.count { q ->
                    val ans = state.userAnswers[q.id]?.trim().orEmpty()
                    ans.equals(q.correctAnswer.trim(), ignoreCase = true) ||
                        (ans.isNotBlank() && q.correctAnswer.contains(ans, ignoreCase = true) && q.format != QuizFormat.MCQ)
                }
                val pct = ((correct * 100.0) / state.questions.size).toInt()
                val weak = state.questions.filter { q ->
                    val ans = state.userAnswers[q.id]?.trim().orEmpty()
                    !ans.equals(q.correctAnswer.trim(), ignoreCase = true)
                }.map { it.topicTag }.distinct()

                item {
                    SectionCard(title = "কুইজ ফলাফল ও দুর্বল টপিক বিশ্লেষণ") {
                        Text(
                            text = "মোট স্কোর: $correct / ${state.questions.size} ($pct%)",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (weak.isNotEmpty()) {
                            Text(
                                text = "আরও অনুশীলন প্রয়োজন: ${weak.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        } else {
                            Text("অসাধারণ! সব প্রশ্নের সঠিক উত্তর দিয়েছেন।", style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(onClick = onStartQuiz, modifier = Modifier.fillMaxWidth()) {
                            Text("নতুন কুইজ শুরু করুন")
                        }
                    }
                }
            }
        }

        if (!state.error.isNullOrBlank()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

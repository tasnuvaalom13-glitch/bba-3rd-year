package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExamDifficulty
import com.example.ui.components.FormattedAcademicText
import com.example.ui.components.SectionCard
import com.example.ui.components.SubjectPickerRow
import com.example.viewmodel.ExamPrepState

@Composable
fun ExamPrepScreen(
    state: ExamPrepState,
    onUpdateConfig: (String, String, String, ExamDifficulty, Int, Int) -> Unit,
    onGenerateExam: () -> Unit,
    onToggleReveal: (Int) -> Unit,
    onToggleSelfCorrect: (Int) -> Unit,
    onFinishExam: () -> Unit
) {
    val questionTypes = listOf(
        "Mixed (2, 5 & 10 Marks)",
        "Part-A Brief (2 Marks)",
        "Part-B Short (5 Marks)",
        "Part-C Broad (10 Marks)",
        "Mathematical Practice",
        "MCQ Practice"
    )
    val timeOptions = listOf(0, 15, 30, 60)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("পরীক্ষা প্রস্তুতি কেন্দ্র (Exam Prep Center)", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "অধ্যায়ভিত্তিক বা পূর্ণাঙ্গ বিষয়ের মডেল টেস্ট, ২/৫/১০ নম্বরের প্রশ্ন ও সময়বদ্ধ পরীক্ষা অনুশীলন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "দ্রষ্টব্য: এখানে তৈরি করা প্রশ্নসমূহ শুধুমাত্র অনুশীলনের জন্য AI-প্রস্তুতকৃত; এগুলো জাতীয় বিশ্ববিদ্যালয়ের অফিশিয়াল বা নিশ্চিত প্রশ্নপত্র নয়।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        item {
            SectionCard(title = "কাস্টম মডেল টেস্ট কনফিগারেশন") {
                SubjectPickerRow(
                    selectedCode = state.subjectCode,
                    onSelect = { subj ->
                        onUpdateConfig(
                            subj.code, state.chapter, state.questionType,
                            state.difficulty, state.questionCount, state.timedMinutes
                        )
                    }
                )

                OutlinedTextField(
                    value = state.chapter,
                    onValueChange = { ch ->
                        onUpdateConfig(
                            state.subjectCode, ch, state.questionType,
                            state.difficulty, state.questionCount, state.timedMinutes
                        )
                    },
                    label = { Text("অধ্যায় (খালি রাখলে পূর্ণ বিষয় মডেল টেস্ট)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("প্রশ্নের ধরন", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    questionTypes.forEach { qt ->
                        FilterChip(
                            selected = qt == state.questionType,
                            onClick = {
                                onUpdateConfig(
                                    state.subjectCode, state.chapter, qt,
                                    state.difficulty, state.questionCount, state.timedMinutes
                                )
                            },
                            label = { Text(qt) }
                        )
                    }
                }

                Text("কঠিনতার মান ও সময়", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExamDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = diff == state.difficulty,
                            onClick = {
                                onUpdateConfig(
                                    state.subjectCode, state.chapter, state.questionType,
                                    diff, state.questionCount, state.timedMinutes
                                )
                            },
                            label = { Text(diff.labelBn) }
                        )
                    }
                    timeOptions.forEach { mins ->
                        FilterChip(
                            selected = mins == state.timedMinutes,
                            onClick = {
                                onUpdateConfig(
                                    state.subjectCode, state.chapter, state.questionType,
                                    state.difficulty, state.questionCount, mins
                                )
                            },
                            label = { Text(if (mins == 0) "সময়সীমাহীন" else "$mins মি.") }
                        )
                    }
                }

                Button(
                    onClick = onGenerateExam,
                    enabled = !state.isGenerating,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    if (state.isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("মডেল টেস্ট তৈরি হচ্ছে...")
                    } else {
                        Icon(Icons.Filled.School, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("প্র্যাকটিস টেস্ট শুরু করুন")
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

        if (state.questions.isNotEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Timer, contentDescription = null)
                            val mins = state.remainingSeconds / 60
                            val secs = state.remainingSeconds % 60
                            Text(
                                text = if (state.timedMinutes > 0) "বাকি সময়: %02d:%02d".format(mins, secs)
                                else "সময়সীমাহীন অনুশীলন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "স্ব-মূল্যায়ন: ${state.selfCorrectIds.size}/${state.questions.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            items(state.questions, key = { it.number }) { item ->
                val isRevealed = item.number in state.revealedAnswers
                val isMarkedCorrect = item.number in state.selfCorrectIds
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "প্রশ্ন ${item.number} (${item.questionType})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${item.marks} নম্বর",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(item.questionBn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onToggleReveal(item.number) }) {
                            Text(if (isRevealed) "উত্তর লুকান" else "উত্তর ও ব্যাখ্যা দেখুন")
                        }
                        OutlinedButton(onClick = { onToggleSelfCorrect(item.number) }) {
                            Icon(
                                imageVector = if (isMarkedCorrect) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isMarkedCorrect) "সঠিক হয়েছে" else "সঠিক চিহ্নিত")
                        }
                    }

                    if (isRevealed) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FormattedAcademicText(text = item.modelAnswerBn)
                                if (item.examinerTipBn.isNotBlank()) {
                                    Text(
                                        text = "💡 পরীক্ষার টিপস: ${item.examinerTipBn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                if (!state.examFinished) {
                    Button(
                        onClick = onFinishExam,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("মডেল টেস্ট জমা দিন ও স্কোর সংরক্ষণ করুন")
                    }
                } else {
                    val pct = ((state.selfCorrectIds.size * 100.0) / state.questions.size).toInt()
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✅ মডেল টেস্ট সম্পন্ন ও প্রগতিতে সংরক্ষিত! আপনার স্কোর: ${state.selfCorrectIds.size}/${state.questions.size} ($pct%)",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

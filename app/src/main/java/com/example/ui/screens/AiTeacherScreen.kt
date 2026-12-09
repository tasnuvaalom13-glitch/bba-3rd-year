package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.NuAccountingSubjects
import com.example.model.SourceMode
import com.example.model.TeacherPreset
import com.example.ui.components.AiStreamResponseCard
import com.example.ui.components.FormattedAcademicText
import com.example.ui.components.SectionCard
import com.example.ui.components.SourceModeSelector
import com.example.ui.components.SubjectPickerRow
import com.example.ui.components.copyToClipboard
import com.example.viewmodel.AiStreamState
import com.example.viewmodel.TeacherSessionState

@Composable
fun AiTeacherScreen(
    state: TeacherSessionState,
    onUpdateContext: (String, String, TeacherPreset, SourceMode) -> Unit,
    onAskQuestion: (String) -> Unit,
    onClearChat: () -> Unit,
    onSaveAnswer: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val currentSubject = NuAccountingSubjects.byCode(state.selectedSubjectCode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionCard(
                    title = "বাংলা AI প্রফেসর (${currentSubject.code} • ${currentSubject.nameBn})",
                    subtitle = "সহজ বাংলায় ইংরেজি পরিভাষাসহ বিস্তারিত ব্যাখ্যা, উদাহরণ ও তুলনামূলক আলোচনা"
                ) {
                    SubjectPickerRow(
                        selectedCode = state.selectedSubjectCode,
                        onSelect = { subj ->
                            onUpdateContext(subj.code, state.selectedChapter, state.preset, state.sourceMode)
                        }
                    )

                    OutlinedTextField(
                        value = state.selectedChapter,
                        onValueChange = { ch ->
                            onUpdateContext(state.selectedSubjectCode, ch, state.preset, state.sourceMode)
                        },
                        label = { Text("অধ্যায় / টপিক প্রেক্ষাপট (ঐচ্ছিক)") },
                        placeholder = { Text("যেমন: Capital Budgeting, Audit Evidence, Contract Act...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "শিক্ষণ পদ্ধতি (Teaching Mode)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TeacherPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = preset == state.preset,
                                onClick = {
                                    onUpdateContext(state.selectedSubjectCode, state.selectedChapter, preset, state.sourceMode)
                                },
                                label = { Text(preset.titleBn) }
                            )
                        }
                    }

                    SourceModeSelector(
                        selectedMode = state.sourceMode,
                        onSelect = { mode ->
                            onUpdateContext(state.selectedSubjectCode, state.selectedChapter, state.preset, mode)
                        }
                    )

                    if (state.history.isNotEmpty()) {
                        OutlinedButton(onClick = onClearChat) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নতুন কথোপকথন শুরু করুন")
                        }
                    }
                }
            }

            if (state.history.isEmpty() && state.streamState is AiStreamState.Idle) {
                item {
                    SectionCard(
                        title = "নমুনা প্রশ্ন (এক ক্লিকে জিজ্ঞাসা করুন)",
                        subtitle = "অথবা নিচে আপনার নিজের প্রশ্ন লিখুন"
                    ) {
                        val quickPrompts = listOf(
                            "Depreciation ও Amortization-এর মধ্যে পার্থক্য কী? বাস্তব উদাহরণসহ বোঝান।",
                            "Audit Evidence কী? নিরীক্ষায় অভ্যন্তরীণ নিয়ন্ত্রণ কেন গুরুত্বপূর্ণ?",
                            "NPV এবং IRR পদ্ধতির তুলনামূলক আলোচনা ও সাধারণ ভুলগুলো কী?",
                            "Cost Sheet-এ Prime Cost ও Works Cost কীভাবে হিসাব করা হয়?"
                        )
                        quickPrompts.forEach { prompt ->
                            Surface(
                                onClick = { onAskQuestion(prompt) },
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "→ $prompt",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(state.history) { turn ->
                if (turn.isUser) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            Text(
                                text = turn.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    SectionCard {
                        FormattedAcademicText(text = turn.text)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { copyToClipboard(context, "AI Teacher", turn.text) }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("কপি")
                            }
                            Button(onClick = {
                                onSaveAnswer(
                                    state.lastPrompt.ifBlank { currentSubject.nameEn },
                                    turn.text,
                                    (state.streamState as? AiStreamState.Success)?.citations.orEmpty()
                                )
                            }) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সংরক্ষণ")
                            }
                        }
                    }
                }
            }

            if (state.streamState is AiStreamState.Loading ||
                state.streamState is AiStreamState.Streaming ||
                state.streamState is AiStreamState.Error
            ) {
                item {
                    AiStreamResponseCard(
                        state = state.streamState,
                        sourceMode = state.sourceMode,
                        onRetry = {
                            if (state.lastPrompt.isNotBlank()) onAskQuestion(state.lastPrompt)
                        }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Bottom prompt bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("বাংলায় বা ইংরেজিতে আপনার প্রশ্ন লিখুন...") },
                maxLines = 4,
                modifier = Modifier
                    .weight(1f)
                    .testTag("teacher_question_input")
            )
            IconButton(
                onClick = {
                    val q = inputText.trim()
                    if (q.isNotEmpty()) {
                        inputText = ""
                        onAskQuestion(q)
                    }
                },
                enabled = inputText.isNotBlank() && state.streamState !is AiStreamState.Loading,
                modifier = Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                    .testTag("teacher_send_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send question",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

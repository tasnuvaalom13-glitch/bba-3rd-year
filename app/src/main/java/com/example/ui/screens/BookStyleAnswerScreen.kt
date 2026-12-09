package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AnswerMarksCategory
import com.example.model.AnswerStyle
import com.example.model.SourceMode
import com.example.ui.components.AiStreamResponseCard
import com.example.ui.components.SectionCard
import com.example.ui.components.SourceModeSelector
import com.example.ui.components.SubjectPickerRow
import com.example.viewmodel.BookStyleState

@Composable
fun BookStyleAnswerScreen(
    state: BookStyleState,
    onUpdateConfig: (String, String, AnswerMarksCategory, String, AnswerStyle, SourceMode) -> Unit,
    onExtractImage: (Uri) -> Unit,
    onGenerate: () -> Unit,
    onTransform: (String) -> Unit,
    onSaveAnswer: (String, String, String) -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onExtractImage(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "BOOK STYLE ANSWER",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "বইয়ের মতো, জাতীয় বিশ্ববিদ্যালয় পরীক্ষার মান (২/৫/১০ নম্বর) অথবা সহজ বাংলায় গোছানো উত্তর তৈরি করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SectionCard {
                SubjectPickerRow(
                    selectedCode = state.selectedSubjectCode,
                    onSelect = { subj ->
                        onUpdateConfig(
                            subj.code, state.questionInput, state.marksCategory,
                            state.customLengthHint, state.answerStyle, state.sourceMode
                        )
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("প্রশ্ন লিখুন বা প্রশ্নপত্রের ছবি দিন", style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ছবি")
                    }
                }

                if (state.isExtractingImage) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("প্রশ্নপত্র থেকে প্রশ্ন পড়া হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (!state.ocrWarning.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.ocrWarning,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = state.questionInput,
                    onValueChange = { txt ->
                        onUpdateConfig(
                            state.selectedSubjectCode, txt, state.marksCategory,
                            state.customLengthHint, state.answerStyle, state.sourceMode
                        )
                    },
                    label = { Text("প্রশ্ন (Manual or OCR Text)") },
                    placeholder = { Text("যেমন: নিরীক্ষা প্রমাণ (Audit Evidence) কী? নির্ভরযোগ্য নিরীক্ষা প্রমাণের উৎসসমূহ আলোচনা কর।") },
                    minLines = 3,
                    maxLines = 7,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_style_question_input")
                )

                Text("নম্বর বিভাগ (Marks Category)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnswerMarksCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = cat == state.marksCategory,
                            onClick = {
                                onUpdateConfig(
                                    state.selectedSubjectCode, state.questionInput, cat,
                                    state.customLengthHint, state.answerStyle, state.sourceMode
                                )
                            },
                            label = { Text("${cat.labelBn} (${cat.labelEn})") }
                        )
                    }
                }

                if (state.marksCategory == AnswerMarksCategory.CUSTOM) {
                    OutlinedTextField(
                        value = state.customLengthHint,
                        onValueChange = { hint ->
                            onUpdateConfig(
                                state.selectedSubjectCode, state.questionInput, state.marksCategory,
                                hint, state.answerStyle, state.sourceMode
                            )
                        },
                        label = { Text("কাস্টম দৈর্ঘ্য নির্দেশনা (যেমন: ৪০০ শব্দ, ৫টি পয়েন্ট)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("উত্তরের ধরন (Answer Style)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnswerStyle.entries.forEach { style ->
                        FilterChip(
                            selected = style == state.answerStyle,
                            onClick = {
                                onUpdateConfig(
                                    state.selectedSubjectCode, state.questionInput, state.marksCategory,
                                    state.customLengthHint, style, state.sourceMode
                                )
                            },
                            label = { Text(style.labelBn) }
                        )
                    }
                }

                SourceModeSelector(
                    selectedMode = state.sourceMode,
                    onSelect = { mode ->
                        onUpdateConfig(
                            state.selectedSubjectCode, state.questionInput, state.marksCategory,
                            state.customLengthHint, state.answerStyle, mode
                        )
                    }
                )

                Button(
                    onClick = onGenerate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("generate_book_style_btn")
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("উত্তর তৈরি করুন (Generate Answer)")
                }
            }
        }

        item {
            AiStreamResponseCard(
                state = state.streamState,
                sourceMode = state.sourceMode,
                onRetry = onGenerate,
                onSave = { text, cites ->
                    onSaveAnswer(
                        state.questionInput.take(120).ifBlank { "Book Style Answer" },
                        text,
                        cites
                    )
                },
                extraActions = {
                    OutlinedButton(onClick = onGenerate) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("পুনরায়")
                    }
                    OutlinedButton(onClick = { onTransform("EXPLAIN") }) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ব্যাখ্যা করুন")
                    }
                    OutlinedButton(onClick = { onTransform("EASY_BANGLA") }) {
                        Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সহজ বাংলা")
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

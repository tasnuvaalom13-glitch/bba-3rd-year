package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AccountingSubject
import com.example.model.NuAccountingSubjects
import com.example.model.SavedItemType
import com.example.model.SourceMode
import com.example.model.StudyBook
import com.example.model.SubjectProgress
import com.example.ui.components.AiStreamResponseCard
import com.example.ui.components.SectionCard
import com.example.ui.components.SourceModeSelector
import com.example.viewmodel.AiStreamState

@Composable
fun SubjectsScreen(
    selectedSubjectCode: String?,
    onSelectSubject: (String?) -> Unit,
    subjectProgressList: List<SubjectProgress>,
    books: List<StudyBook>,
    lessonState: AiStreamState,
    onAddManualChapter: (String, String) -> Unit,
    onToggleChapterComplete: (String, String) -> Unit,
    onExtractSyllabus: (String, String?, Uri?) -> Unit,
    onGenerateLesson: (String, String, String, SourceMode) -> Unit,
    onSaveLesson: (String, String, String, String, String) -> Unit,
    onOpenTeacherForSubject: (String, String) -> Unit,
    onOpenQuizForSubject: (String, String) -> Unit,
    onOpenBookUploadForSubject: (String) -> Unit
) {
    if (selectedSubjectCode == null) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "জাতীয় বিশ্ববিদ্যালয় • BBA Honours 3rd Year",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "হিসাববিজ্ঞান বিভাগের ৮টি বিষয়",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "যেকোনো বিষয় নির্বাচন করে অফিশিয়াল সিলেবাস ও বই আপলোড করুন এবং অধ্যায়ভিত্তিক পাঠ শুরু করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(NuAccountingSubjects.all, key = { it.code }) { subj ->
                val prog = subjectProgressList.firstOrNull { it.subjectCode == subj.code }
                val bookCount = books.count { it.subjectCode == subj.code }
                SubjectOverviewCard(
                    subject = subj,
                    progress = prog,
                    bookCount = bookCount,
                    onClick = { onSelectSubject(subj.code) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    } else {
        BackHandler { onSelectSubject(null) }
        val subject = NuAccountingSubjects.byCode(selectedSubjectCode)
        val progress = subjectProgressList.firstOrNull { it.subjectCode == selectedSubjectCode }
        val subjectBooks = books.filter { it.subjectCode == selectedSubjectCode }

        SubjectDetailDashboard(
            subject = subject,
            progress = progress,
            subjectBooks = subjectBooks,
            lessonState = lessonState,
            onBack = { onSelectSubject(null) },
            onAddManualChapter = { ch -> onAddManualChapter(subject.code, ch) },
            onToggleChapterComplete = { ch -> onToggleChapterComplete(subject.code, ch) },
            onExtractSyllabus = { txt, uri -> onExtractSyllabus(subject.code, txt, uri) },
            onGenerateLesson = { ch, focus, mode -> onGenerateLesson(subject.code, ch, focus, mode) },
            onSaveLesson = { ch, text, cites -> onSaveLesson(subject.code, ch, "অধ্যায় পাঠ: $ch", text, cites) },
            onOpenTeacher = { ch -> onOpenTeacherForSubject(subject.code, ch) },
            onOpenQuiz = { ch -> onOpenQuizForSubject(subject.code, ch) },
            onOpenBookUpload = { onOpenBookUploadForSubject(subject.code) }
        )
    }
}

@Composable
private fun SubjectOverviewCard(
    subject: AccountingSubject,
    progress: SubjectProgress?,
    bookCount: Int,
    onClick: () -> Unit
) {
    val totalChapters = progress?.customChapters?.size ?: 0
    val completed = progress?.completedChapters?.size ?: 0
    val ratio = if (totalChapters > 0) completed.toFloat() / totalChapters else 0f

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.code}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = subject.code,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (subject.isQuantitative) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Math + Theory",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$bookCount বই",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = subject.nameEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subject.nameBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = subject.focusBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (totalChapters > 0) "$completed / $totalChapters অধ্যায় সম্পন্ন" else "সিলেবাস যোগ করা হয়নি",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${progress?.questionsSolved ?: 0} অনুশীলন",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SubjectDetailDashboard(
    subject: AccountingSubject,
    progress: SubjectProgress?,
    subjectBooks: List<StudyBook>,
    lessonState: AiStreamState,
    onBack: () -> Unit,
    onAddManualChapter: (String) -> Unit,
    onToggleChapterComplete: (String) -> Unit,
    onExtractSyllabus: (String?, Uri?) -> Unit,
    onGenerateLesson: (String, String, SourceMode) -> Unit,
    onSaveLesson: (String, String, String) -> Unit,
    onOpenTeacher: (String) -> Unit,
    onOpenQuiz: (String) -> Unit,
    onOpenBookUpload: () -> Unit
) {
    val chapters = progress?.customChapters ?: emptyList()
    val completedSet = progress?.completedChapters?.toSet() ?: emptySet()
    var selectedChapter by remember(chapters) { mutableStateOf(chapters.firstOrNull() ?: "") }
    var selectedFocus by remember { mutableStateOf("Topic Lesson & Definitions") }
    var sourceMode by remember { mutableStateOf(SourceMode.SMART) }
    var showAddChapterDialog by remember { mutableStateOf(false) }
    var showSyllabusTextDialog by remember { mutableStateOf(false) }

    val syllabusPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onExtractSyllabus(null, uri)
        }
    }

    val focusAreas = listOf(
        "Topic Lesson & Definitions",
        "Detailed Bengali Explanation",
        "Important Formulas & Formats",
        "Solved Mathematical Problems",
        "Practice Exercises",
        "Short Questions (2 & 5 Marks)",
        "Broad Questions (10 Marks)"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to subjects")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${subject.code} • ${subject.nameEn}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subject.nameBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        item {
            SectionCard(
                title = "অফিশিয়াল সিলেবাস ও অধ্যায়সমূহ",
                subtitle = "জাতীয় বিশ্ববিদ্যালয়ের অফিশিয়াল সিলেবাস অনুযায়ী অধ্যায় যুক্ত করুন অথবা সিলেবাস/সূচিপত্র আপলোড করুন। (আমরা কাল্পনিক অধ্যায় তৈরি করি না)"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { showAddChapterDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("অধ্যায় যোগ করুন")
                    }
                    OutlinedButton(onClick = {
                        syllabusPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সিলেবাস ছবি")
                    }
                    OutlinedButton(onClick = { showSyllabusTextDialog = true }) {
                        Icon(Icons.Filled.Book, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সিলেবাস পেস্ট")
                    }
                    OutlinedButton(onClick = onOpenBookUpload) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("বই/PDF (${subjectBooks.size})")
                    }
                }

                if (chapters.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "এখনো কোনো অধ্যায় যুক্ত করা হয়নি। উপরে 'অধ্যায় যোগ করুন' অথবা আপনার অফিশিয়াল সিলেবাস/বইয়ের সূচিপত্রের ছবি আপলোড করে অধ্যায় তালিকা তৈরি করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        chapters.forEach { chapter ->
                            val isDone = chapter in completedSet
                            val isSelected = chapter == selectedChapter
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedChapter = chapter }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    IconButton(onClick = { onToggleChapterComplete(chapter) }) {
                                        Icon(
                                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = "Toggle chapter completion",
                                            tint = if (isDone) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = chapter,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionCard(
                title = "অধ্যায়ভিত্তিক স্টাডি মডিউল তৈরি করুন",
                subtitle = if (selectedChapter.isNotBlank()) "নির্বাচিত অধ্যায়: $selectedChapter" else "অধ্যায় বা টপিকের নাম নিচে লিখুন"
            ) {
                OutlinedTextField(
                    value = selectedChapter,
                    onValueChange = { selectedChapter = it },
                    label = { Text("অধ্যায় / টপিক (Chapter or Topic)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    focusAreas.forEach { focus ->
                        FilterChip(
                            selected = focus == selectedFocus,
                            onClick = { selectedFocus = focus },
                            label = { Text(focus) }
                        )
                    }
                }

                SourceModeSelector(selectedMode = sourceMode, onSelect = { sourceMode = it })

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val ch = selectedChapter.ifBlank { subject.nameEn }
                            onGenerateLesson(ch, selectedFocus, sourceMode)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("পাঠ তৈরি করুন")
                    }
                    OutlinedButton(onClick = { onOpenTeacher(selectedChapter) }) {
                        Text("AI শিক্ষক")
                    }
                    OutlinedButton(onClick = { onOpenQuiz(selectedChapter) }) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        item {
            AiStreamResponseCard(
                state = lessonState,
                sourceMode = sourceMode,
                onRetry = {
                    val ch = selectedChapter.ifBlank { subject.nameEn }
                    onGenerateLesson(ch, selectedFocus, sourceMode)
                },
                onSave = { text, cites ->
                    onSaveLesson(selectedChapter.ifBlank { subject.nameEn }, text, cites)
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAddChapterDialog) {
        var newChapterText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddChapterDialog = false },
            title = { Text("নতুন অধ্যায় যোগ করুন") },
            text = {
                OutlinedTextField(
                    value = newChapterText,
                    onValueChange = { newChapterText = it },
                    label = { Text("অধ্যায়ের নাম (যেমন: Chapter 1 - Cash Flow Statement)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newChapterText.isNotBlank()) {
                        onAddManualChapter(newChapterText)
                        selectedChapter = newChapterText.trim()
                        showAddChapterDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapterDialog = false }) { Text("বাতিল") }
            }
        )
    }

    if (showSyllabusTextDialog) {
        var pasted by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSyllabusTextDialog = false },
            title = { Text("সিলেবাস টেক্সট পেস্ট করুন") },
            text = {
                OutlinedTextField(
                    value = pasted,
                    onValueChange = { pasted = it },
                    label = { Text("অফিশিয়াল সিলেবাস বা সূচিপত্র এখানে পেস্ট করুন") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (pasted.isNotBlank()) {
                        onExtractSyllabus(pasted, null)
                        showSyllabusTextDialog = false
                    }
                }) { Text("অধ্যায় শনাক্ত করুন") }
            },
            dismissButton = {
                TextButton(onClick = { showSyllabusTextDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

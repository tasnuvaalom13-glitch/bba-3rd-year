package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BookmarkedFormula
import com.example.model.NuAccountingSubjects
import com.example.model.QuizResultRecord
import com.example.model.RecentActivityRecord
import com.example.model.SavedStudyItem
import com.example.model.StudyBook
import com.example.model.SubjectProgress
import com.example.model.UserProfile
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionCard
import com.example.ui.navigation.AppSection

@Composable
fun DashboardScreen(
    profile: UserProfile?,
    subjectProgress: List<SubjectProgress>,
    books: List<StudyBook>,
    savedItems: List<SavedStudyItem>,
    quizResults: List<QuizResultRecord>,
    recentActivity: List<RecentActivityRecord>,
    bookmarkedFormulas: List<BookmarkedFormula>,
    onNavigate: (AppSection) -> Unit,
    onOpenSubject: (String) -> Unit
) {
    val totalCompletedChapters = subjectProgress.sumOf { it.completedChapters.size }
    val totalDeclaredChapters = subjectProgress.sumOf { it.customChapters.size }
    val weakChapters = quizResults.flatMap { it.weakTopics }.distinct().take(5)
    val averageScore = if (quizResults.isNotEmpty()) {
        quizResults.map { it.scorePercent }.average().toInt()
    } else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_academy),
                    contentDescription = null,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(22.dp)),
                    contentScale = ContentScale.Crop,
                    alpha = 0.22f
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "স্বাগতম, ${profile?.displayName ?: "শিক্ষার্থী"}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "NU BBA Honours 3rd Year • Accounting Department",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "দৈনিক লক্ষ্য: ${profile?.dailyGoalMinutes ?: 60} মিনিট • মোট পড়াশোনা: ${profile?.totalStudyMinutes ?: 0} মিনিট",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onNavigate(AppSection.AI_TEACHER) },
                            modifier = Modifier.testTag("dash_ai_teacher_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI শিক্ষক")
                        }
                        FilledTonalButton(
                            onClick = { onNavigate(AppSection.MATH_SOLVER) },
                            modifier = Modifier.testTag("dash_math_solver_btn")
                        ) {
                            Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ম্যাথ সলভার")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "আপলোডকৃত বই",
                    value = "${books.size}",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppSection.BOOKS_AND_NOTES) }
                )
                MetricPill(
                    label = "সম্পন্ন অধ্যায়",
                    value = if (totalDeclaredChapters > 0) "$totalCompletedChapters/$totalDeclaredChapters" else "0",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppSection.SUBJECTS) }
                )
                MetricPill(
                    label = "কুইজ গড়",
                    value = if (quizResults.isNotEmpty()) "$averageScore%" else "—",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppSection.AI_QUIZ) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "সংরক্ষিত নোট/উত্তর",
                    value = "${savedItems.size}",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppSection.BOOKS_AND_NOTES) }
                )
                MetricPill(
                    label = "বুকমার্ক সূত্র",
                    value = "${bookmarkedFormulas.size}",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppSection.FORMULA_LIBRARY) }
                )
                MetricPill(
                    label = "প্রশ্ন সমাধান",
                    value = "${profile?.totalQuestionsAsked ?: 0}",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppSection.PROGRESS) }
                )
            }
        }

        item {
            Text(
                text = "দ্রুত স্টাডি টুলস",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val shortcuts = listOf(
                    Triple(AppSection.BOOK_STYLE_ANSWER, "Book Style Answer", Icons.Filled.Description),
                    Triple(AppSection.BOOKS_AND_NOTES, "বই আপলোড (PDF)", Icons.Filled.MenuBook),
                    Triple(AppSection.FORMULA_LIBRARY, "সূত্র ভান্ডার", Icons.Filled.Functions),
                    Triple(AppSection.EXAM_PREP, "মডেল টেস্ট", Icons.Filled.School),
                    Triple(AppSection.AI_QUIZ, "AI কুইজ", Icons.Filled.Quiz)
                )
                items(shortcuts) { (section, label, icon) ->
                    QuickToolCard(label = label, icon = icon) { onNavigate(section) }
                }
            }
        }

        item {
            SectionCard(
                title = "৮টি বিষয়ের প্রগতি (NU BBA 3rd Year)",
                subtitle = "প্রতিটি বিষয়ে আপনার আপলোডকৃত সিলেবাস ও অধ্যায় সম্পন্ন হওয়ার অগ্রগতি"
            ) {
                val primaryColor = MaterialTheme.colorScheme.secondary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val barCount = NuAccountingSubjects.all.size
                    val slotW = size.width / barCount
                    val barW = (slotW * 0.55f).coerceAtMost(38f)
                    NuAccountingSubjects.all.forEachIndexed { idx, subj ->
                        val prog = subjectProgress.firstOrNull { it.subjectCode == subj.code }
                        val ratio = if (prog != null && prog.customChapters.isNotEmpty()) {
                            prog.completedChapters.size.toFloat() / prog.customChapters.size.toFloat()
                        } else if (prog != null && prog.questionsSolved > 0) {
                            (prog.questionsSolved / 20f).coerceIn(0.1f, 1f)
                        } else 0.04f

                        val left = idx * slotW + (slotW - barW) / 2f
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 8f),
                            size = Size(barW, size.height - 16f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        val fillH = (size.height - 16f) * ratio.coerceIn(0.05f, 1f)
                        drawRoundRect(
                            color = primaryColor,
                            topLeft = Offset(left, size.height - 8f - fillH),
                            size = Size(barW, fillH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NuAccountingSubjects.all.forEach { subj ->
                        val prog = subjectProgress.firstOrNull { it.subjectCode == subj.code }
                        val total = prog?.customChapters?.size ?: 0
                        val done = prog?.completedChapters?.size ?: 0
                        val fraction = if (total > 0) done.toFloat() / total else 0f
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenSubject(subj.code) }
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${subj.code} • ${subj.nameEn}",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (total > 0) "$done/$total অধ্যায়" else "${prog?.questionsSolved ?: 0} সমাধান",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        if (weakChapters.isNotEmpty()) {
            item {
                SectionCard(
                    title = "দুর্বল টপিকসমূহ (কুইজ বিশ্লেষণ থেকে)",
                    subtitle = "এই টপিকগুলো AI শিক্ষকের সাথে আবার অনুশীলন করুন"
                ) {
                    weakChapters.forEach { topic ->
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "• $topic",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionCard(
                title = "সাম্প্রতিক পড়াশোনা",
                subtitle = if (recentActivity.isEmpty()) "আপনার প্রশ্ন ও সমাধানের ইতিহাস এখানে দেখা যাবে" else null
            ) {
                if (recentActivity.isEmpty()) {
                    Text(
                        text = "এখনো কোনো প্রশ্ন বা অনুশীলন রেকর্ড নেই। AI শিক্ষক বা ম্যাথ সলভার দিয়ে শুরু করুন!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    recentActivity.take(6).forEach { act ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = act.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${act.subjectCode} • ${act.section}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickToolCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .width(132.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(8.dp).size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.NuAccountingSubjects
import com.example.model.QuizResultRecord
import com.example.model.RecentActivityRecord
import com.example.model.SubjectProgress
import com.example.model.UserProfile
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionCard

@Composable
fun ProgressScreen(
    profile: UserProfile?,
    subjectProgress: List<SubjectProgress>,
    quizResults: List<QuizResultRecord>,
    recentActivity: List<RecentActivityRecord>
) {
    val avgScore = if (quizResults.isNotEmpty()) quizResults.map { it.scorePercent }.average().toInt() else 0
    val weakTopics = quizResults.flatMap { it.weakTopics }.groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }.take(6)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("আমার পড়াশোনার অগ্রগতি (My Progress)", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "বিষয়ভিত্তিক অধ্যায় সমাপ্তি, কুইজ ফলাফল ও দুর্বল টপিকসমূহের বিশ্লেষণ।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("মোট মিনিট", "${profile?.totalStudyMinutes ?: 0}", Modifier.weight(1f))
                MetricPill("প্রশ্ন সমাধান", "${profile?.totalQuestionsAsked ?: 0}", Modifier.weight(1f))
                MetricPill("কুইজ গড়", if (quizResults.isNotEmpty()) "$avgScore%" else "—", Modifier.weight(1f))
            }
        }

        item {
            SectionCard(title = "বিষয়ভিত্তিক সমাপ্তি ও চর্চা") {
                NuAccountingSubjects.all.forEach { subj ->
                    val prog = subjectProgress.firstOrNull { it.subjectCode == subj.code }
                    val total = prog?.customChapters?.size ?: 0
                    val done = prog?.completedChapters?.size ?: 0
                    val ratio = if (total > 0) done.toFloat() / total else 0f
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${subj.code} • ${subj.shortTag}", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = if (total > 0) "$done/$total অধ্যায় • ${prog?.questionsSolved ?: 0} অনুশীলন"
                                else "${prog?.questionsSolved ?: 0} অনুশীলন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        if (weakTopics.isNotEmpty()) {
            item {
                SectionCard(title = "পুনরায় পড়ার পরামর্শ (Weak Topics)") {
                    weakTopics.forEach { (topic, count) ->
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "• $topic ($count বার ভুল হয়েছে)",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = "কুইজ ও মডেল টেস্ট ইতিহাস (${quizResults.size})") {
                if (quizResults.isEmpty()) {
                    Text(
                        text = "এখনো কোনো কুইজ বা মডেল টেস্ট সম্পন্ন হয়নি।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    quizResults.take(10).forEach { rec ->
                        val subj = NuAccountingSubjects.byCode(rec.subjectCode)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${subj.code} ${subj.shortTag} (${rec.mode})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                rec.chapter?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(
                                text = "${rec.correctCount}/${rec.questionCount} (${rec.scorePercent}%)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (recentActivity.isNotEmpty()) {
            item {
                SectionCard(title = "সাম্প্রতিক কার্যক্রম") {
                    recentActivity.take(8).forEach { act ->
                        Text(
                            text = "• [${act.subjectCode}] ${act.title}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FormulaCatalog
import com.example.math.MathCalculatorType
import com.example.model.BookmarkedFormula
import com.example.model.NuAccountingSubjects
import com.example.ui.components.SectionCard
import com.example.ui.theme.MonoMathFamily

@Composable
fun FormulaLibraryScreen(
    bookmarkedFormulas: List<BookmarkedFormula>,
    onToggleBookmark: (String, String, Boolean) -> Unit,
    onOpenCalculator: (String, MathCalculatorType) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var bookmarkedOnly by remember { mutableStateOf(false) }

    val bookmarkedSet = remember(bookmarkedFormulas) {
        bookmarkedFormulas.map { it.formulaId }.toSet()
    }

    val filtered = remember(searchQuery, selectedSubject, bookmarkedOnly, bookmarkedSet) {
        FormulaCatalog.allFormulas.filter { f ->
            val matchSubject = selectedSubject == null || f.subjectCode == selectedSubject
            val matchBookmark = !bookmarkedOnly || f.id in bookmarkedSet
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                f.nameEn.lowercase().contains(q) ||
                f.nameBn.lowercase().contains(q) ||
                f.chapter.lowercase().contains(q) ||
                f.expression.lowercase().contains(q)
            matchSubject && matchBookmark && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("সূত্র ভান্ডার (Formula Library)", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "হিসাববিজ্ঞান, ব্যয় হিসাব, ব্যবস্থাপনা হিসাব, আর্থিক ব্যবস্থাপনা, ব্যাংকিং ও নিরীক্ষার গুরুত্বপূর্ণ সূত্র ও সমাধানকৃত উদাহরণ।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                label = { Text("সূত্রের নাম, অধ্যায় বা প্রতীক দিয়ে খুঁজুন (যেমন: NPV, BEP, EOQ)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = bookmarkedOnly,
                    onClick = { bookmarkedOnly = !bookmarkedOnly },
                    leadingIcon = {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("বুকমার্ক (${bookmarkedSet.size})") }
                )
                FilterChip(
                    selected = selectedSubject == null,
                    onClick = { selectedSubject = null },
                    label = { Text("সব বিষয়") }
                )
                NuAccountingSubjects.all.forEach { subj ->
                    FilterChip(
                        selected = selectedSubject == subj.code,
                        onClick = { selectedSubject = subj.code },
                        label = { Text("${subj.code} ${subj.shortTag}") }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { formula ->
            val isBookmarked = formula.id in bookmarkedSet
            val subject = NuAccountingSubjects.byCode(formula.subjectCode)
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(formula.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(formula.nameBn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = "${subject.code} ${subject.shortTag} • ${formula.chapter}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onToggleBookmark(formula.id, formula.subjectCode, isBookmarked) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark formula",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formula.expression,
                        fontFamily = MonoMathFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Text("চলকের পরিচয়: ${formula.variablesBn}", style = MaterialTheme.typography.bodySmall)
                Text("বাংলা ব্যাখ্যা: ${formula.explanationBn}", style = MaterialTheme.typography.bodyMedium)
                Text("কখন ব্যবহার করবেন: ${formula.whenToUseBn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "উদাহরণ: ${formula.solvedExampleBn}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                formula.calculatorType?.let { calcType ->
                    OutlinedButton(onClick = { onOpenCalculator(formula.subjectCode, calcType) }) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ম্যাথ ইঞ্জিনে হিসাব করুন")
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

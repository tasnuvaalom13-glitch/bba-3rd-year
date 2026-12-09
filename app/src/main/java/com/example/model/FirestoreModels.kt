package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val dailyGoalMinutes: Long = 60L,
    val preferredSourceMode: String = SourceMode.SMART.name,
    val totalStudyMinutes: Long = 0L,
    val totalQuestionsAsked: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "displayName" to displayName.take(120).ifBlank { "Student" },
        "email" to email?.take(200),
        "photoUrl" to photoUrl?.take(500),
        "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(5L, 600L),
        "preferredSourceMode" to (SourceMode.entries.firstOrNull { it.name == preferredSourceMode } ?: SourceMode.SMART).name,
        "totalStudyMinutes" to totalStudyMinutes.coerceAtLeast(0L),
        "totalQuestionsAsked" to totalQuestionsAsked.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class SubjectProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectCode: String = "",
    val completedChapters: List<String> = emptyList(),
    val customChapters: List<String> = emptyList(),
    val studyMinutes: Long = 0L,
    val questionsSolved: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "subjectCode" to subjectCode.take(20),
        "completedChapters" to completedChapters.take(80).map { it.take(200) },
        "customChapters" to customChapters.take(80).map { it.take(200) },
        "studyMinutes" to studyMinutes.coerceAtLeast(0L),
        "questionsSolved" to questionsSolved.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StudyBook(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectCode: String = "",
    val title: String = "",
    val author: String? = null,
    val edition: String? = null,
    val chapter: String? = null,
    val docType: String = DocType.PDF.name,
    val totalPages: Long = 1L,
    val chunkCount: Long = 0L,
    val summaryBangla: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedDocType(): DocType =
        DocType.entries.firstOrNull { it.name == docType } ?: DocType.PDF

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "subjectCode" to subjectCode.take(20),
        "title" to title.take(200).ifBlank { "Untitled Book" },
        "author" to author?.take(150)?.takeIf { it.isNotBlank() },
        "edition" to edition?.take(80)?.takeIf { it.isNotBlank() },
        "chapter" to chapter?.take(200)?.takeIf { it.isNotBlank() },
        "docType" to resolvedDocType().name,
        "totalPages" to totalPages.coerceIn(1L, 2000L),
        "chunkCount" to chunkCount.coerceIn(0L, 5000L),
        "summaryBangla" to summaryBangla?.take(4000)?.takeIf { it.isNotBlank() },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class BookChunk(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookId: String = "",
    val bookTitle: String = "",
    val subjectCode: String = "",
    val chapter: String? = null,
    val pageNumber: Long = 1L,
    val chunkIndex: Long = 0L,
    val content: String = "",
    val keywords: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "bookId" to bookId.take(128),
        "bookTitle" to bookTitle.take(200).ifBlank { "Untitled Book" },
        "subjectCode" to subjectCode.take(20),
        "chapter" to chapter?.take(200)?.takeIf { it.isNotBlank() },
        "pageNumber" to pageNumber.coerceIn(1L, 2000L),
        "chunkIndex" to chunkIndex.coerceIn(0L, 10000L),
        "content" to content.take(8000).ifBlank { "-" },
        "keywords" to keywords.take(60).map { it.take(200) },
        "createdAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class SavedStudyItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = SavedItemType.NOTE.name,
    val subjectCode: String = "",
    val chapter: String? = null,
    val title: String = "",
    val question: String? = null,
    val content: String = "",
    val sourceMode: String? = null,
    val citations: String? = null,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): SavedItemType =
        SavedItemType.entries.firstOrNull { it.name == itemType } ?: SavedItemType.NOTE

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "itemType" to resolvedType().name,
        "subjectCode" to subjectCode.take(20),
        "chapter" to chapter?.take(200)?.takeIf { it.isNotBlank() },
        "title" to title.take(250).ifBlank { "Study Note" },
        "question" to question?.take(4000)?.takeIf { it.isNotBlank() },
        "content" to content.take(40000).ifBlank { "-" },
        "sourceMode" to sourceMode?.take(40)?.takeIf { it.isNotBlank() },
        "citations" to citations?.take(2000)?.takeIf { it.isNotBlank() },
        "bookmarked" to bookmarked,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class QuizResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectCode: String = "",
    val chapter: String? = null,
    val mode: String = "QUIZ",
    val questionCount: Long = 1L,
    val correctCount: Long = 0L,
    val scorePercent: Long = 0L,
    val weakTopics: List<String> = emptyList(),
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "subjectCode" to subjectCode.take(20),
        "chapter" to chapter?.take(200)?.takeIf { it.isNotBlank() },
        "mode" to (if (mode == "MODEL_TEST") "MODEL_TEST" else "QUIZ"),
        "questionCount" to questionCount.coerceIn(1L, 100L),
        "correctCount" to correctCount.coerceIn(0L, questionCount.coerceIn(1L, 100L)),
        "scorePercent" to scorePercent.coerceIn(0L, 100L),
        "weakTopics" to weakTopics.take(20).map { it.take(200) },
        "durationSeconds" to durationSeconds.coerceIn(0L, 14400L),
        "createdAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class RecentActivityRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val section: String = "",
    val subjectCode: String = "",
    val title: String = "",
    val preview: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "section" to section.take(60),
        "subjectCode" to subjectCode.take(20),
        "title" to title.take(250).ifBlank { "Study Activity" },
        "preview" to preview?.take(500)?.takeIf { it.isNotBlank() },
        "createdAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class BookmarkedFormula(
    @DocumentId val id: String = "",
    val userId: String = "",
    val formulaId: String = "",
    val subjectCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "formulaId" to formulaId.take(128),
        "subjectCode" to subjectCode.take(20),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

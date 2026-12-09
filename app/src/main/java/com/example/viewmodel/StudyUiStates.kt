package com.example.viewmodel

import com.example.ai.ChatTurn
import com.example.ai.GeneratedExamQuestion
import com.example.ai.GeneratedQuizQuestion
import com.example.ai.OcrExtractionResult
import com.example.math.MathCalculatorType
import com.example.math.MathVerificationResult
import com.example.model.AnswerMarksCategory
import com.example.model.AnswerStyle
import com.example.model.ExamDifficulty
import com.example.model.NuAccountingSubjects
import com.example.model.QuizFormat
import com.example.model.SourceMode
import com.example.model.TeacherPreset

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String, val citations: String = "") : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class TeacherSessionState(
    val selectedSubjectCode: String = NuAccountingSubjects.all.first().code,
    val selectedChapter: String = "",
    val preset: TeacherPreset = TeacherPreset.BEGINNER,
    val sourceMode: SourceMode = SourceMode.SMART,
    val history: List<ChatTurn> = emptyList(),
    val streamState: AiStreamState = AiStreamState.Idle,
    val lastPrompt: String = ""
)

data class MathSolverState(
    val selectedSubjectCode: String = "232513",
    val problemInput: String = "",
    val sourceMode: SourceMode = SourceMode.SMART,
    val ocrResult: OcrExtractionResult? = null,
    val isExtractingImage: Boolean = false,
    val ocrError: String? = null,
    val calculatorType: MathCalculatorType = MathCalculatorType.NPV_IRR,
    val kotlinResult: MathVerificationResult? = null,
    val kotlinCalcError: String? = null,
    val streamState: AiStreamState = AiStreamState.Idle
)

data class BookStyleState(
    val selectedSubjectCode: String = NuAccountingSubjects.all.first().code,
    val questionInput: String = "",
    val marksCategory: AnswerMarksCategory = AnswerMarksCategory.FIVE_MARKS,
    val customLengthHint: String = "",
    val answerStyle: AnswerStyle = AnswerStyle.UNIVERSITY_EXAM,
    val sourceMode: SourceMode = SourceMode.SMART,
    val isExtractingImage: Boolean = false,
    val ocrWarning: String? = null,
    val streamState: AiStreamState = AiStreamState.Idle
)

data class QuizSessionState(
    val subjectCode: String = "232503",
    val chapter: String = "",
    val format: QuizFormat = QuizFormat.MCQ,
    val difficulty: ExamDifficulty = ExamDifficulty.STANDARD_NU,
    val count: Int = 5,
    val isGenerating: Boolean = false,
    val error: String? = null,
    val questions: List<GeneratedQuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val userAnswers: Map<String, String> = emptyMap(),
    val submittedIds: Set<String> = emptySet(),
    val startTimeMillis: Long = 0L,
    val isCompleted: Boolean = false
)

data class ExamPrepState(
    val subjectCode: String = "232501",
    val chapter: String = "",
    val questionType: String = "Mixed (2, 5 & 10 Marks)",
    val difficulty: ExamDifficulty = ExamDifficulty.STANDARD_NU,
    val questionCount: Int = 5,
    val timedMinutes: Int = 20,
    val remainingSeconds: Int = 0,
    val timerRunning: Boolean = false,
    val isGenerating: Boolean = false,
    val error: String? = null,
    val questions: List<GeneratedExamQuestion> = emptyList(),
    val revealedAnswers: Set<Int> = emptySet(),
    val selfCorrectIds: Set<Int> = emptySet(),
    val examFinished: Boolean = false
)

data class BookUploadState(
    val isProcessing: Boolean = false,
    val progressFraction: Float = 0f,
    val statusText: String = "",
    val error: String? = null,
    val successMessage: String? = null
)

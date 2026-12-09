package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AccountingAiService
import com.example.data.BookRetrievalEngine
import com.example.data.DocumentProcessor
import com.example.data.RetrievedChunk
import com.example.data.StudyRepository
import com.example.math.AccountingMathEngine
import com.example.math.MathCalculatorType
import com.example.math.MathVerificationResult
import com.example.model.AnswerMarksCategory
import com.example.model.AnswerStyle
import com.example.model.BookChunk
import com.example.model.BookmarkedFormula
import com.example.model.DocType
import com.example.model.ExamDifficulty
import com.example.model.NuAccountingSubjects
import com.example.model.QuizFormat
import com.example.model.QuizResultRecord
import com.example.model.RecentActivityRecord
import com.example.model.SavedItemType
import com.example.model.SavedStudyItem
import com.example.model.SourceMode
import com.example.model.StudyBook
import com.example.model.SubjectProgress
import com.example.model.TeacherPreset
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "StudyViewModel"

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

class StudyViewModel(
    private val currentUserId: String,
    private val repository: StudyRepository,
    private val aiService: AccountingAiService,
    private val documentProcessor: DocumentProcessor
) : ViewModel() {

    private fun <T> Flow<T>.toDataState(label: String, defaultOnEmpty: T? = null): StateFlow<DataUiState<T>> =
        this.map<T, DataUiState<T>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(DataUiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = if (defaultOnEmpty != null) DataUiState.Success(defaultOnEmpty) else DataUiState.Loading
            )

    val userProfile: StateFlow<DataUiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toDataState("userProfile")

    val subjectProgressList: StateFlow<DataUiState<List<SubjectProgress>>> =
        repository.observeSubjectProgress(currentUserId).toDataState("subjectProgress", emptyList())

    val booksState: StateFlow<DataUiState<List<StudyBook>>> =
        repository.observeBooks(currentUserId).toDataState("books", emptyList())

    val bookChunksState: StateFlow<DataUiState<List<BookChunk>>> =
        repository.observeBookChunks(currentUserId).toDataState("bookChunks", emptyList())

    val savedItemsState: StateFlow<DataUiState<List<SavedStudyItem>>> =
        repository.observeSavedItems(currentUserId).toDataState("savedItems", emptyList())

    val quizResultsState: StateFlow<DataUiState<List<QuizResultRecord>>> =
        repository.observeQuizResults(currentUserId).toDataState("quizResults", emptyList())

    val recentActivityState: StateFlow<DataUiState<List<RecentActivityRecord>>> =
        repository.observeRecentActivity(currentUserId).toDataState("recentActivity", emptyList())

    val bookmarkedFormulasState: StateFlow<DataUiState<List<BookmarkedFormula>>> =
        repository.observeBookmarkedFormulas(currentUserId).toDataState("bookmarkedFormulas", emptyList())

    private val _teacherState = MutableStateFlow(TeacherSessionState())
    val teacherState: StateFlow<TeacherSessionState> = _teacherState.asStateFlow()

    private val _mathState = MutableStateFlow(MathSolverState())
    val mathState: StateFlow<MathSolverState> = _mathState.asStateFlow()

    private val _bookStyleState = MutableStateFlow(BookStyleState())
    val bookStyleState: StateFlow<BookStyleState> = _bookStyleState.asStateFlow()

    private val _subjectLessonState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val subjectLessonState: StateFlow<AiStreamState> = _subjectLessonState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    private val _examState = MutableStateFlow(ExamPrepState())
    val examState: StateFlow<ExamPrepState> = _examState.asStateFlow()

    private val _bookUploadState = MutableStateFlow(BookUploadState())
    val bookUploadState: StateFlow<BookUploadState> = _bookUploadState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var teacherJob: Job? = null
    private var mathJob: Job? = null
    private var bookStyleJob: Job? = null
    private var lessonJob: Job? = null
    private var examTimerJob: Job? = null

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun syncUserOnSignIn(user: FirebaseUser) {
        viewModelScope.launch {
            repository.ensureUserProfile(user)
        }
    }

    private fun currentChunks(): List<BookChunk> =
        (bookChunksState.value as? DataUiState.Success)?.data ?: emptyList()

    private fun formatCitations(chunks: List<RetrievedChunk>): String {
        if (chunks.isEmpty()) return ""
        return chunks.map { "${it.chunk.bookTitle} (পৃষ্ঠা ${it.chunk.pageNumber})" }.distinct().joinToString(" • ")
    }

    // --- SETTINGS & PROFILE ---
    fun updateProfileGoalAndSource(goalMinutes: Long, sourceMode: SourceMode) {
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(goalMinutes, sourceMode)
            if (res.isSuccess) {
                _teacherState.update { it.copy(sourceMode = sourceMode) }
                _mathState.update { it.copy(sourceMode = sourceMode) }
                _bookStyleState.update { it.copy(sourceMode = sourceMode) }
                showMessage("পছন্দসমূহ সংরক্ষিত হয়েছে")
            } else {
                showMessage(res.exceptionOrNull()?.localizedMessage ?: "সেটিংস সংরক্ষণ করা যায়নি")
            }
        }
    }

    // --- SUBJECT CHAPTERS & LESSONS ---
    fun addManualChapter(subjectCode: String, chapterTitle: String) {
        val clean = chapterTitle.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val progressList = (subjectProgressList.value as? DataUiState.Success)?.data ?: emptyList()
            val current = progressList.firstOrNull { it.subjectCode == subjectCode }
            val updatedChapters = ((current?.customChapters ?: emptyList()) + clean).distinct()
            val completed = current?.completedChapters ?: emptyList()
            val res = repository.saveSubjectChapters(subjectCode, updatedChapters, completed)
            if (res.isFailure) showMessage("অধ্যায় সংরক্ষণ করা যায়নি")
        }
    }

    fun toggleChapterCompleted(subjectCode: String, chapterTitle: String) {
        viewModelScope.launch {
            val progressList = (subjectProgressList.value as? DataUiState.Success)?.data ?: emptyList()
            val current = progressList.firstOrNull { it.subjectCode == subjectCode }
            val allChapters = current?.customChapters ?: emptyList()
            val completed = current?.completedChapters?.toMutableList() ?: mutableListOf()
            if (chapterTitle in completed) completed.remove(chapterTitle) else completed.add(chapterTitle)
            repository.saveSubjectChapters(subjectCode, allChapters, completed)
        }
    }

    fun extractChaptersFromSyllabusInput(subjectCode: String, syllabusText: String?, imageUri: Uri?) {
        viewModelScope.launch {
            _subjectLessonState.value = AiStreamState.Loading
            try {
                val bitmap = imageUri?.let { documentProcessor.loadScaledBitmap(it) }
                val subject = NuAccountingSubjects.byCode(subjectCode)
                val chapters = aiService.extractChaptersFromSyllabus(subject, syllabusText, bitmap)
                if (chapters.isEmpty()) {
                    _subjectLessonState.value = AiStreamState.Error("সিলেবাস থেকে কোনো অধ্যায় শনাক্ত করা যায়নি। পরিষ্কার ছবি বা লেখা দিন।")
                    return@launch
                }
                val progressList = (subjectProgressList.value as? DataUiState.Success)?.data ?: emptyList()
                val current = progressList.firstOrNull { it.subjectCode == subjectCode }
                val merged = ((current?.customChapters ?: emptyList()) + chapters).distinct()
                repository.saveSubjectChapters(subjectCode, merged, current?.completedChapters ?: emptyList())
                _subjectLessonState.value = AiStreamState.Idle
                showMessage("${chapters.size}টি অধ্যায় সিলেবাস থেকে যুক্ত হয়েছে")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _subjectLessonState.value = AiStreamState.Error(e.localizedMessage ?: "সিলেবাস বিশ্লেষণ ব্যর্থ হয়েছে")
            }
        }
    }

    fun generateSubjectLesson(subjectCode: String, chapter: String, focusArea: String, sourceMode: SourceMode) {
        lessonJob?.cancel()
        lessonJob = viewModelScope.launch {
            _subjectLessonState.value = AiStreamState.Loading
            try {
                val subject = NuAccountingSubjects.byCode(subjectCode)
                val query = "$chapter $focusArea ${subject.nameEn}"
                val retrieved = if (sourceMode == SourceMode.AI_KNOWLEDGE) emptyList()
                else BookRetrievalEngine.retrieveRelevantChunks(query, currentChunks(), subjectCode)

                var finalTxt = ""
                aiService.streamSubjectLesson(subject, chapter, focusArea, sourceMode, retrieved).collect { partial ->
                    finalTxt = partial
                    _subjectLessonState.value = AiStreamState.Streaming(partial)
                }
                val cites = formatCitations(retrieved)
                _subjectLessonState.value = AiStreamState.Success(finalTxt, cites)
                repository.addSubjectStudyActivity(subjectCode, 5L, 1L)
                repository.recordRecentActivity("SUBJECT_LESSON", subjectCode, "$chapter — $focusArea", finalTxt.take(120))
            } catch (e: TimeoutCancellationException) {
                _subjectLessonState.value = AiStreamState.Error("সময়সীমা অতিক্রম করেছে। আবার চেষ্টা করুন।")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _subjectLessonState.value = AiStreamState.Error(e.localizedMessage ?: "পাঠ তৈরি করা যায়নি।")
            }
        }
    }

    // --- BENGALI AI TEACHER ---
    fun updateTeacherContext(
        subjectCode: String = _teacherState.value.selectedSubjectCode,
        chapter: String = _teacherState.value.selectedChapter,
        preset: TeacherPreset = _teacherState.value.preset,
        sourceMode: SourceMode = _teacherState.value.sourceMode
    ) {
        _teacherState.update {
            it.copy(
                selectedSubjectCode = subjectCode,
                selectedChapter = chapter,
                preset = preset,
                sourceMode = sourceMode
            )
        }
    }

    fun clearTeacherChat() {
        teacherJob?.cancel()
        _teacherState.update { it.copy(history = emptyList(), streamState = AiStreamState.Idle, lastPrompt = "") }
    }

    fun askBengaliTeacher(question: String) {
        val cleanQ = question.trim()
        if (cleanQ.isEmpty()) return
        teacherJob?.cancel()
        val state = _teacherState.value
        val subject = NuAccountingSubjects.byCode(state.selectedSubjectCode)
        val newHistory = state.history + com.example.ai.ChatTurn(isUser = true, text = cleanQ)
        _teacherState.update {
            it.copy(history = newHistory, streamState = AiStreamState.Loading, lastPrompt = cleanQ)
        }

        teacherJob = viewModelScope.launch {
            try {
                val retrieved = if (state.sourceMode == SourceMode.AI_KNOWLEDGE) emptyList()
                else BookRetrievalEngine.retrieveRelevantChunks(
                    query = "${state.selectedChapter} $cleanQ",
                    allChunks = currentChunks(),
                    preferredSubjectCode = state.selectedSubjectCode
                )
                var reply = ""
                aiService.streamBengaliTeacher(
                    subject = subject,
                    chapter = state.selectedChapter,
                    question = cleanQ,
                    preset = state.preset,
                    sourceMode = state.sourceMode,
                    retrievedChunks = retrieved,
                    history = state.history
                ).collect { partial ->
                    reply = partial
                    _teacherState.update { it.copy(streamState = AiStreamState.Streaming(partial)) }
                }
                val cites = formatCitations(retrieved)
                _teacherState.update {
                    it.copy(
                        history = newHistory + com.example.ai.ChatTurn(isUser = false, text = reply),
                        streamState = AiStreamState.Success(reply, cites)
                    )
                }
                repository.addSubjectStudyActivity(state.selectedSubjectCode, 3L, 1L)
                repository.recordRecentActivity("AI_TEACHER", state.selectedSubjectCode, cleanQ.take(120), reply.take(150))
            } catch (e: TimeoutCancellationException) {
                _teacherState.update {
                    it.copy(streamState = AiStreamState.Error("নেটওয়ার্ক ধীরগতির কারণে সময় শেষ হয়েছে। Retry চাপুন।"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teacher AI failed", e)
                _teacherState.update {
                    it.copy(streamState = AiStreamState.Error(e.localizedMessage ?: "AI শিক্ষকের উত্তর আনা যায়নি।"))
                }
            }
        }
    }

    // --- MATH SOLVER & PHOTO QUESTION SOLVER ---
    fun updateMathInput(
        subjectCode: String = _mathState.value.selectedSubjectCode,
        problem: String = _mathState.value.problemInput,
        sourceMode: SourceMode = _mathState.value.sourceMode,
        calcType: MathCalculatorType = _mathState.value.calculatorType
    ) {
        _mathState.update {
            it.copy(
                selectedSubjectCode = subjectCode,
                problemInput = problem,
                sourceMode = sourceMode,
                calculatorType = calcType
            )
        }
    }

    fun extractMathFromImage(uri: Uri) {
        viewModelScope.launch {
            _mathState.update { it.copy(isExtractingImage = true, ocrError = null, ocrResult = null) }
            try {
                val bitmap = documentProcessor.loadScaledBitmap(uri)
                    ?: throw IllegalStateException("ছবিটি পড়া যায়নি।")
                val ocr = aiService.extractQuestionFromImage(bitmap, "Accounting mathematical problem, financial statement, or handwritten question")
                _mathState.update {
                    it.copy(
                        isExtractingImage = false,
                        ocrResult = ocr,
                        problemInput = ocr.extractedText
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mathState.update {
                    it.copy(isExtractingImage = false, ocrError = e.localizedMessage ?: "ছবি থেকে প্রশ্ন উদ্ধার করা যায়নি।")
                }
            }
        }
    }

    fun runDeterministicCalculator(resultProvider: () -> MathVerificationResult) {
        try {
            val res = resultProvider()
            _mathState.update { it.copy(kotlinResult = res, kotlinCalcError = null) }
        } catch (e: Exception) {
            _mathState.update { it.copy(kotlinCalcError = e.message ?: "সঠিক সংখ্যা ইনপুট দিন।") }
        }
    }

    fun solveMathWithAi(verifiedContextOverride: String? = null) {
        val state = _mathState.value
        val problem = state.problemInput.trim()
        if (problem.isEmpty()) {
            _mathState.update { it.copy(streamState = AiStreamState.Error("দয়া করে গাণিতিক সমস্যা লিখুন অথবা ছবি আপলোড করুন।")) }
            return
        }
        mathJob?.cancel()
        val subject = NuAccountingSubjects.byCode(state.selectedSubjectCode)
        val verifiedContext = verifiedContextOverride ?: state.kotlinResult?.let {
            "${it.title}\n${it.finalAnswerText}\n${it.verificationText}"
        }

        _mathState.update { it.copy(streamState = AiStreamState.Loading) }
        mathJob = viewModelScope.launch {
            try {
                val retrieved = if (state.sourceMode == SourceMode.AI_KNOWLEDGE) emptyList()
                else BookRetrievalEngine.retrieveRelevantChunks(problem, currentChunks(), state.selectedSubjectCode)

                var fullText = ""
                aiService.streamMathSolution(
                    subject = subject,
                    problemText = problem,
                    verifiedMathContext = verifiedContext,
                    sourceMode = state.sourceMode,
                    retrievedChunks = retrieved
                ).collect { partial ->
                    fullText = partial
                    _mathState.update { it.copy(streamState = AiStreamState.Streaming(partial)) }
                }
                val cites = formatCitations(retrieved)
                _mathState.update { it.copy(streamState = AiStreamState.Success(fullText, cites)) }
                repository.addSubjectStudyActivity(state.selectedSubjectCode, 5L, 1L)
                repository.recordRecentActivity("MATH_SOLVER", state.selectedSubjectCode, problem.take(120), fullText.take(140))
            } catch (e: TimeoutCancellationException) {
                _mathState.update { it.copy(streamState = AiStreamState.Error("সময় শেষ হয়েছে। আবার চেষ্টা করুন।")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mathState.update { it.copy(streamState = AiStreamState.Error(e.localizedMessage ?: "সমাধান তৈরি করা যায়নি।")) }
            }
        }
    }

    // --- BOOK STYLE ANSWER GENERATOR ---
    fun updateBookStyleConfig(
        subjectCode: String = _bookStyleState.value.selectedSubjectCode,
        question: String = _bookStyleState.value.questionInput,
        marks: AnswerMarksCategory = _bookStyleState.value.marksCategory,
        customLen: String = _bookStyleState.value.customLengthHint,
        style: AnswerStyle = _bookStyleState.value.answerStyle,
        sourceMode: SourceMode = _bookStyleState.value.sourceMode
    ) {
        _bookStyleState.update {
            it.copy(
                selectedSubjectCode = subjectCode,
                questionInput = question,
                marksCategory = marks,
                customLengthHint = customLen,
                answerStyle = style,
                sourceMode = sourceMode
            )
        }
    }

    fun extractBookStyleQuestionFromImage(uri: Uri) {
        viewModelScope.launch {
            _bookStyleState.update { it.copy(isExtractingImage = true, ocrWarning = null) }
            try {
                val bitmap = documentProcessor.loadScaledBitmap(uri)
                    ?: throw IllegalStateException("ছবি পড়া যায়নি।")
                val ocr = aiService.extractQuestionFromImage(bitmap, "University exam question paper")
                _bookStyleState.update {
                    it.copy(
                        isExtractingImage = false,
                        questionInput = ocr.extractedText,
                        ocrWarning = if (ocr.confidence != "HIGH") ocr.unclearWarningBn.ifBlank { "কিছু অংশ অস্পষ্ট হতে পারে—দয়া করে প্রশ্নটি যাচাই করুন।" } else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _bookStyleState.update {
                    it.copy(isExtractingImage = false, ocrWarning = e.localizedMessage ?: "ছবি থেকে প্রশ্ন উদ্ধার ব্যর্থ হয়েছে।")
                }
            }
        }
    }

    fun generateBookStyleAnswer() {
        val state = _bookStyleState.value
        val q = state.questionInput.trim()
        if (q.isEmpty()) {
            _bookStyleState.update { it.copy(streamState = AiStreamState.Error("প্রশ্ন লিখুন অথবা প্রশ্নপত্রের ছবি দিন।")) }
            return
        }
        bookStyleJob?.cancel()
        val subject = NuAccountingSubjects.byCode(state.selectedSubjectCode)
        _bookStyleState.update { it.copy(streamState = AiStreamState.Loading) }

        bookStyleJob = viewModelScope.launch {
            try {
                val retrieved = if (state.sourceMode == SourceMode.AI_KNOWLEDGE) emptyList()
                else BookRetrievalEngine.retrieveRelevantChunks(q, currentChunks(), state.selectedSubjectCode)

                var fullText = ""
                aiService.streamBookStyleAnswer(
                    subject = subject,
                    question = q,
                    marksCategory = state.marksCategory,
                    customWordsNote = state.customLengthHint,
                    answerStyle = state.answerStyle,
                    sourceMode = state.sourceMode,
                    retrievedChunks = retrieved
                ).collect { partial ->
                    fullText = partial
                    _bookStyleState.update { it.copy(streamState = AiStreamState.Streaming(partial)) }
                }
                val cites = formatCitations(retrieved)
                _bookStyleState.update { it.copy(streamState = AiStreamState.Success(fullText, cites)) }
                repository.addSubjectStudyActivity(state.selectedSubjectCode, 4L, 1L)
                repository.recordRecentActivity("BOOK_STYLE_ANSWER", state.selectedSubjectCode, q.take(120), fullText.take(140))
            } catch (e: TimeoutCancellationException) {
                _bookStyleState.update { it.copy(streamState = AiStreamState.Error("সময় শেষ হয়েছে। আবার চেষ্টা করুন।")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _bookStyleState.update { it.copy(streamState = AiStreamState.Error(e.localizedMessage ?: "উত্তর তৈরি ব্যর্থ হয়েছে।")) }
            }
        }
    }

    fun transformBookStyleAnswer(mode: String) {
        val current = (_bookStyleState.value.streamState as? AiStreamState.Success)?.text ?: return
        bookStyleJob?.cancel()
        _bookStyleState.update { it.copy(streamState = AiStreamState.Loading) }
        bookStyleJob = viewModelScope.launch {
            try {
                var full = ""
                aiService.transformAnswer(current, mode).collect { partial ->
                    full = partial
                    _bookStyleState.update { it.copy(streamState = AiStreamState.Streaming(partial)) }
                }
                _bookStyleState.update { it.copy(streamState = AiStreamState.Success(full)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _bookStyleState.update { it.copy(streamState = AiStreamState.Error(e.localizedMessage ?: "রূপান্তর ব্যর্থ হয়েছে।")) }
            }
        }
    }

    // --- MY BOOKS & DOCUMENT PROCESSING ---
    fun resetBookUploadMessages() {
        _bookUploadState.update { it.copy(error = null, successMessage = null) }
    }

    suspend fun inspectPdfPageCount(uri: Uri): Int = documentProcessor.getPdfPageCount(uri)
    fun getDocumentDisplayName(uri: Uri): String = documentProcessor.getDisplayName(uri)

    fun uploadAndProcessDocument(
        uri: Uri,
        isPdf: Boolean,
        subjectCode: String,
        title: String,
        author: String,
        edition: String,
        chapter: String,
        docType: DocType,
        startPage: Int,
        endPage: Int
    ) {
        viewModelScope.launch {
            _bookUploadState.value = BookUploadState(
                isProcessing = true,
                progressFraction = 0.08f,
                statusText = "নথি প্রস্তুত করা হচ্ছে..."
            )
            try {
                val cleanTitle = title.trim().ifBlank { documentProcessor.getDisplayName(uri) }
                val processed = if (isPdf) {
                    documentProcessor.processPdfDocument(
                        userId = currentUserId,
                        uri = uri,
                        bookTitle = cleanTitle,
                        subjectCode = subjectCode,
                        chapter = chapter.trim().ifBlank { null },
                        docType = docType,
                        startPage = startPage,
                        endPage = endPage
                    ) { cur, total, msg ->
                        _bookUploadState.update {
                            it.copy(
                                progressFraction = (cur.toFloat() / total.coerceAtLeast(1)).coerceIn(0.1f, 0.85f),
                                statusText = msg
                            )
                        }
                    }
                } else {
                    documentProcessor.processImageDocument(
                        userId = currentUserId,
                        uri = uri,
                        bookTitle = cleanTitle,
                        subjectCode = subjectCode,
                        chapter = chapter.trim().ifBlank { null },
                        docType = docType,
                        pageNumber = startPage.coerceAtLeast(1)
                    ) { msg ->
                        _bookUploadState.update { it.copy(progressFraction = 0.5f, statusText = msg) }
                    }
                }

                _bookUploadState.update {
                    it.copy(progressFraction = 0.9f, statusText = "অধ্যায় ও পৃষ্ঠাসূত্রসহ ডেটাবেসে সংরক্ষণ হচ্ছে...")
                }

                val book = StudyBook(
                    userId = currentUserId,
                    subjectCode = subjectCode,
                    title = cleanTitle,
                    author = author.trim().ifBlank { null },
                    edition = edition.trim().ifBlank { null },
                    chapter = chapter.trim().ifBlank { null },
                    docType = docType.name,
                    totalPages = processed.totalPages.toLong(),
                    chunkCount = processed.chunks.size.toLong(),
                    summaryBangla = processed.extractedPreview.take(800)
                )
                val saveRes = repository.saveBookAndChunks(book, processed.chunks)
                if (saveRes.isFailure) {
                    throw saveRes.exceptionOrNull() ?: IllegalStateException("Firestore সংরক্ষণ ব্যর্থ")
                }

                // If docType is SYLLABUS, also extract chapters automatically
                if (docType == DocType.SYLLABUS && processed.extractedPreview.isNotBlank()) {
                    val subject = NuAccountingSubjects.byCode(subjectCode)
                    val extractedChapters = aiService.extractChaptersFromSyllabus(
                        subject = subject,
                        rawText = processed.chunks.joinToString("\n") { it.content }.take(6000),
                        bitmap = null
                    )
                    if (extractedChapters.isNotEmpty()) {
                        val progressList = (subjectProgressList.value as? DataUiState.Success)?.data ?: emptyList()
                        val cur = progressList.firstOrNull { it.subjectCode == subjectCode }
                        val merged = ((cur?.customChapters ?: emptyList()) + extractedChapters).distinct()
                        repository.saveSubjectChapters(subjectCode, merged, cur?.completedChapters ?: emptyList())
                    }
                }

                repository.recordRecentActivity("BOOK_UPLOAD", subjectCode, cleanTitle, "${processed.chunks.size}টি অংশ ইনডেক্সড")
                _bookUploadState.value = BookUploadState(
                    isProcessing = false,
                    progressFraction = 1f,
                    successMessage = "সফলভাবে সংরক্ষিত: ${processed.processedPages} পৃষ্ঠা, ${processed.chunks.size}টি ইনডেক্সড অংশ।"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Document upload failed", e)
                _bookUploadState.value = BookUploadState(
                    isProcessing = false,
                    error = e.localizedMessage ?: "নথি প্রক্রিয়াকরণে ত্রুটি হয়েছে।"
                )
            }
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            val res = repository.deleteBookAndChunks(bookId)
            if (res.isSuccess) showMessage("বইটি মুছে ফেলা হয়েছে")
            else showMessage("বই মোছা যায়নি")
        }
    }

    // --- SAVED ITEMS, NOTES & FORMULA BOOKMARKS ---
    fun saveStudyItem(
        id: String = "",
        type: SavedItemType,
        subjectCode: String,
        chapter: String?,
        title: String,
        question: String?,
        content: String,
        sourceMode: String? = null,
        citations: String? = null,
        bookmarked: Boolean = true
    ) {
        viewModelScope.launch {
            val res = repository.saveStudyItem(
                SavedStudyItem(
                    id = id,
                    userId = currentUserId,
                    itemType = type.name,
                    subjectCode = subjectCode,
                    chapter = chapter,
                    title = title,
                    question = question,
                    content = content,
                    sourceMode = sourceMode,
                    citations = citations,
                    bookmarked = bookmarked
                )
            )
            if (res.isSuccess) showMessage("নোট / উত্তর সংরক্ষিত হয়েছে")
            else showMessage("সংরক্ষণ ব্যর্থ হয়েছে")
        }
    }

    fun toggleBookmarkSavedItem(item: SavedStudyItem) {
        viewModelScope.launch {
            repository.toggleBookmarkSavedItem(item.id, !item.bookmarked)
        }
    }

    fun deleteSavedItem(itemId: String) {
        viewModelScope.launch {
            val res = repository.deleteSavedItem(itemId)
            if (res.isSuccess) showMessage("মুছে ফেলা হয়েছে")
        }
    }

    fun toggleFormulaBookmark(formulaId: String, subjectCode: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleFormulaBookmark(formulaId, subjectCode, currentlyBookmarked)
        }
    }

    // --- AI QUIZ SYSTEM ---
    fun updateQuizConfig(
        subjectCode: String = _quizState.value.subjectCode,
        chapter: String = _quizState.value.chapter,
        format: QuizFormat = _quizState.value.format,
        difficulty: ExamDifficulty = _quizState.value.difficulty,
        count: Int = _quizState.value.count
    ) {
        _quizState.update {
            it.copy(subjectCode = subjectCode, chapter = chapter, format = format, difficulty = difficulty, count = count)
        }
    }

    fun startQuiz() {
        val cfg = _quizState.value
        _quizState.update {
            it.copy(isGenerating = true, error = null, questions = emptyList(), userAnswers = emptyMap(), submittedIds = emptySet(), isCompleted = false, currentIndex = 0)
        }
        viewModelScope.launch {
            try {
                val subject = NuAccountingSubjects.byCode(cfg.subjectCode)
                val retrieved = BookRetrievalEngine.retrieveRelevantChunks(
                    "${cfg.chapter} ${subject.nameEn}", currentChunks(), cfg.subjectCode, topK = 3
                )
                val generated = aiService.generateQuizQuestions(
                    subject = subject,
                    chapter = cfg.chapter,
                    format = cfg.format,
                    difficulty = cfg.difficulty,
                    count = cfg.count,
                    retrievedChunks = retrieved
                )
                _quizState.update {
                    it.copy(
                        isGenerating = false,
                        questions = generated,
                        startTimeMillis = System.currentTimeMillis()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _quizState.update {
                    it.copy(isGenerating = false, error = e.localizedMessage ?: "কুইজ তৈরি করা যায়নি।")
                }
            }
        }
    }

    fun selectQuizAnswer(questionId: String, answer: String) {
        _quizState.update { state ->
            state.copy(userAnswers = state.userAnswers + (questionId to answer))
        }
    }

    fun submitQuizQuestion(questionId: String) {
        _quizState.update { state ->
            state.copy(submittedIds = state.submittedIds + questionId)
        }
    }

    fun moveToQuizIndex(idx: Int) {
        _quizState.update { state ->
            state.copy(currentIndex = idx.coerceIn(0, (state.questions.size - 1).coerceAtLeast(0)))
        }
    }

    fun finishAndSaveQuiz() {
        val state = _quizState.value
        if (state.questions.isEmpty()) return
        val correctCount = state.questions.count { q ->
            val ans = state.userAnswers[q.id]?.trim().orEmpty()
            ans.equals(q.correctAnswer.trim(), ignoreCase = true) ||
                (ans.isNotBlank() && q.correctAnswer.contains(ans, ignoreCase = true) && q.format != QuizFormat.MCQ)
        }
        val weakTopics = state.questions.filter { q ->
            val ans = state.userAnswers[q.id]?.trim().orEmpty()
            !ans.equals(q.correctAnswer.trim(), ignoreCase = true)
        }.map { it.topicTag }.distinct().take(10)

        val pct = ((correctCount * 100.0) / state.questions.size).toInt().coerceIn(0, 100)
        val durationSec = ((System.currentTimeMillis() - state.startTimeMillis) / 1000L).coerceIn(1L, 14400L)

        _quizState.update {
            it.copy(submittedIds = state.questions.map { q -> q.id }.toSet(), isCompleted = true)
        }

        viewModelScope.launch {
            repository.saveQuizResult(
                QuizResultRecord(
                    userId = currentUserId,
                    subjectCode = state.subjectCode,
                    chapter = state.chapter.ifBlank { null },
                    mode = "QUIZ",
                    questionCount = state.questions.size.toLong(),
                    correctCount = correctCount.toLong(),
                    scorePercent = pct.toLong(),
                    weakTopics = weakTopics,
                    durationSeconds = durationSec
                )
            )
            repository.recordRecentActivity("QUIZ", state.subjectCode, "AI কুইজ সম্পন্ন ($pct%)", "$correctCount/${state.questions.size} সঠিক")
        }
    }

    // --- EXAM PREPARATION CENTER ---
    fun updateExamConfig(
        subjectCode: String = _examState.value.subjectCode,
        chapter: String = _examState.value.chapter,
        questionType: String = _examState.value.questionType,
        difficulty: ExamDifficulty = _examState.value.difficulty,
        questionCount: Int = _examState.value.questionCount,
        timedMinutes: Int = _examState.value.timedMinutes
    ) {
        _examState.update {
            it.copy(
                subjectCode = subjectCode,
                chapter = chapter,
                questionType = questionType,
                difficulty = difficulty,
                questionCount = questionCount,
                timedMinutes = timedMinutes
            )
        }
    }

    fun generateExamPractice() {
        val cfg = _examState.value
        examTimerJob?.cancel()
        _examState.update {
            it.copy(isGenerating = true, error = null, questions = emptyList(), revealedAnswers = emptySet(), selfCorrectIds = emptySet(), examFinished = false)
        }
        viewModelScope.launch {
            try {
                val subject = NuAccountingSubjects.byCode(cfg.subjectCode)
                val retrieved = BookRetrievalEngine.retrieveRelevantChunks(
                    "${cfg.chapter} ${cfg.questionType} ${subject.nameEn}", currentChunks(), cfg.subjectCode, topK = 4
                )
                val items = aiService.generateExamPaper(
                    subject = subject,
                    chapter = cfg.chapter,
                    questionType = cfg.questionType,
                    difficulty = cfg.difficulty,
                    questionCount = cfg.questionCount,
                    retrievedChunks = retrieved
                )
                val totalSec = cfg.timedMinutes * 60
                _examState.update {
                    it.copy(
                        isGenerating = false,
                        questions = items,
                        remainingSeconds = totalSec,
                        timerRunning = cfg.timedMinutes > 0
                    )
                }
                if (cfg.timedMinutes > 0) startExamCountdown()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _examState.update { it.copy(isGenerating = false, error = e.localizedMessage ?: "মডেল টেস্ট তৈরি ব্যর্থ হয়েছে।") }
            }
        }
    }

    private fun startExamCountdown() {
        examTimerJob?.cancel()
        examTimerJob = viewModelScope.launch {
            while (_examState.value.timerRunning && _examState.value.remainingSeconds > 0) {
                delay(1000L)
                _examState.update { st ->
                    val next = (st.remainingSeconds - 1).coerceAtLeast(0)
                    st.copy(remainingSeconds = next, timerRunning = next > 0)
                }
            }
        }
    }

    fun toggleExamAnswerReveal(qNum: Int) {
        _examState.update { st ->
            val set = st.revealedAnswers.toMutableSet()
            if (qNum in set) set.remove(qNum) else set.add(qNum)
            st.copy(revealedAnswers = set)
        }
    }

    fun toggleExamSelfCorrect(qNum: Int) {
        _examState.update { st ->
            val set = st.selfCorrectIds.toMutableSet()
            if (qNum in set) set.remove(qNum) else set.add(qNum)
            st.copy(selfCorrectIds = set)
        }
    }

    fun finishModelTest() {
        examTimerJob?.cancel()
        val st = _examState.value
        if (st.questions.isEmpty()) return
        val correct = st.selfCorrectIds.size
        val pct = ((correct * 100.0) / st.questions.size).toInt().coerceIn(0, 100)
        val elapsed = ((st.timedMinutes * 60) - st.remainingSeconds).coerceAtLeast(10)
        val weak = st.questions.filter { it.number !in st.selfCorrectIds }.map { it.questionType }.distinct()
        _examState.update { it.copy(timerRunning = false, examFinished = true, revealedAnswers = st.questions.map { q -> q.number }.toSet()) }

        viewModelScope.launch {
            repository.saveQuizResult(
                QuizResultRecord(
                    userId = currentUserId,
                    subjectCode = st.subjectCode,
                    chapter = st.chapter.ifBlank { null },
                    mode = "MODEL_TEST",
                    questionCount = st.questions.size.toLong(),
                    correctCount = correct.toLong(),
                    scorePercent = pct.toLong(),
                    weakTopics = weak,
                    durationSeconds = elapsed.toLong()
                )
            )
            repository.recordRecentActivity("MODEL_TEST", st.subjectCode, "মডেল টেস্ট সম্পন্ন ($pct%)", "$correct/${st.questions.size} প্রশ্ন")
        }
    }

    override fun onCleared() {
        super.onCleared()
        teacherJob?.cancel()
        mathJob?.cancel()
        bookStyleJob?.cancel()
        lessonJob?.cancel()
        examTimerJob?.cancel()
    }
}

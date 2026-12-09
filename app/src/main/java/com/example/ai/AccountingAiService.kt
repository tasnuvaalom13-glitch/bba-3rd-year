package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.RetrievedChunk
import com.example.model.AccountingSubject
import com.example.model.AnswerMarksCategory
import com.example.model.AnswerStyle
import com.example.model.ExamDifficulty
import com.example.model.QuizFormat
import com.example.model.SourceMode
import com.example.model.TeacherPreset
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AccountingAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class ChatTurn(
    val isUser: Boolean,
    val text: String
)

data class OcrExtractionResult(
    val extractedText: String,
    val confidence: String, // HIGH, MEDIUM, LOW
    val unclearWarningBn: String
)

data class GeneratedQuizQuestion(
    val id: String,
    val format: QuizFormat,
    val questionBn: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationBn: String,
    val topicTag: String
)

data class GeneratedExamQuestion(
    val number: Int,
    val marks: Int,
    val questionType: String,
    val questionBn: String,
    val modelAnswerBn: String,
    val examinerTipBn: String
)

class AccountingAiService {

    private val academicSystemInstruction = content {
        text(
            """
            You are "BBA Accounting AI", an expert National University Bangladesh (NU) BBA Honours 3rd Year Accounting Department professor and academic tutor.
            LANGUAGE & STYLE RULES:
            1. Always use simple, natural, clear academic Bengali (বাংলা) as the primary language for explanations.
            2. Preserve important English accounting/legal/finance technical terms alongside their Bengali meaning (e.g., "Depreciation (অবচয়)", "Break-Even Point (সমচ্ছেদ বিন্দু)", "Audit Evidence (নিরীক্ষা প্রমাণ)").
            3. Use structured headings, bullet points, accounting journal/ledger tables when relevant, and practical Bangladeshi context (BDT / টাকা).
            4. Never invent textbook quotations, authors, or page numbers. When citing uploaded book chunks, cite ONLY the exact provided Book Title and Page Number.
            5. For mathematical problems, preserve all given numbers faithfully and never guess unclear digits.
            """.trimIndent()
        )
    }

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = academicSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy { createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackTextModel by lazy { createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = academicSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryTextModel,
        fallback: GenerativeModel = fallbackTextModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun streamTextPrompt(
        prompt: Content,
        history: List<Content> = emptyList()
    ): Flow<String> = flow {
        val full = runWithFallback { model ->
            val sb = StringBuilder()
            val responseFlow = if (history.isEmpty()) {
                model.generateContentStream(prompt)
            } else {
                model.startChat(history = history).sendMessageStream(prompt)
            }
            responseFlow.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    emit(sb.toString())
                }
            }
            sb.toString()
        }
        if (full.isBlank()) {
            throw IllegalStateException("AI মডেল থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করুন।")
        }
    }

    private fun buildSourceContextBlock(
        sourceMode: SourceMode,
        retrievedChunks: List<RetrievedChunk>
    ): String {
        val bookContext = if (retrievedChunks.isNotEmpty()) {
            retrievedChunks.joinToString("\n\n") { (chunk, _) ->
                "[SOURCE: Book='${chunk.bookTitle}', Page=${chunk.pageNumber}, Chapter='${chunk.chapter ?: "General"}']\n${chunk.content}"
            }
        } else {
            "NO MATCHING UPLOADED TEXTBOOK CHUNKS FOUND."
        }

        return when (sourceMode) {
            SourceMode.BOOK -> """
                SOURCE MODE: BOOK MODE (Strict Uploaded Book Only)
                UPLOADED BOOK EXCERPTS:
                $bookContext

                CRITICAL BOOK MODE INSTRUCTIONS:
                - Answer ONLY using the provided UPLOADED BOOK EXCERPTS above.
                - Preserve original textbook terminology and structure, explained clearly in Bengali.
                - Cite exact Book Title and Page Number (e.g., [সূত্র: বইয়ের নাম, পৃষ্ঠা X]).
                - If the uploaded excerpts do NOT contain enough information to answer the question, DO NOT invent anything and DO NOT answer from general knowledge. Instead, state clearly in Bangla: "আপনার আপলোড করা বই ও নোটে এই প্রশ্নটির প্রাসঙ্গিক তথ্য পাওয়া যায়নি। দয়া করে সংশ্লিষ্ট অধ্যায় বা পৃষ্ঠা আপলোড করুন অথবা Smart Mode / AI Knowledge Mode নির্বাচন করুন।"
            """.trimIndent()

            SourceMode.AI_KNOWLEDGE -> """
                SOURCE MODE: AI KNOWLEDGE MODE
                CRITICAL INSTRUCTIONS:
                - Answer using authoritative university accounting knowledge in natural Bengali.
                - Begin with the clear badge: "📘 উৎস: AI একাডেমিক জ্ঞান ভিত্তিক (AI Knowledge Based)"
                - Do NOT claim this answer came from an uploaded textbook.
            """.trimIndent()

            SourceMode.SMART -> """
                SOURCE MODE: SMART MODE (Book First + AI Knowledge Supplement)
                UPLOADED BOOK EXCERPTS:
                $bookContext

                CRITICAL SMART MODE INSTRUCTIONS:
                - First check the UPLOADED BOOK EXCERPTS.
                - If relevant excerpts exist: Present Section 1 clearly labeled "📖 আপনার আপলোড করা বই থেকে (তথ্যসূত্র ও পৃষ্ঠা নম্বরসহ)" citing the exact Book Title and Page Number, followed by Section 2 clearly labeled "💡 অতিরিক্ত AI ব্যাখ্যা ও উদাহরণ (AI Knowledge Supplement)" to clarify or expand in simple Bangla.
                - If NO relevant excerpts exist in the uploaded books: State clearly at the top "ℹ️ আপনার আপলোড করা বইয়ে এই অংশটি পাওয়া যায়নি; নিচে AI একাডেমিক জ্ঞান থেকে উত্তর দেওয়া হলো (AI Knowledge Based):" and then provide the complete Bengali academic answer.
            """.trimIndent()
        }
    }

    fun streamBengaliTeacher(
        subject: AccountingSubject,
        chapter: String,
        question: String,
        preset: TeacherPreset,
        sourceMode: SourceMode,
        retrievedChunks: List<RetrievedChunk>,
        history: List<ChatTurn>
    ): Flow<String> {
        val sourceInstructions = buildSourceContextBlock(sourceMode, retrievedChunks)
        val promptText = """
            Subject: ${subject.code} - ${subject.nameEn} (${subject.nameBn})
            Chapter / Topic Context: ${chapter.ifBlank { "General Subject Topic" }}
            Teaching Style Preset: ${preset.titleEn} (${preset.titleBn}) -> ${preset.instruction}

            $sourceInstructions

            Student Question:
            $question
        """.trimIndent()

        val chatHistory = history.takeLast(8).map { turn ->
            content(if (turn.isUser) "user" else "model") { text(turn.text) }
        }
        return streamTextPrompt(content { text(promptText) }, chatHistory)
    }

    fun streamSubjectLesson(
        subject: AccountingSubject,
        chapter: String,
        focusArea: String,
        sourceMode: SourceMode,
        retrievedChunks: List<RetrievedChunk>
    ): Flow<String> {
        val sourceInstructions = buildSourceContextBlock(sourceMode, retrievedChunks)
        val prompt = """
            Generate a comprehensive Bengali university study module for:
            Subject: ${subject.code} - ${subject.nameEn} (${subject.nameBn})
            Chapter: $chapter
            Requested Module Focus: $focusArea

            $sourceInstructions

            Include clearly formatted sections in Bangla (preserving key English terms):
            1. অধ্যায়ের মূল ধারণা (Core Concept & Definition)
            2. বিস্তারিত ব্যাখ্যা ও মূলনীতি (Detailed Explanation & Principles)
            3. গুরুত্বপূর্ণ সূত্র / আইন / হিসাব কাঠামো (Key Formulas, Laws, or Formats)
            4. উদাহরণ ও সমাধানকৃত সমস্যা (Practical / Numerical Example)
            5. পরীক্ষার জন্য সংক্ষিপ্ত ও রচনামূলক প্রশ্ন (Short & Broad Exam Questions)
        """.trimIndent()
        return streamTextPrompt(content { text(prompt) })
    }

    suspend fun extractQuestionFromImage(bitmap: Bitmap, contextHint: String = "Accounting problem or exam question"): OcrExtractionResult {
        val schema = Schema.obj(
            properties = mapOf(
                "extractedText" to Schema.string("Exact transcribed text, numbers, tables, and equations from the image preserving original values."),
                "confidence" to Schema.enumeration(listOf("HIGH", "MEDIUM", "LOW"), "OCR legibility confidence"),
                "unclearWarningBn" to Schema.string("Bangla warning describing any blurry numbers/parts or empty string if clear")
            )
        )
        val primary = createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, schema, 4096)
        val fallback = createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, schema, 4096)

        val prompt = content {
            image(bitmap)
            text(
                """
                Carefully inspect this image ($contextHint).
                Transcribe ALL text, Bengali/English words, numbers, currency amounts, dates, tables, and mathematical equations accurately.
                CRITICAL ACCURACY RULE: Never guess blurry or cut-off digits! If any number or word is hard to read, mark unclear digits with [?] and set confidence to LOW or MEDIUM and explain clearly in Bangla in unclearWarningBn.
                """.trimIndent()
            )
        }

        val jsonStr = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val obj = JSONObject(jsonStr)
        return OcrExtractionResult(
            extractedText = obj.optString("extractedText", "").trim(),
            confidence = obj.optString("confidence", "MEDIUM"),
            unclearWarningBn = obj.optString("unclearWarningBn", "")
        )
    }

    suspend fun extractPageTextForBookIndex(bitmap: Bitmap, pageNumber: Int, docTypeName: String): String {
        val prompt = content {
            image(bitmap)
            text(
                """
                Extract ALL readable educational content from Page $pageNumber ($docTypeName) cleanly for textbook indexing.
                Preserve:
                - Chapter and section headings
                - Bengali and English text accurately
                - Mathematical formulas and equations
                - Accounting tables / Journal / Ledger / Balance Sheet structures using clean plain-text columns
                Do NOT invent content not on the page. If the page is blank or unreadable, output "[Unreadable or blank page $pageNumber]".
                """.trimIndent()
            )
        }
        return runWithFallback { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString().trim()
        }
    }

    fun streamMathSolution(
        subject: AccountingSubject,
        problemText: String,
        verifiedMathContext: String?,
        sourceMode: SourceMode,
        retrievedChunks: List<RetrievedChunk>
    ): Flow<String> {
        val sourceInstructions = buildSourceContextBlock(sourceMode, retrievedChunks)
        val verificationNote = if (!verifiedMathContext.isNullOrBlank()) {
            """
            INDEPENDENT KOTLIN BACKEND CALCULATION VERIFICATION:
            $verifiedMathContext
            Ensure your final calculation aligns with and explains these verified figures.
            """.trimIndent()
        } else ""

        val prompt = """
            Solve this National University Bangladesh BBA Honours 3rd Year Accounting/Finance mathematical problem.
            Subject: ${subject.code} - ${subject.nameEn} (${subject.nameBn})
            $sourceInstructions
            $verificationNote

            Problem Statement (preserve all numbers exactly as given):
            $problemText

            STRICT 8-SECTION SOLUTION FORMAT (Write headings in Bangla + English, explanations in clear Bangla, preserve accounting table alignments):
            ### ১. প্রদত্ত তথ্য (Given Information)
            ### ২. নির্ণেয় (Required)
            ### ৩. প্রয়োজনীয় সূত্র (Appropriate Formula)
            ### ৪. সূত্রের ব্যাখ্যা (Explanation of Formula)
            ### ৫. মান বসানো (Substitution)
            ### ৬. ধাপে ধাপে হিসাব (Step-by-Step Calculation)
            ### ৭. চূড়ান্ত উত্তর (Final Answer)
            ### ৮. যাচাই (Verification)

            Note: If multiple university methods exist, show the standard NU Honours examination method first, and mention rounding/units clearly.
        """.trimIndent()
        return streamTextPrompt(content { text(prompt) })
    }

    fun streamBookStyleAnswer(
        subject: AccountingSubject,
        question: String,
        marksCategory: AnswerMarksCategory,
        customWordsNote: String,
        answerStyle: AnswerStyle,
        sourceMode: SourceMode,
        retrievedChunks: List<RetrievedChunk>
    ): Flow<String> {
        val sourceInstructions = buildSourceContextBlock(sourceMode, retrievedChunks)
        val lengthGuidance = if (marksCategory == AnswerMarksCategory.CUSTOM && customWordsNote.isNotBlank()) {
            "Custom Length Target: $customWordsNote"
        } else {
            marksCategory.wordGuide
        }
        val prompt = """
            Generate a BOOK STYLE ANSWER for National University Bangladesh BBA Honours 3rd Year.
            Subject: ${subject.code} - ${subject.nameEn} (${subject.nameBn})
            Marks Category: ${marksCategory.labelEn} (${marksCategory.labelBn}) — $lengthGuidance
            Answer Style: ${answerStyle.labelEn} — ${answerStyle.promptGuide}

            $sourceInstructions

            Question:
            $question

            Academic Quality Rules:
            - Do not pad or add irrelevant filler just to increase word count.
            - For 10-mark questions, include formal Introduction (ভূমিকা), well-organized numbered headings, detailed academic points, practical examples/formulas/sections where applicable, and Conclusion (উপসংহার).
            - Keep English technical terms alongside Bangla explanations.
        """.trimIndent()
        return streamTextPrompt(content { text(prompt) })
    }

    fun transformAnswer(originalAnswer: String, mode: String): Flow<String> {
        val instruction = if (mode == "EASY_BANGLA") {
            "Rewrite the following academic answer into super simple, easy-to-understand conversational Bangla for quick student comprehension, while preserving core English technical terms and accuracy:"
        } else {
            "Explain the following academic answer deeper with practical Bangladeshi business examples, memory tips, and common exam pitfalls in Bangla:"
        }
        return streamTextPrompt(content { text("$instruction\n\n$originalAnswer") })
    }

    suspend fun generateQuizQuestions(
        subject: AccountingSubject,
        chapter: String,
        format: QuizFormat,
        difficulty: ExamDifficulty,
        count: Int,
        retrievedChunks: List<RetrievedChunk>
    ): List<GeneratedQuizQuestion> {
        val itemSchema = Schema.obj(
            properties = mapOf(
                "questionBn" to Schema.string("Question text in clear academic Bangla with English technical terms"),
                "options" to Schema.array(Schema.string(), "4 choices for MCQ, ['সত্য', 'মিথ্যা'] for True/False, or empty array [] for Fill-blank/Short/Math"),
                "correctAnswer" to Schema.string("Exact correct option string or concise exact answer"),
                "explanationBn" to Schema.string("Detailed Bangla explanation of why this is correct and common mistake to avoid"),
                "topicTag" to Schema.string("Short topic name for weak-topic analytics")
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(itemSchema, "List of generated quiz questions")
            )
        )
        val primary = createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, rootSchema, 8192)
        val fallback = createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, rootSchema, 8192)

        val contextExcerpt = if (retrievedChunks.isNotEmpty()) {
            "\nUse these uploaded textbook excerpts as primary material where relevant:\n" +
                retrievedChunks.joinToString("\n") { "[${it.chunk.bookTitle} p.${it.chunk.pageNumber}] ${it.chunk.content}" }
        } else ""

        val prompt = """
            Create $count practice quiz questions for National University Bangladesh BBA Honours 3rd Year.
            Subject: ${subject.code} - ${subject.nameEn} (${subject.nameBn})
            Chapter/Topic: ${chapter.ifBlank { "Core Syllabus Topics" }}
            Format: ${format.labelEn} (${format.labelBn})
            Difficulty: ${difficulty.labelEn}
            $contextExcerpt

            Rules:
            - For MCQ: provide exactly 4 distinct options in `options`, and `correctAnswer` MUST exactly match one of the options.
            - For TRUE_FALSE: provide exactly ["সত্য (True)", "মিথ্যা (False)"] in `options`, and match `correctAnswer` to one of them.
            - For FILL_BLANK, SHORT_ANSWER, MATH_PROBLEM: leave `options` empty `[]` and give clear exact `correctAnswer` plus step-by-step `explanationBn`.
        """.trimIndent()

        val jsonStr = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val arr = JSONObject(jsonStr).getJSONArray("questions")
        return (0 until arr.length()).map { i ->
            val q = arr.getJSONObject(i)
            val optsJson = q.getJSONArray("options")
            val opts = (0 until optsJson.length()).map { idx -> optsJson.getString(idx) }
            GeneratedQuizQuestion(
                id = "q_${i + 1}",
                format = format,
                questionBn = q.getString("questionBn"),
                options = opts,
                correctAnswer = q.getString("correctAnswer"),
                explanationBn = q.getString("explanationBn"),
                topicTag = q.optString("topicTag", chapter.ifBlank { subject.shortTag })
            )
        }
    }

    suspend fun generateExamPaper(
        subject: AccountingSubject,
        chapter: String,
        questionType: String,
        difficulty: ExamDifficulty,
        questionCount: Int,
        retrievedChunks: List<RetrievedChunk>
    ): List<GeneratedExamQuestion> {
        val qSchema = Schema.obj(
            properties = mapOf(
                "number" to Schema.integer("Question number starting at 1"),
                "marks" to Schema.integer("Marks for this question (e.g., 2, 5, 10, or 1)"),
                "questionType" to Schema.string("Category label e.g. Part-A Brief / Part-B Short / Part-C Broad / Math"),
                "questionBn" to Schema.string("Practice exam question in Bengali with English terms"),
                "modelAnswerBn" to Schema.string("Complete academic model answer & solution in Bengali"),
                "examinerTipBn" to Schema.string("Practical NU exam writing tip in Bengali")
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf("items" to Schema.array(qSchema, "Practice exam items"))
        )
        val primary = createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, rootSchema, 8192)
        val fallback = createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, rootSchema, 8192)

        val excerptText = if (retrievedChunks.isNotEmpty()) {
            "\nUploaded Book Reference Context:\n" +
                retrievedChunks.joinToString("\n") { "[${it.chunk.bookTitle} p.${it.chunk.pageNumber}] ${it.chunk.content}" }
        } else ""

        val prompt = """
            Generate $questionCount AI practice examination questions (strictly for practice — never claim these are official or guaranteed exam questions) for:
            Subject: ${subject.code} - ${subject.nameEn} (${subject.nameBn})
            Chapter: ${chapter.ifBlank { "Full Subject Practice" }}
            Question Type Focus: $questionType
            Difficulty: ${difficulty.labelEn}
            $excerptText
        """.trimIndent()

        val jsonStr = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val arr = JSONObject(jsonStr).getJSONArray("items")
        return (0 until arr.length()).map { i ->
            val item = arr.getJSONObject(i)
            GeneratedExamQuestion(
                number = item.optInt("number", i + 1),
                marks = item.optInt("marks", 5),
                questionType = item.optString("questionType", questionType),
                questionBn = item.getString("questionBn"),
                modelAnswerBn = item.getString("modelAnswerBn"),
                examinerTipBn = item.optString("examinerTipBn", "")
            )
        }
    }

    suspend fun extractChaptersFromSyllabus(
        subject: AccountingSubject,
        rawText: String?,
        bitmap: Bitmap?
    ): List<String> {
        val schema = Schema.obj(
            properties = mapOf(
                "chapters" to Schema.array(Schema.string(), "Ordered list of chapter titles found in the syllabus or table of contents")
            )
        )
        val primary = createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, schema, 4096)
        val fallback = createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, schema, 4096)

        val prompt = content {
            if (bitmap != null) image(bitmap)
            text(
                """
                Extract ONLY the actual chapter/unit titles present in the uploaded syllabus or textbook table of contents for ${subject.code} - ${subject.nameEn}.
                Do NOT invent chapters that are not present in the provided syllabus/image.
                ${if (!rawText.isNullOrBlank()) "\nSyllabus/TOC Text:\n$rawText" else ""}
                """.trimIndent()
            )
        }
        val jsonStr = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { sb.append(it.text.orEmpty()) }
            sb.toString()
        }
        val arr = JSONObject(jsonStr).getJSONArray("chapters")
        return (0 until arr.length()).map { arr.getString(it).trim() }.filter { it.isNotBlank() }.distinct()
    }
}

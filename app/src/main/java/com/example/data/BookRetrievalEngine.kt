package com.example.data

import com.example.model.BookChunk
import kotlin.math.ln

data class RetrievedChunk(
    val chunk: BookChunk,
    val score: Double
)

object BookRetrievalEngine {
    private val stopWords = setOf(
        "the", "and", "for", "with", "that", "this", "from", "are", "was", "were",
        "what", "when", "where", "which", "how", "why", "into", "about", "explain",
        "কী", "কি", "এবং", "ও", "বা", "থেকে", "জন্য", "করে", "হয়", "হলো", "কাকে", "বলে", "ব্যাখ্যা"
    )

    fun tokenize(text: String): List<String> {
        return text
            .lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.length >= 2 && it !in stopWords }
    }

    fun extractKeywords(text: String, maxKeywords: Int = 40): List<String> {
        val freq = mutableMapOf<String, Int>()
        for (token in tokenize(text)) {
            freq[token] = (freq[token] ?: 0) + 1
        }
        return freq.entries
            .sortedByDescending { it.value }
            .take(maxKeywords)
            .map { it.key }
    }

    /**
     * Splits a page's extracted text into overlapping chunks preserving page reference and chapter.
     */
    fun chunkPageText(
        userId: String,
        bookId: String,
        bookTitle: String,
        subjectCode: String,
        chapter: String?,
        pageNumber: Int,
        pageText: String,
        startingChunkIndex: Int,
        maxChars: Int = 1800,
        overlapChars: Int = 200
    ): List<BookChunk> {
        val cleaned = pageText.trim()
        if (cleaned.isBlank()) return emptyList()
        if (cleaned.length <= maxChars) {
            return listOf(
                BookChunk(
                    userId = userId,
                    bookId = bookId,
                    bookTitle = bookTitle,
                    subjectCode = subjectCode,
                    chapter = chapter,
                    pageNumber = pageNumber.toLong(),
                    chunkIndex = startingChunkIndex.toLong(),
                    content = cleaned,
                    keywords = extractKeywords(cleaned)
                )
            )
        }
        val chunks = mutableListOf<BookChunk>()
        var start = 0
        var idx = startingChunkIndex
        while (start < cleaned.length) {
            var end = (start + maxChars).coerceAtMost(cleaned.length)
            if (end < cleaned.length) {
                val lastNewline = cleaned.lastIndexOf('\n', end)
                val lastSpace = cleaned.lastIndexOf(' ', end)
                val splitAt = maxOf(lastNewline, lastSpace)
                if (splitAt > start + maxChars / 2) {
                    end = splitAt
                }
            }
            val slice = cleaned.substring(start, end).trim()
            if (slice.isNotEmpty()) {
                chunks.add(
                    BookChunk(
                        userId = userId,
                        bookId = bookId,
                        bookTitle = bookTitle,
                        subjectCode = subjectCode,
                        chapter = chapter,
                        pageNumber = pageNumber.toLong(),
                        chunkIndex = idx.toLong(),
                        content = slice,
                        keywords = extractKeywords(slice)
                    )
                )
                idx++
            }
            if (end >= cleaned.length) break
            start = (end - overlapChars).coerceAtLeast(start + 1)
        }
        return chunks
    }

    /**
     * BM25-inspired retrieval over indexed book chunks.
     * Prioritizes chunks matching the selected subject and highest keyword/phrase overlap.
     */
    fun retrieveRelevantChunks(
        query: String,
        allChunks: List<BookChunk>,
        preferredSubjectCode: String?,
        topK: Int = 5
    ): List<RetrievedChunk> {
        if (allChunks.isEmpty() || query.isBlank()) return emptyList()
        val queryTokens = tokenize(query)
        if (queryTokens.isEmpty()) return emptyList()

        val subjectFiltered = if (!preferredSubjectCode.isNullOrBlank()) {
            val matching = allChunks.filter { it.subjectCode == preferredSubjectCode }
            if (matching.isNotEmpty()) matching else allChunks
        } else {
            allChunks
        }

        val docCount = subjectFiltered.size.toDouble()
        val avgLen = subjectFiltered.map { it.content.length }.average().coerceAtLeast(100.0)
        val dfMap = mutableMapOf<String, Int>()
        queryTokens.distinct().forEach { term ->
            dfMap[term] = subjectFiltered.count { chunk ->
                chunk.keywords.contains(term) || chunk.content.lowercase().contains(term)
            }
        }

        val k1 = 1.5
        val b = 0.75
        val normalizedQuery = query.lowercase().trim()

        return subjectFiltered.mapNotNull { chunk ->
            val lowerContent = chunk.content.lowercase()
            val docTokens = tokenize(chunk.content)
            val docLen = chunk.content.length.toDouble().coerceAtLeast(1.0)
            var score = 0.0

            for (term in queryTokens) {
                val tf = docTokens.count { it == term }.toDouble() +
                    (if (chunk.keywords.contains(term)) 1.0 else 0.0)
                if (tf > 0.0) {
                    val df = (dfMap[term] ?: 0).toDouble()
                    val idf = ln(((docCount - df + 0.5) / (df + 0.5)) + 1.0)
                    val norm = tf * (k1 + 1.0) / (tf + k1 * (1.0 - b + b * (docLen / avgLen)))
                    score += idf * norm
                }
            }

            if (normalizedQuery.length >= 6 && lowerContent.contains(normalizedQuery)) {
                score += 4.0
            }
            if (!chunk.chapter.isNullOrBlank() && queryTokens.any { chunk.chapter.lowercase().contains(it) }) {
                score += 1.5
            }

            if (score > 0.15) RetrievedChunk(chunk, score) else null
        }.sortedByDescending { it.score }
            .take(topK)
    }
}

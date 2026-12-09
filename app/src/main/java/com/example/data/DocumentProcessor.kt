package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.ai.AccountingAiService
import com.example.model.BookChunk
import com.example.model.DocType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ProcessedDocumentResult(
    val totalPages: Int,
    val processedPages: Int,
    val chunks: List<BookChunk>,
    val extractedPreview: String,
    val detectedChapters: List<String>
)

class DocumentProcessor(
    private val context: Context,
    private val aiService: AccountingAiService
) {
    fun getDisplayName(uri: Uri): String {
        var name = "Study Document"
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    name = cursor.getString(idx) ?: name
                }
            }
        }
        return name
    }

    suspend fun loadScaledBitmap(uri: Uri, maxDimension: Int = 1600): Bitmap? = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeStream(stream, null, bounds)
            val width = bounds.outWidth
            val height = bounds.outHeight
            if (width <= 0 || height <= 0) return@use null
            var sampleSize = 1
            while (width / sampleSize > maxDimension || height / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { secondStream ->
                BitmapFactory.decodeStream(secondStream, null, decodeOpts)
            }
        }
    }

    suspend fun getPdfPageCount(uri: Uri): Int = withContext(Dispatchers.IO) {
        val tempFile = copyUriToTempPdf(uri) ?: return@withContext 0
        try {
            ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        } finally {
            tempFile.delete()
        }
    }

    suspend fun processImageDocument(
        userId: String,
        uri: Uri,
        bookTitle: String,
        subjectCode: String,
        chapter: String?,
        docType: DocType,
        pageNumber: Int,
        onProgress: (String) -> Unit
    ): ProcessedDocumentResult {
        onProgress("ছবি বিশ্লেষণ ও টেক্সট উদ্ধার করা হচ্ছে...")
        val bitmap = loadScaledBitmap(uri)
            ?: throw IllegalStateException("নির্বাচিত ছবিটি পড়া যায়নি। অনুগ্রহ করে অন্য ছবি নির্বাচন করুন।")
        val extracted = aiService.extractPageTextForBookIndex(bitmap, pageNumber, docType.labelEn)
        val chunks = BookRetrievalEngine.chunkPageText(
            userId = userId,
            bookId = "",
            bookTitle = bookTitle,
            subjectCode = subjectCode,
            chapter = chapter,
            pageNumber = pageNumber,
            pageText = extracted,
            startingChunkIndex = 0
        )
        return ProcessedDocumentResult(
            totalPages = 1,
            processedPages = 1,
            chunks = chunks,
            extractedPreview = extracted.take(1200),
            detectedChapters = emptyList()
        )
    }

    suspend fun processPdfDocument(
        userId: String,
        uri: Uri,
        bookTitle: String,
        subjectCode: String,
        chapter: String?,
        docType: DocType,
        startPage: Int = 1,
        endPage: Int = 10,
        onProgress: (Int, Int, String) -> Unit
    ): ProcessedDocumentResult {
        val tempFile = withContext(Dispatchers.IO) { copyUriToTempPdf(uri) }
            ?: throw IllegalStateException("PDF ফাইলটি খোলা যায়নি।")

        return try {
            val totalPages = withContext(Dispatchers.IO) {
                ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { it.pageCount }
                }
            }
            if (totalPages <= 0) throw IllegalStateException("PDF ফাইলে কোনো পৃষ্ঠা পাওয়া যায়নি।")

            val safeStart = startPage.coerceIn(1, totalPages)
            val safeEnd = endPage.coerceIn(safeStart, (safeStart + 14).coerceAtMost(totalPages))
            val pagesToProcess = safeEnd - safeStart + 1

            val allChunks = mutableListOf<BookChunk>()
            val previewBuilder = StringBuilder()
            var chunkIndex = 0

            for (pageNum in safeStart..safeEnd) {
                val currentStep = pageNum - safeStart + 1
                onProgress(currentStep, pagesToProcess, "পৃষ্ঠা $pageNum / $safeEnd প্রসেস হচ্ছে...")
                val bitmap = withContext(Dispatchers.IO) {
                    renderPdfPageBitmap(tempFile, pageNum - 1)
                }
                val pageText = try {
                    aiService.extractPageTextForBookIndex(bitmap, pageNum, docType.labelEn)
                } finally {
                    bitmap.recycle()
                }
                if (previewBuilder.length < 1500) {
                    previewBuilder.append("--- Page $pageNum ---\n").append(pageText.take(400)).append("\n\n")
                }
                val pageChunks = BookRetrievalEngine.chunkPageText(
                    userId = userId,
                    bookId = "",
                    bookTitle = bookTitle,
                    subjectCode = subjectCode,
                    chapter = chapter,
                    pageNumber = pageNum,
                    pageText = pageText,
                    startingChunkIndex = chunkIndex
                )
                allChunks.addAll(pageChunks)
                chunkIndex += pageChunks.size
            }

            ProcessedDocumentResult(
                totalPages = totalPages,
                processedPages = pagesToProcess,
                chunks = allChunks,
                extractedPreview = previewBuilder.toString().trim(),
                detectedChapters = emptyList()
            )
        } finally {
            withContext(Dispatchers.IO) { tempFile.delete() }
        }
    }

    private fun copyUriToTempPdf(uri: Uri): File? {
        val cacheDir = File(context.cacheDir, "pdf_tmp").apply { mkdirs() }
        val outFile = File(cacheDir, "doc_${System.currentTimeMillis()}.pdf")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (outFile.exists() && outFile.length() > 0) outFile else null
        } catch (_: Exception) {
            outFile.delete()
            null
        }
    }

    private fun renderPdfPageBitmap(pdfFile: File, zeroBasedIndex: Int): Bitmap {
        ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                renderer.openPage(zeroBasedIndex).use { page ->
                    val targetWidth = 1400
                    val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1)
                    val targetHeight = (page.height * scale).toInt().coerceIn(400, 2200)
                    val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    return bitmap
                }
            }
        }
    }
}

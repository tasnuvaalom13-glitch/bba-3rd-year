package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BookChunk
import com.example.model.DocType
import com.example.model.NuAccountingSubjects
import com.example.model.SavedItemType
import com.example.model.SavedStudyItem
import com.example.model.StudyBook
import com.example.ui.components.SectionCard
import com.example.ui.components.SubjectPickerRow
import com.example.viewmodel.BookUploadState
import kotlinx.coroutines.launch

@Composable
fun BooksAndNotesScreen(
    books: List<StudyBook>,
    chunks: List<BookChunk>,
    savedItems: List<SavedStudyItem>,
    uploadState: BookUploadState,
    initialSubjectCode: String = NuAccountingSubjects.all.first().code,
    onInspectPdfPages: suspend (Uri) -> Int,
    onGetDocName: (Uri) -> String,
    onUploadDocument: (Uri, Boolean, String, String, String, String, String, DocType, Int, Int) -> Unit,
    onDeleteBook: (String) -> Unit,
    onSaveNote: (SavedStudyItem) -> Unit,
    onToggleBookmark: (SavedStudyItem) -> Unit,
    onDeleteSavedItem: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        Text("আমার বই ও ব্যক্তিগত নোট (My Books & Notes)", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "পাঠ্যবই PDF, স্ক্যান ছবি, প্রশ্নপত্র ও ব্যক্তিগত নোট সংরক্ষণ করুন — AI উত্তর সরাসরি আপনার বই থেকে পৃষ্ঠা নম্বরসহ উদ্ধৃতি দেবে।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("বই ও পিডিএফ (${books.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("নোট ও বুকমার্ক (${savedItems.size})") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == 0) {
            BooksLibraryTab(
                books = books,
                chunks = chunks,
                uploadState = uploadState,
                initialSubjectCode = initialSubjectCode,
                onInspectPdfPages = onInspectPdfPages,
                onGetDocName = onGetDocName,
                onUploadDocument = onUploadDocument,
                onDeleteBook = onDeleteBook
            )
        } else {
            NotesAndBookmarksTab(
                savedItems = savedItems,
                onSaveNote = onSaveNote,
                onToggleBookmark = onToggleBookmark,
                onDeleteSavedItem = onDeleteSavedItem
            )
        }
    }
}

@Composable
private fun BooksLibraryTab(
    books: List<StudyBook>,
    chunks: List<BookChunk>,
    uploadState: BookUploadState,
    initialSubjectCode: String,
    onInspectPdfPages: suspend (Uri) -> Int,
    onGetDocName: (Uri) -> String,
    onUploadDocument: (Uri, Boolean, String, String, String, String, String, DocType, Int, Int) -> Unit,
    onDeleteBook: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedIsPdf by remember { mutableStateOf(true) }
    var totalPdfPages by remember { mutableIntStateOf(1) }

    var subjectCode by remember(initialSubjectCode) { mutableStateOf(initialSubjectCode) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var edition by remember { mutableStateOf("") }
    var chapter by remember { mutableStateOf("") }
    var docType by remember { mutableStateOf(DocType.PDF) }
    var startPage by remember { mutableStateOf("1") }
    var endPage by remember { mutableStateOf("10") }
    var inspectingBook by remember { mutableStateOf<StudyBook?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            pickedIsPdf = true
            docType = DocType.PDF
            title = onGetDocName(uri).substringBeforeLast(".")
            scope.launch {
                val pages = onInspectPdfPages(uri)
                totalPdfPages = pages.coerceAtLeast(1)
                startPage = "1"
                endPage = pages.coerceAtMost(10).coerceAtLeast(1).toString()
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            pickedIsPdf = false
            docType = DocType.IMAGE
            totalPdfPages = 1
            startPage = "1"
            endPage = "1"
            if (title.isBlank()) title = onGetDocName(uri).substringBeforeLast(".")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(
                title = "পাঠ্যবই, নোট বা সিলেবাস আপলোড করুন",
                subtitle = "বড় PDF বইয়ের জন্য নির্দিষ্ট পৃষ্ঠা পরিসীমা (সর্বোচ্চ ১৫ পৃষ্ঠা প্রতি ব্যাচে) নির্বাচন করুন যাতে নির্ভুলভাবে টেক্সট, সূত্র ও টেবিল ইনডেক্স হয়"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.weight(1f).testTag("pick_pdf_button")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF নির্বাচন")
                    }
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).testTag("pick_book_image_button")
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("বইয়ের ছবি")
                    }
                }

                if (pickedUri != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (pickedIsPdf) "নির্বাচিত PDF (মোট $totalPdfPages পৃষ্ঠা)" else "নির্বাচিত বই/নোট ছবি",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            SubjectPickerRow(
                                selectedCode = subjectCode,
                                onSelect = { subjectCode = it.code }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DocType.entries.forEach { dt ->
                                    FilterChip(
                                        selected = dt == docType,
                                        onClick = { docType = dt },
                                        label = { Text(dt.labelBn) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("বই / নোটের শিরোনাম *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = author,
                                    onValueChange = { author = it },
                                    label = { Text("লেখক (ঐচ্ছিক)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = edition,
                                    onValueChange = { edition = it },
                                    label = { Text("সংস্করণ") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = chapter,
                                onValueChange = { chapter = it },
                                label = { Text("অধ্যায় (ঐচ্ছিক)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = startPage,
                                    onValueChange = { startPage = it },
                                    label = { Text(if (pickedIsPdf) "শুরুর পৃষ্ঠা" else "পৃষ্ঠা নম্বর") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                if (pickedIsPdf) {
                                    OutlinedTextField(
                                        value = endPage,
                                        onValueChange = { endPage = it },
                                        label = { Text("শেষ পৃষ্ঠা (মোট $totalPdfPages)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    val sp = startPage.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                    val ep = endPage.toIntOrNull()?.coerceAtLeast(sp) ?: sp
                                    onUploadDocument(
                                        pickedUri!!, pickedIsPdf, subjectCode, title,
                                        author, edition, chapter, docType, sp, ep
                                    )
                                },
                                enabled = !uploadState.isProcessing,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("প্রক্রিয়াকরণ ও ইনডেক্স শুরু করুন")
                            }
                        }
                    }
                }

                if (uploadState.isProcessing) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = { uploadState.progressFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                        Text(uploadState.statusText, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (!uploadState.error.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uploadState.error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (!uploadState.successMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uploadState.successMessage,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        if (books.isEmpty()) {
            item {
                SectionCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_books),
                            contentDescription = "Empty textbooks stack",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text("এখনো কোনো বই বা নোট আপলোড করা হয়নি", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "আপনার NU BBA 3rd Year পাঠ্যবই, হ্যান্ডনোট বা প্রশ্নপত্র আপলোড করলে Smart Mode ও Book Mode সেই বই থেকে পৃষ্ঠা নম্বরসহ উত্তর দেবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(books, key = { it.id }) { book ->
                val subject = NuAccountingSubjects.byCode(book.subjectCode)
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${subject.code} • ${subject.shortTag} • ${book.resolvedDocType().labelBn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            val meta = listOfNotNull(
                                book.author?.let { "লেখক: $it" },
                                book.edition?.let { "সংস্করণ: $it" },
                                book.chapter?.let { "অধ্যায়: $it" }
                            ).joinToString(" | ")
                            if (meta.isNotBlank()) {
                                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "মোট পৃষ্ঠা: ${book.totalPages} • ইনডেক্স অংশ: ${book.chunkCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteBook(book.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete book", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    OutlinedButton(onClick = { inspectingBook = book }) {
                        Text("উদ্ধৃত বিষয়বস্তু ও পৃষ্ঠাসমূহ দেখুন")
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    inspectingBook?.let { book ->
        val bookChunks = chunks.filter { it.bookId == book.id }.sortedBy { it.chunkIndex }
        AlertDialog(
            onDismissRequest = { inspectingBook = null },
            title = { Text(book.title) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (bookChunks.isEmpty()) {
                        item { Text("এই বইয়ের কোনো টেক্সট অংশ পাওয়া যায়নি।") }
                    } else {
                        items(bookChunks) { chunk ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "পৃষ্ঠা ${chunk.pageNumber}" + (chunk.chapter?.let { " • $it" } ?: ""),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = chunk.content.take(450),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingBook = null }) { Text("বন্ধ করুন") }
            }
        )
    }
}

@Composable
private fun NotesAndBookmarksTab(
    savedItems: List<SavedStudyItem>,
    onSaveNote: (SavedStudyItem) -> Unit,
    onToggleBookmark: (SavedStudyItem) -> Unit,
    onDeleteSavedItem: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf<SavedItemType?>(null) }
    var editingItem by remember { mutableStateOf<SavedStudyItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(savedItems, searchQuery, filterType) {
        savedItems.filter { item ->
            val matchesType = filterType == null || item.resolvedType() == filterType
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.content.lowercase().contains(q) ||
                (item.chapter?.lowercase()?.contains(q) == true) ||
                item.subjectCode.lowercase().contains(q)
            matchesType && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    label = { Text("নোট বা উত্তর খুঁজুন") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "New Note")
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterType == null,
                    onClick = { filterType = null },
                    label = { Text("সব (${savedItems.size})") }
                )
                SavedItemType.entries.forEach { t ->
                    FilterChip(
                        selected = filterType == t,
                        onClick = { filterType = t },
                        label = { Text(t.labelBn) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                SectionCard {
                    Text(
                        text = "কোনো সংরক্ষিত নোট বা উত্তর পাওয়া যায়নি। '+' বাটনে ক্লিক করে নতুন ব্যক্তিগত নোট লিখুন অথবা AI উত্তর সংরক্ষণ করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${item.subjectCode} • ${item.resolvedType().labelBn}" +
                                    (item.chapter?.let { " • $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Row {
                            IconButton(onClick = { onToggleBookmark(item) }) {
                                Icon(
                                    imageVector = if (item.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Toggle bookmark",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            IconButton(onClick = { editingItem = item }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit note")
                            }
                            IconButton(onClick = { onDeleteSavedItem(item.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    if (!item.citations.isNullOrBlank()) {
                        Text(
                            text = "উৎস: ${item.citations}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showCreateDialog || editingItem != null) {
        val existing = editingItem
        var noteTitle by remember(existing) { mutableStateOf(existing?.title ?: "") }
        var noteSubject by remember(existing) { mutableStateOf(existing?.subjectCode ?: NuAccountingSubjects.all.first().code) }
        var noteChapter by remember(existing) { mutableStateOf(existing?.chapter ?: "") }
        var noteContent by remember(existing) { mutableStateOf(existing?.content ?: "") }

        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                editingItem = null
            },
            title = { Text(if (existing == null) "নতুন ব্যক্তিগত নোট" else "নোট সম্পাদনা") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubjectPickerRow(selectedCode = noteSubject, onSelect = { noteSubject = it.code })
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("শিরোনাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteChapter,
                        onValueChange = { noteChapter = it },
                        label = { Text("অধ্যায় (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = { Text("নোটের বিবরণ") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (noteTitle.isNotBlank() && noteContent.isNotBlank()) {
                        onSaveNote(
                            SavedStudyItem(
                                id = existing?.id ?: "",
                                itemType = existing?.itemType ?: SavedItemType.NOTE.name,
                                subjectCode = noteSubject,
                                chapter = noteChapter.trim().ifBlank { null },
                                title = noteTitle.trim(),
                                question = existing?.question,
                                content = noteContent.trim(),
                                sourceMode = existing?.sourceMode,
                                citations = existing?.citations,
                                bookmarked = existing?.bookmarked ?: true
                            )
                        )
                        showCreateDialog = false
                        editingItem = null
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateDialog = false
                    editingItem = null
                }) { Text("বাতিল") }
            }
        )
    }
}

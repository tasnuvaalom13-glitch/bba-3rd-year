package com.example.data

import android.util.Log
import com.example.model.BookChunk
import com.example.model.BookmarkedFormula
import com.example.model.QuizResultRecord
import com.example.model.RecentActivityRecord
import com.example.model.SavedStudyItem
import com.example.model.SourceMode
import com.example.model.StudyBook
import com.example.model.SubjectProgress
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing study records.")
    }

    private fun <T> Flow<T>.unwrapFirestoreCancellation(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw firestoreError ?: error
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .unwrapFirestoreCancellation(userId, OperationType.GET, path)
        )
    }

    fun observeSubjectProgress(userId: String): Flow<List<SubjectProgress>> = flow {
        val path = "users/$userId/subjectProgress"
        emitAll(
            db.collection("users").document(userId).collection("subjectProgress")
                .snapshots()
                .map { snap -> snap.toObjects(SubjectProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCancellation(userId, OperationType.LIST, path)
        )
    }

    fun observeBooks(userId: String): Flow<List<StudyBook>> = flow {
        val path = "users/$userId/books"
        emitAll(
            db.collection("users").document(userId).collection("books")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(StudyBook::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCancellation(userId, OperationType.LIST, path)
        )
    }

    fun observeBookChunks(userId: String): Flow<List<BookChunk>> = flow {
        val path = "users/$userId/bookChunks"
        emitAll(
            db.collection("users").document(userId).collection("bookChunks")
                .snapshots()
                .map { snap -> snap.toObjects(BookChunk::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCancellation(userId, OperationType.LIST, path)
        )
    }

    fun observeSavedItems(userId: String): Flow<List<SavedStudyItem>> = flow {
        val path = "users/$userId/savedItems"
        emitAll(
            db.collection("users").document(userId).collection("savedItems")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(SavedStudyItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCancellation(userId, OperationType.LIST, path)
        )
    }

    fun observeQuizResults(userId: String): Flow<List<QuizResultRecord>> = flow {
        val path = "users/$userId/quizResults"
        emitAll(
            db.collection("users").document(userId).collection("quizResults")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(QuizResultRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCancellation(userId, OperationType.LIST, path)
        )
    }

    fun observeRecentActivity(userId: String): Flow<List<RecentActivityRecord>> = flow {
        val path = "users/$userId/recentActivity"
        emitAll(
            db.collection("users").document(userId).collection("recentActivity")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap -> snap.toObjects(RecentActivityRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCancellation(userId, OperationType.LIST, path)
        )
    }

    fun observeBookmarkedFormulas(userId: String): Flow<List<BookmarkedFormula>> = flow {
        val path = "users/$userId/bookmarkedFormulas"
        emitAll(
            db.collection("users").document(userId).collection("bookmarkedFormulas")
                .snapshots()
                .map { snap -> snap.toObjects(BookmarkedFormula::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCancellation(userId, OperationType.LIST, path)
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid) { "Authenticated user mismatch" }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val profile = UserProfile(
                    userId = uid,
                    displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "NU Accounting Student",
                    email = user.email,
                    photoUrl = user.photoUrl?.toString(),
                    dailyGoalMinutes = 60L,
                    preferredSourceMode = SourceMode.SMART.name,
                    totalStudyMinutes = 0L,
                    totalQuestionsAsked = 0L
                )
                docRef.set(profile.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        dailyGoalMinutes: Long,
        preferredSourceMode: SourceMode
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(5L, 600L),
                    "preferredSourceMode" to preferredSourceMode.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementStudyStats(addMinutes: Long, addQuestions: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "totalStudyMinutes" to FieldValue.increment(addMinutes.coerceAtLeast(0L)),
                    "totalQuestionsAsked" to FieldValue.increment(addQuestions.coerceAtLeast(0L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSubjectChapters(
        subjectCode: String,
        chapters: List<String>,
        completedChapters: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/subjectProgress/$subjectCode"
        return try {
            requireUserId()
            val cleanChapters = chapters.map { it.trim().take(200) }.filter { it.isNotEmpty() }.distinct().take(80)
            val cleanCompleted = completedChapters.filter { it in cleanChapters }.distinct().take(80)
            val docRef = db.collection("users").document(uid)
                .collection("subjectProgress").document(subjectCode)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "customChapters" to cleanChapters,
                        "completedChapters" to cleanCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val model = SubjectProgress(
                    userId = uid,
                    subjectCode = subjectCode,
                    completedChapters = cleanCompleted,
                    customChapters = cleanChapters,
                    studyMinutes = 0L,
                    questionsSolved = 0L
                )
                docRef.set(model.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addSubjectStudyActivity(subjectCode: String, minutes: Long, solved: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/subjectProgress/$subjectCode"
        return try {
            requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("subjectProgress").document(subjectCode)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "studyMinutes" to FieldValue.increment(minutes.coerceAtLeast(0L)),
                        "questionsSolved" to FieldValue.increment(solved.coerceAtLeast(0L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val model = SubjectProgress(
                    userId = uid,
                    subjectCode = subjectCode,
                    completedChapters = emptyList(),
                    customChapters = emptyList(),
                    studyMinutes = minutes.coerceAtLeast(0L),
                    questionsSolved = solved.coerceAtLeast(0L)
                )
                docRef.set(model.toCreateMap()).await()
            }
            incrementStudyStats(minutes, solved)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBookAndChunks(
        book: StudyBook,
        chunks: List<BookChunk>
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val booksCollection = db.collection("users").document(uid).collection("books")
        val bookRef = booksCollection.document()
        val bookId = bookRef.id
        return try {
            requireUserId()
            val finalBook = book.copy(
                userId = uid,
                chunkCount = chunks.size.toLong()
            )
            bookRef.set(finalBook.toCreateMap()).await()

            val chunksCollection = db.collection("users").document(uid).collection("bookChunks")
            chunks.chunked(350).forEach { batchList ->
                val batch = db.batch()
                batchList.forEach { chunk ->
                    val chunkRef = chunksCollection.document()
                    val prepared = chunk.copy(userId = uid, bookId = bookId)
                    batch.set(chunkRef, prepared.toCreateMap())
                }
                batch.commit().await()
            }
            Result.success(bookId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, bookRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteBookAndChunks(bookId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/books/$bookId"
        return try {
            requireUserId()
            require(bookId.isNotBlank())
            val chunksSnap = db.collection("users").document(uid).collection("bookChunks")
                .whereEqualTo("bookId", bookId)
                .get()
                .await()
            chunksSnap.documents.chunked(350).forEach { docs ->
                val batch = db.batch()
                docs.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            db.collection("users").document(uid).collection("books").document(bookId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudyItem(item: SavedStudyItem): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val col = db.collection("users").document(uid).collection("savedItems")
        return try {
            requireUserId()
            if (item.id.isBlank()) {
                val docRef = col.document()
                val toSave = item.copy(userId = uid)
                docRef.set(toSave.toCreateMap()).await()
                Result.success(docRef.id)
            } else {
                val docRef = col.document(item.id)
                val updateMap = mapOf(
                    "subjectCode" to item.subjectCode.take(20),
                    "chapter" to item.chapter?.take(200)?.takeIf { it.isNotBlank() },
                    "title" to item.title.take(250).ifBlank { "Study Note" },
                    "question" to item.question?.take(4000)?.takeIf { it.isNotBlank() },
                    "content" to item.content.take(40000).ifBlank { "-" },
                    "sourceMode" to item.sourceMode?.take(40)?.takeIf { it.isNotBlank() },
                    "citations" to item.citations?.take(2000)?.takeIf { it.isNotBlank() },
                    "bookmarked" to item.bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }.mapValues { it.value!! }
                docRef.update(updateMap).await()
                Result.success(item.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, col.path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmarkSavedItem(itemId: String, bookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("savedItems").document(itemId)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "bookmarked" to bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedItem(itemId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("savedItems").document(itemId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveQuizResult(result: QuizResultRecord): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("quizResults").document()
        return try {
            requireUserId()
            docRef.set(result.copy(userId = uid).toCreateMap()).await()
            addSubjectStudyActivity(
                subjectCode = result.subjectCode,
                minutes = (result.durationSeconds / 60L).coerceAtLeast(1L),
                solved = result.questionCount
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordRecentActivity(section: String, subjectCode: String, title: String, preview: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("recentActivity").document()
        return try {
            requireUserId()
            val record = RecentActivityRecord(
                userId = uid,
                section = section,
                subjectCode = subjectCode,
                title = title,
                preview = preview
            )
            docRef.set(record.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("StudyRepository", "Failed to log activity", e)
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleFormulaBookmark(formulaId: String, subjectCode: String, currentlyBookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("bookmarkedFormulas").document(formulaId)
        return try {
            requireUserId()
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                val model = BookmarkedFormula(
                    userId = uid,
                    formulaId = formulaId,
                    subjectCode = subjectCode
                )
                docRef.set(model.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }
}

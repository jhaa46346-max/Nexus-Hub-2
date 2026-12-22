package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class NexusFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun favoriteDocId(url: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray(Charsets.UTF_8))
        return "fav_" + digest.take(16).joinToString("") { "%02x".format(it) }
    }

    private fun <T> observeCollection(
        collectionName: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$collectionName"
        emitAll(
            userDoc(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Real-time Observers ---

    fun observeProfile(): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeNotes(): Flow<List<NoteDoc>> = observeCollection("notes", NoteDoc::class.java)
    fun observeTasks(): Flow<List<TaskDoc>> = observeCollection("tasks", TaskDoc::class.java)
    fun observeHabits(): Flow<List<HabitDoc>> = observeCollection("habits", HabitDoc::class.java)
    fun observeFavorites(): Flow<List<FavoriteResourceDoc>> = observeCollection("favorites", FavoriteResourceDoc::class.java)
    fun observeAssignments(): Flow<List<AssignmentDoc>> = observeCollection("assignments", AssignmentDoc::class.java)
    fun observeAttendance(): Flow<List<AttendanceDoc>> = observeCollection("attendance", AttendanceDoc::class.java)
    fun observeInternships(): Flow<List<InternshipDoc>> = observeCollection("internships", InternshipDoc::class.java)

    // --- Profile ---

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        defaultMode: String = "Study"
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Student" }.take(120)
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "workspaceMode" to defaultMode.take(64),
                    "selectedSubField" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (email.isNotBlank()) {
                    payload["email"] = email.trim().take(200)
                }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDomainPreferences(workspaceMode: String, selectedSubField: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val cleanMode = workspaceMode.trim().ifBlank { "Study" }.take(64)
            val cleanField = selectedSubField.trim().take(100)
            ref.update(
                mapOf(
                    "workspaceMode" to cleanMode,
                    "selectedSubField" to cleanField,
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

    // --- Notes ---

    suspend fun addNote(title: String, content: String, notebook: String, pinned: Boolean = false): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotEmpty()) { "Note title cannot be empty." }
            val ref = userDoc(uid).collection("notes").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "content" to content.trim().take(20000),
                    "notebook" to notebook.trim().ifBlank { "Study" }.take(64),
                    "pinned" to pinned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setNotePinned(noteId: String, pinned: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank()) { "Note ID must not be blank." }
            val ref = userDoc(uid).collection("notes").document(noteId)
            path = ref.path
            ref.update(
                mapOf(
                    "pinned" to pinned,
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

    suspend fun deleteNote(noteId: String): Result<Unit> = deleteDocument("notes", noteId)

    // --- Tasks ---

    suspend fun addTask(
        title: String,
        description: String,
        deadline: String,
        priority: String,
        category: String,
        workspaceMode: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotEmpty()) { "Task title cannot be empty." }
            val safePriority = if (priority in setOf("High", "Medium", "Low")) priority else "Medium"
            val ref = userDoc(uid).collection("tasks").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "description" to description.trim().take(2000),
                    "deadline" to deadline.trim().take(100),
                    "priority" to safePriority,
                    "category" to category.trim().ifBlank { "Study" }.take(64),
                    "completed" to false,
                    "workspaceMode" to workspaceMode.trim().ifBlank { "Study" }.take(64),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setTaskCompleted(taskId: String, completed: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID must not be blank." }
            val ref = userDoc(uid).collection("tasks").document(taskId)
            path = ref.path
            ref.update(
                mapOf(
                    "completed" to completed,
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

    suspend fun deleteTask(taskId: String): Result<Unit> = deleteDocument("tasks", taskId)

    // --- Habits ---

    suspend fun addHabit(name: String, streak: Long = 0L): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/habits"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(150)
            require(cleanName.isNotEmpty()) { "Habit name cannot be empty." }
            val ref = userDoc(uid).collection("habits").document()
            path = ref.path
            ref.set(
                mapOf(
                    "name" to cleanName,
                    "completedDatesStr" to "",
                    "streak" to streak.coerceIn(0L, 100000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateHabitProgress(habitId: String, completedDatesStr: String, streak: Long): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/habits/$habitId"
        return try {
            val uid = requireUserId()
            require(habitId.isNotBlank()) { "Habit ID must not be blank." }
            val ref = userDoc(uid).collection("habits").document(habitId)
            path = ref.path
            ref.update(
                mapOf(
                    "completedDatesStr" to completedDatesStr.take(10000),
                    "streak" to streak.coerceIn(0L, 100000L),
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

    suspend fun deleteHabit(habitId: String): Result<Unit> = deleteDocument("habits", habitId)

    // --- Favorite Resources ---

    suspend fun addFavorite(url: String, title: String, category: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites"
        return try {
            val uid = requireUserId()
            val cleanUrl = url.trim().take(500)
            require(cleanUrl.isNotEmpty()) { "URL cannot be empty." }
            val docId = favoriteDocId(cleanUrl)
            val ref = userDoc(uid).collection("favorites").document(docId)
            path = ref.path
            ref.set(
                mapOf(
                    "url" to cleanUrl,
                    "title" to title.trim().ifBlank { cleanUrl }.take(150),
                    "category" to category.trim().ifBlank { "General" }.take(64),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFavoriteByUrl(url: String): Result<Unit> {
        val docId = favoriteDocId(url.trim())
        return deleteDocument("favorites", docId)
    }

    // --- Assignments ---

    suspend fun addAssignment(title: String, subject: String, deadline: String, completed: Boolean = false): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/assignments"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(200)
            val cleanSubject = subject.trim().take(120)
            require(cleanTitle.isNotEmpty() && cleanSubject.isNotEmpty()) { "Title and subject are required." }
            val ref = userDoc(uid).collection("assignments").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "subject" to cleanSubject,
                    "deadline" to deadline.trim().take(100),
                    "completed" to completed,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setAssignmentCompleted(assignmentId: String, completed: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/assignments/$assignmentId"
        return try {
            val uid = requireUserId()
            require(assignmentId.isNotBlank()) { "Assignment ID must not be blank." }
            val ref = userDoc(uid).collection("assignments").document(assignmentId)
            path = ref.path
            ref.update(
                mapOf(
                    "completed" to completed,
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

    suspend fun deleteAssignment(assignmentId: String): Result<Unit> = deleteDocument("assignments", assignmentId)

    // --- Attendance ---

    suspend fun addAttendance(subject: String, attended: Long = 0L, total: Long = 0L): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attendance"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(120)
            require(cleanSubject.isNotEmpty()) { "Subject name cannot be empty." }
            val safeAttended = attended.coerceIn(0L, 10000L)
            val safeTotal = total.coerceIn(safeAttended, 10000L)
            val ref = userDoc(uid).collection("attendance").document()
            path = ref.path
            ref.set(
                mapOf(
                    "subject" to cleanSubject,
                    "attended" to safeAttended,
                    "total" to safeTotal,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAttendanceCounts(attendanceId: String, attended: Long, total: Long): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attendance/$attendanceId"
        return try {
            val uid = requireUserId()
            require(attendanceId.isNotBlank()) { "Attendance ID must not be blank." }
            val safeAttended = attended.coerceIn(0L, 10000L)
            val safeTotal = total.coerceIn(safeAttended, 10000L)
            val ref = userDoc(uid).collection("attendance").document(attendanceId)
            path = ref.path
            ref.update(
                mapOf(
                    "attended" to safeAttended,
                    "total" to safeTotal,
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

    suspend fun deleteAttendance(attendanceId: String): Result<Unit> = deleteDocument("attendance", attendanceId)

    // --- Internships ---

    suspend fun addInternship(
        company: String,
        role: String,
        status: String,
        notes: String,
        appliedDate: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/internships"
        return try {
            val uid = requireUserId()
            val cleanCompany = company.trim().take(150)
            val cleanRole = role.trim().take(150)
            require(cleanCompany.isNotEmpty() && cleanRole.isNotEmpty()) { "Company and role are required." }
            val safeStatus = if (status in setOf("Applied", "Interviewing", "Offer", "Rejected")) status else "Applied"
            val ref = userDoc(uid).collection("internships").document()
            path = ref.path
            ref.set(
                mapOf(
                    "company" to cleanCompany,
                    "role" to cleanRole,
                    "status" to safeStatus,
                    "notes" to notes.trim().take(2000),
                    "appliedDate" to appliedDate.trim().take(64),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateInternshipStatus(applicationId: String, newStatus: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/internships/$applicationId"
        return try {
            val uid = requireUserId()
            require(applicationId.isNotBlank()) { "Application ID must not be blank." }
            val safeStatus = if (newStatus in setOf("Applied", "Interviewing", "Offer", "Rejected")) newStatus else "Applied"
            val ref = userDoc(uid).collection("internships").document(applicationId)
            path = ref.path
            ref.update(
                mapOf(
                    "status" to safeStatus,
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

    suspend fun deleteInternship(applicationId: String): Result<Unit> = deleteDocument("internships", applicationId)

    // --- Helper ---

    private suspend fun deleteDocument(collectionName: String, docId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collectionName/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank()) { "Document ID must not be blank." }
            val ref = userDoc(uid).collection(collectionName).document(docId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

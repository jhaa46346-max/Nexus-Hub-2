package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.AssignmentDoc
import com.example.data.AttendanceDoc
import com.example.data.EducationalDomains
import com.example.data.FavoriteResourceDoc
import com.example.data.HabitDoc
import com.example.data.InternshipDoc
import com.example.data.NexusFirestoreRepository
import com.example.data.NoteDoc
import com.example.data.TaskDoc
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class NexusViewModel(
    private val repository: NexusFirestoreRepository,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String
) : ViewModel() {

    private companion object {
        const val TAG = "NexusViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }

    // --- User Identity State ---
    private val _currentUser = MutableStateFlow(initialDisplayName.ifBlank { "Student" })
    val currentUser: StateFlow<String> = _currentUser.asStateFlow()

    private val _userEmail = MutableStateFlow(initialEmail)
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _authProvider = MutableStateFlow("Google")
    val authProvider: StateFlow<String> = _authProvider.asStateFlow()

    // --- Workspace Mode & Educational Domain Field ---
    private val _workspaceMode = MutableStateFlow("Study")
    val workspaceMode: StateFlow<String> = _workspaceMode.asStateFlow()

    private val _selectedSubField = MutableStateFlow("")
    val selectedSubField: StateFlow<String> = _selectedSubField.asStateFlow()

    // --- Universal Search ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // --- User-facing Error Banner / Snackbar ---
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    // --- Two-Tier Flow Error Unwrapping ---
    private fun <T> Flow<List<T>>.toUiStateFlow(label: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val notesState: StateFlow<UiState<List<NoteDoc>>> = repository.observeNotes().toUiStateFlow("notes")
    val tasksState: StateFlow<UiState<List<TaskDoc>>> = repository.observeTasks().toUiStateFlow("tasks")
    val habitsState: StateFlow<UiState<List<HabitDoc>>> = repository.observeHabits().toUiStateFlow("habits")
    val favoritesState: StateFlow<UiState<List<FavoriteResourceDoc>>> = repository.observeFavorites().toUiStateFlow("favorites")
    val assignmentsState: StateFlow<UiState<List<AssignmentDoc>>> = repository.observeAssignments().toUiStateFlow("assignments")
    val attendanceState: StateFlow<UiState<List<AttendanceDoc>>> = repository.observeAttendance().toUiStateFlow("attendance")
    val internshipsState: StateFlow<UiState<List<InternshipDoc>>> = repository.observeInternships().toUiStateFlow("internships")

    private fun <T> StateFlow<UiState<List<T>>>.toListFlow(): StateFlow<List<T>> =
        this.map { state -> if (state is UiState.Success) state.data else emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val notes: StateFlow<List<NoteDoc>> = notesState.toListFlow()
    val tasks: StateFlow<List<TaskDoc>> = tasksState.toListFlow()
    val habits: StateFlow<List<HabitDoc>> = habitsState.toListFlow()
    val favoriteResources: StateFlow<List<FavoriteResourceDoc>> = favoritesState.toListFlow()
    val assignments: StateFlow<List<AssignmentDoc>> = assignmentsState.toListFlow()
    val attendanceList: StateFlow<List<AttendanceDoc>> = attendanceState.toListFlow()
    val internshipApplications: StateFlow<List<InternshipDoc>> = internshipsState.toListFlow()

    // --- Pomodoro Timer State ---
    private val _pomodoroTimeLeft = MutableStateFlow(1500)
    val pomodoroTimeLeft: StateFlow<Int> = _pomodoroTimeLeft.asStateFlow()

    private val _pomodoroIsRunning = MutableStateFlow(false)
    val pomodoroIsRunning: StateFlow<Boolean> = _pomodoroIsRunning.asStateFlow()

    private val _pomodoroMode = MutableStateFlow("Work")
    val pomodoroMode: StateFlow<String> = _pomodoroMode.asStateFlow()

    private var pomodoroJob: Job? = null

    // --- AI Assistant Chat State ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                "Hi! I'm your Nexus Hub AI Assistant. Pick any of the 20 educational domains and ask me for a roadmap, revision plan, or study guide!",
                false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    init {
        // Ensure Firestore user profile exists and sync domain preferences
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName, initialEmail, _workspaceMode.value)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to initialize profile." }
        }
        viewModelScope.launch {
            repository.observeProfile()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing profile", firestoreError ?: error)
                }
                .collect { profile ->
                    if (profile != null) {
                        if (profile.displayName.isNotBlank()) _currentUser.value = profile.displayName
                        if (profile.email.isNotBlank()) _userEmail.value = profile.email
                        if (profile.workspaceMode.isNotBlank()) _workspaceMode.value = profile.workspaceMode
                        _selectedSubField.value = profile.selectedSubField
                    }
                }
        }
    }

    // --- Workspace Selector ---
    fun setWorkspaceMode(mode: String) {
        if (_workspaceMode.value != mode) {
            _workspaceMode.value = mode
            _selectedSubField.value = ""
            viewModelScope.launch {
                repository.updateDomainPreferences(mode, "")
                    .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Could not save domain." }
            }
        }
    }

    fun setSelectedSubField(field: String) {
        val next = if (_selectedSubField.value == field) "" else field
        _selectedSubField.value = next
        viewModelScope.launch {
            repository.updateDomainPreferences(_workspaceMode.value, next)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Could not save field." }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Note Actions ---
    fun createNote(title: String, content: String, notebook: String) {
        viewModelScope.launch {
            repository.addNote(title, content, notebook)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to save note." }
        }
    }

    fun togglePinNote(note: NoteDoc) {
        viewModelScope.launch {
            repository.setNotePinned(note.id, !note.pinned)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to update note." }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to delete note." }
        }
    }

    // --- Task Actions ---
    fun createTask(title: String, description: String, deadline: String, priority: String, category: String, mode: String) {
        viewModelScope.launch {
            repository.addTask(title, description, deadline, priority, category, mode)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to save task." }
        }
    }

    fun toggleTaskComplete(task: TaskDoc) {
        viewModelScope.launch {
            repository.setTaskCompleted(task.id, !task.completed)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to update task." }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to delete task." }
        }
    }

    // --- Habit Actions ---
    fun createHabit(name: String) {
        viewModelScope.launch {
            repository.addHabit(name)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to add habit." }
        }
    }

    fun toggleHabitToday(habit: HabitDoc, todayStr: String) {
        viewModelScope.launch {
            val dates = habit.completedDatesStr.split(",").filter { it.isNotBlank() }.toMutableList()
            val newStreak: Long
            if (dates.contains(todayStr)) {
                dates.remove(todayStr)
                newStreak = (habit.streak - 1L).coerceAtLeast(0L)
            } else {
                dates.add(todayStr)
                newStreak = habit.streak + 1L
            }
            repository.updateHabitProgress(habit.id, dates.joinToString(","), newStreak)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to update habit." }
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to delete habit." }
        }
    }

    // --- Favorite Resource Actions ---
    fun toggleFavoriteResource(url: String, title: String, category: String) {
        viewModelScope.launch {
            val exists = favoriteResources.value.any { it.url == url }
            val result = if (exists) {
                repository.removeFavoriteByUrl(url)
            } else {
                repository.addFavorite(url, title, category)
            }
            result.onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to update favorite." }
        }
    }

    // --- Assignment Actions ---
    fun createAssignment(title: String, subject: String, deadline: String) {
        viewModelScope.launch {
            repository.addAssignment(title, subject, deadline)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to add assignment." }
        }
    }

    fun toggleAssignmentComplete(assignment: AssignmentDoc) {
        viewModelScope.launch {
            repository.setAssignmentCompleted(assignment.id, !assignment.completed)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to update assignment." }
        }
    }

    fun deleteAssignment(id: String) {
        viewModelScope.launch {
            repository.deleteAssignment(id)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to delete assignment." }
        }
    }

    // --- Attendance Actions ---
    fun createAttendance(subject: String) {
        viewModelScope.launch {
            repository.addAttendance(subject)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to add subject." }
        }
    }

    fun incrementAttendance(attendance: AttendanceDoc, attended: Boolean) {
        viewModelScope.launch {
            val newAttended = if (attended) attendance.attended + 1L else attendance.attended
            repository.updateAttendanceCounts(attendance.id, newAttended, attendance.total + 1L)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to update attendance." }
        }
    }

    fun deleteAttendance(id: String) {
        viewModelScope.launch {
            repository.deleteAttendance(id)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to delete attendance." }
        }
    }

    // --- Internship Actions ---
    fun createInternshipApplication(company: String, role: String, status: String, notes: String, appliedDate: String) {
        viewModelScope.launch {
            repository.addInternship(company, role, status, notes, appliedDate)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to save application." }
        }
    }

    fun updateInternshipStatus(app: InternshipDoc, newStatus: String) {
        viewModelScope.launch {
            repository.updateInternshipStatus(app.id, newStatus)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to update status." }
        }
    }

    fun deleteInternshipApplication(id: String) {
        viewModelScope.launch {
            repository.deleteInternship(id)
                .onFailure { e -> _errorMessage.value = e.localizedMessage ?: "Failed to delete application." }
        }
    }

    // --- Pomodoro Timer ---
    fun startPomodoro() {
        if (_pomodoroIsRunning.value) return
        _pomodoroIsRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_pomodoroTimeLeft.value > 0) {
                delay(1000)
                _pomodoroTimeLeft.value -= 1
            }
            _pomodoroIsRunning.value = false
            if (_pomodoroMode.value == "Work") {
                _pomodoroMode.value = "Break"
                _pomodoroTimeLeft.value = 300
            } else {
                _pomodoroMode.value = "Work"
                _pomodoroTimeLeft.value = 1500
            }
        }
    }

    fun pausePomodoro() {
        _pomodoroIsRunning.value = false
        pomodoroJob?.cancel()
    }

    fun resetPomodoro() {
        pausePomodoro()
        _pomodoroTimeLeft.value = if (_pomodoroMode.value == "Work") 1500 else 300
    }

    fun setPomodoroDuration(minutes: Int) {
        pausePomodoro()
        _pomodoroTimeLeft.value = minutes * 60
    }

    // --- AI Chat ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        _chatMessages.value = _chatMessages.value + ChatMessage(text, true)
        _chatLoading.value = true

        viewModelScope.launch {
            val activeDomain = EducationalDomains.get(_workspaceMode.value)
            val fieldContext = if (_selectedSubField.value.isNotBlank()) " (Specialization: ${_selectedSubField.value})" else ""
            val systemPrompt = """
                You are the central AI Assistant for Nexus Hub.
                The user's current Educational Domain is: ${activeDomain.title}$fieldContext.
                Help them organize their notes, generate structured learning schedules, build roadmaps, or outline strategies tailored to ${activeDomain.title}.
                When generating a roadmap or exam schedule, structure it clearly using Markdown with emojis, bullet points, and headers.
                Keep responses concise, clear, and highly professional.
            """.trimIndent()

            val aiResponse = GeminiClient.generateContent(text, systemPrompt)
            _chatMessages.value = _chatMessages.value + ChatMessage(aiResponse, false)
            _chatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("Chat history cleared. How can I assist you with your educational domains today?", false)
        )
    }
}

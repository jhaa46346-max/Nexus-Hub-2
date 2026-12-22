package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Simple UI Chat Message helper
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class NexusViewModel(private val repository: NexusRepository) : ViewModel() {

    // --- Authentication State ---
    private val _isLoggedIn = MutableStateFlow(false) // Start logged out so user goes through login/signup
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow("Developer Student")
    val currentUser: StateFlow<String> = _currentUser.asStateFlow()

    private val _userEmail = MutableStateFlow("student@nexushub.dev")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _authProvider = MutableStateFlow("Email")
    val authProvider: StateFlow<String> = _authProvider.asStateFlow()

    private val _isTwoFactorEnabled = MutableStateFlow(true) // Enabled by default for advanced security demo
    val isTwoFactorEnabled: StateFlow<Boolean> = _isTwoFactorEnabled.asStateFlow()

    private val _twoFactorMethod = MutableStateFlow("SMS / Email OTP")
    val twoFactorMethod: StateFlow<String> = _twoFactorMethod.asStateFlow()

    // --- Workspace Mode & Educational Domain Field ---
    // Modes cover all EducationalDomains IDs (Study, School K-12, Engineering, Coding, AI & Data,
    // Cybersecurity, Medical, Science, Agriculture, Commerce, Management, Law, Arts & Humanities,
    // Design, Media, Teaching, Hospitality, Exams Prep, Placement, Freelancing)
    private val _workspaceMode = MutableStateFlow("Study")
    val workspaceMode: StateFlow<String> = _workspaceMode.asStateFlow()

    private val _selectedSubField = MutableStateFlow("")
    val selectedSubField: StateFlow<String> = _selectedSubField.asStateFlow()

    // --- Universal Search ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // --- Flow States from Room ---
    val notes: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = repository.allHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteResources: StateFlow<List<FavoriteResourceEntity>> = repository.favoriteResources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assignments: StateFlow<List<AssignmentEntity>> = repository.allAssignments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceList: StateFlow<List<AttendanceEntity>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val internshipApplications: StateFlow<List<InternshipApplicationEntity>> = repository.allInternshipApplications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Pomodoro Timer State ---
    private val _pomodoroTimeLeft = MutableStateFlow(1500) // 25 minutes default
    val pomodoroTimeLeft: StateFlow<Int> = _pomodoroTimeLeft.asStateFlow()

    private val _pomodoroIsRunning = MutableStateFlow(false)
    val pomodoroIsRunning: StateFlow<Boolean> = _pomodoroIsRunning.asStateFlow()

    private val _pomodoroMode = MutableStateFlow("Work") // "Work", "Break"
    val pomodoroMode: StateFlow<String> = _pomodoroMode.asStateFlow()

    private var pomodoroJob: Job? = null

    // --- AI Assistant Chat State ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("Hi! I'm your Nexus Hub AI Assistant, powered by Gemini 2.5 Pro. Ask me to generate a roadmap, revision plan, or help organize your workspace!", false)
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    init {
        // Pre-populate data on fresh install if empty
        viewModelScope.launch {
            notes.firstOrNull()?.let {
                if (it.isEmpty()) {
                    prepopulateDatabase()
                }
            }
        }
    }

    // --- Auth Actions ---
    fun login(email: String, name: String, provider: String = "Email") {
        _userEmail.value = email
        _currentUser.value = name.ifBlank { "User" }
        _authProvider.value = provider
        _isLoggedIn.value = true
    }

    fun setTwoFactorEnabled(enabled: Boolean) {
        _isTwoFactorEnabled.value = enabled
    }

    fun setTwoFactorMethod(method: String) {
        _twoFactorMethod.value = method
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    // --- Workspace Selector ---
    fun setWorkspaceMode(mode: String) {
        if (_workspaceMode.value != mode) {
            _workspaceMode.value = mode
            _selectedSubField.value = ""
        }
    }

    fun setSelectedSubField(field: String) {
        _selectedSubField.value = if (_selectedSubField.value == field) "" else field
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Note Actions ---
    fun createNote(title: String, content: String, notebook: String) {
        viewModelScope.launch {
            repository.insertNote(NoteEntity(title = title, content = content, notebook = notebook))
        }
    }

    fun togglePinNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch {
            repository.deleteNoteById(noteId)
        }
    }

    // --- Task Actions ---
    fun createTask(title: String, description: String, deadline: String, priority: String, category: String, mode: String) {
        viewModelScope.launch {
            repository.insertTask(
                TaskEntity(
                    title = title,
                    description = description,
                    deadline = deadline,
                    priority = priority,
                    category = category,
                    workspaceMode = mode
                )
            )
        }
    }

    fun toggleTaskComplete(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            repository.deleteTaskById(taskId)
        }
    }

    // --- Habit Actions ---
    fun createHabit(name: String) {
        viewModelScope.launch {
            repository.insertHabit(HabitEntity(name = name))
        }
    }

    fun toggleHabitToday(habit: HabitEntity, todayStr: String) {
        viewModelScope.launch {
            val dates = habit.completedDatesStr.split(",").filter { it.isNotBlank() }.toMutableList()
            val newDatesStr: String
            val newStreak: Int
            if (dates.contains(todayStr)) {
                dates.remove(todayStr)
                newStreak = (habit.streak - 1).coerceAtLeast(0)
            } else {
                dates.add(todayStr)
                newStreak = habit.streak + 1
            }
            newDatesStr = dates.joinToString(",")
            repository.updateHabit(habit.copy(completedDatesStr = newDatesStr, streak = newStreak))
        }
    }

    fun deleteHabit(habitId: Int) {
        viewModelScope.launch {
            repository.deleteHabitById(habitId)
        }
    }

    // --- Favorite Resource Actions ---
    fun toggleFavoriteResource(url: String, title: String, category: String) {
        viewModelScope.launch {
            val exists = favoriteResources.value.any { it.url == url }
            if (exists) {
                repository.deleteFavoriteResource(url)
            } else {
                repository.insertFavoriteResource(FavoriteResourceEntity(url, title, category))
            }
        }
    }

    // --- Assignment Actions ---
    fun createAssignment(title: String, subject: String, deadline: String) {
        viewModelScope.launch {
            repository.insertAssignment(AssignmentEntity(title = title, subject = subject, deadline = deadline))
        }
    }

    fun toggleAssignmentComplete(assignment: AssignmentEntity) {
        viewModelScope.launch {
            repository.updateAssignment(assignment.copy(isCompleted = !assignment.isCompleted))
        }
    }

    fun deleteAssignment(id: Int) {
        viewModelScope.launch {
            repository.deleteAssignmentById(id)
        }
    }

    // --- Attendance Actions ---
    fun createAttendance(subject: String) {
        viewModelScope.launch {
            repository.insertAttendance(AttendanceEntity(subject = subject, attended = 0, total = 0))
        }
    }

    fun incrementAttendance(attendance: AttendanceEntity, attended: Boolean) {
        viewModelScope.launch {
            val newAttended = if (attended) attendance.attended + 1 else attendance.attended
            repository.updateAttendance(attendance.copy(attended = newAttended, total = attendance.total + 1))
        }
    }

    fun deleteAttendance(id: Int) {
        viewModelScope.launch {
            repository.deleteAttendanceById(id)
        }
    }

    // --- Internship Actions ---
    fun createInternshipApplication(company: String, role: String, status: String, notes: String, appliedDate: String) {
        viewModelScope.launch {
            repository.insertInternshipApplication(
                InternshipApplicationEntity(
                    company = company,
                    role = role,
                    status = status,
                    notes = notes,
                    appliedDate = appliedDate
                )
            )
        }
    }

    fun updateInternshipStatus(app: InternshipApplicationEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateInternshipApplication(app.copy(status = newStatus))
        }
    }

    fun deleteInternshipApplication(id: Int) {
        viewModelScope.launch {
            repository.deleteInternshipApplicationById(id)
        }
    }

    // --- Pomodoro Action Implementations ---
    fun startPomodoro() {
        if (_pomodoroIsRunning.value) return
        _pomodoroIsRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_pomodoroTimeLeft.value > 0) {
                delay(1000)
                _pomodoroTimeLeft.value -= 1
            }
            // Toggle work/break mode automatically when finished
            _pomodoroIsRunning.value = false
            if (_pomodoroMode.value == "Work") {
                _pomodoroMode.value = "Break"
                _pomodoroTimeLeft.value = 300 // 5 minutes break
            } else {
                _pomodoroMode.value = "Work"
                _pomodoroTimeLeft.value = 1500 // 25 minutes work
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

    // --- AI Chat Actions ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(text, true)
        _chatMessages.value = _chatMessages.value + userMsg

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

            // Smart Integration: If user asks for tasks or schedules, dynamically suggest/add items if possible!
            checkForAutoActions(text, aiResponse)
        }
    }

    // Auto-create items based on Gemini response context
    private fun checkForAutoActions(userPrompt: String, aiResponse: String) {
        val lowerPrompt = userPrompt.lowercase()
        viewModelScope.launch {
            if (lowerPrompt.contains("operating system") || lowerPrompt.contains("exam")) {
                // Pre-create relevant tasks
                repository.insertTask(TaskEntity(title = "OS Exam Revision: Process Mgmt", description = "Revise Scheduling & Lifecycle", deadline = "2 days", priority = "High", category = "Study", workspaceMode = "Study"))
                repository.insertTask(TaskEntity(title = "OS Exam Revision: Memory Mgmt", description = "Revise Paging & Segmentation", deadline = "3 days", priority = "High", category = "Study", workspaceMode = "Study"))
            } else if (lowerPrompt.contains("full stack") || lowerPrompt.contains("developer")) {
                repository.insertTask(TaskEntity(title = "Milestone: Learn React & Tailwind", description = "Build standard workspace UI elements", deadline = "4 weeks", priority = "Medium", category = "Coding", workspaceMode = "Coding"))
                repository.insertTask(TaskEntity(title = "Milestone: Express APIs & MongoDB", description = "Configure local servers and databases", deadline = "8 weeks", priority = "High", category = "Coding", workspaceMode = "Coding"))
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("Chat history cleared. How can I assist you with your workspaces today?", false)
        )
    }

    // --- Database Prepopulation ---
    private suspend fun prepopulateDatabase() {
        // Standard Study notes
        repository.insertNote(NoteEntity(title = "Operating Systems Prep", content = "Important Qs:\n1. Process states: New, Ready, Running, Waiting, Terminated.\n2. Virtual Memory: Thrashing occurs when a process spends more time paging than executing.", notebook = "Exam prep", isPinned = true))
        repository.insertNote(NoteEntity(title = "Freelance Project Checklist", content = "- UI Design in Figma\n- Set up Git repo & issue board\n- Dockerize container services", notebook = "Freelancing", isPinned = false))

        // Standard Tasks for multiple modes
        repository.insertTask(TaskEntity(title = "Revise Process Scheduling", description = "Solve FCFS & Round Robin problems", deadline = "Tomorrow", priority = "High", category = "Study", workspaceMode = "Study"))
        repository.insertTask(TaskEntity(title = "Review TryHackMe Linux Room", description = "Complete privilege escalation walkthroughs", deadline = "3 days", priority = "Medium", category = "Cybersecurity", workspaceMode = "Cybersecurity"))
        repository.insertTask(TaskEntity(title = "Code DSA Linked Lists", description = "Practice reverse, middle, & cycle detections", deadline = "Today", priority = "High", category = "Coding", workspaceMode = "Coding"))
        repository.insertTask(TaskEntity(title = "Draft Upwork Proposal", description = "Write custom pitch for AI development request", deadline = "5 days", priority = "Low", category = "Freelancing", workspaceMode = "Freelancing"))

        // Standard Habits
        repository.insertHabit(HabitEntity(name = "1 Hour LeetCode", streak = 5))
        repository.insertHabit(HabitEntity(name = "Read Documentation", streak = 2))

        // Standard Resource Favorites
        repository.insertFavoriteResource(FavoriteResourceEntity("https://github.com", "GitHub", "Development"))
        repository.insertFavoriteResource(FavoriteResourceEntity("https://leetcode.com", "LeetCode", "Learning"))

        // Standard Assignments
        repository.insertAssignment(AssignmentEntity(title = "Computer Networks Lab 3", subject = "Computer Networks", deadline = "12-07-2026", isCompleted = false))
        repository.insertAssignment(AssignmentEntity(title = "Database Normalization Qs", subject = "DBMS", deadline = "15-07-2026", isCompleted = true))

        // Standard Attendance entries
        repository.insertAttendance(AttendanceEntity(subject = "Operating Systems", attended = 15, total = 18))
        repository.insertAttendance(AttendanceEntity(subject = "Software Engineering", attended = 12, total = 12))
        repository.insertAttendance(AttendanceEntity(subject = "Network Security", attended = 14, total = 16))

        // Standard Internship Applications
        repository.insertInternshipApplication(InternshipApplicationEntity(company = "Google", role = "Software Engineering Intern", status = "Interviewing", notes = "Round 2 technical coding interview scheduled for next Monday.", appliedDate = "2026-06-25"))
        repository.insertInternshipApplication(InternshipApplicationEntity(company = "Microsoft", role = "Cloud Developer Intern", status = "Applied", notes = "Submitted resume through university portal.", appliedDate = "2026-07-01"))
    }
}

// --- Factory for ViewModel Injection ---

class NexusViewModelFactory(private val repository: NexusRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NexusViewModel::class.java)) {
            return NexusViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

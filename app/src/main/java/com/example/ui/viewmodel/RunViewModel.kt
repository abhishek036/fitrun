package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.Content
import com.example.data.api.GeminiClient
import com.example.data.api.Part
import com.example.data.db.RunEntity
import com.example.data.model.LiveRunStats
import com.example.data.model.UserProfile
import com.example.data.repository.ClubChallenge
import com.example.data.repository.CommunityPost
import com.example.data.repository.RunRepository
import com.example.data.repository.UserRepository
import com.example.data.service.TrackingManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CoachMessage(
    val sender: String, // "user" or "coach"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class RunViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RunRepository(application)

    // --- DB Data Streams ---
    val allRuns: StateFlow<List<RunEntity>> = repository.allRuns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personalRecords: StateFlow<Map<String, String>> = repository.personalRecordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val totalDistanceMeters: StateFlow<Double> = repository.totalDistanceMeters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalDurationMillis: StateFlow<Long> = repository.totalDurationMillis
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val totalRunCount: StateFlow<Int> = repository.totalRunCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Active GPS Tracker Stream ---
    val liveStats: StateFlow<LiveRunStats> = TrackingManager.liveStats

    // --- Social Community Streams ---
    val userProfile: StateFlow<UserProfile> = UserRepository.userProfile
    val communityPosts: StateFlow<List<CommunityPost>> = UserRepository.communityPosts
    val challenges: StateFlow<List<ClubChallenge>> = UserRepository.challenges

    // --- AI Coach Chat States ---
    private val _chatMessages = MutableStateFlow<List<CoachMessage>>(
        listOf(
            CoachMessage(
                sender = "coach",
                text = "Hey Champion! I'm Coach Aura, your AI Running Coach. 🏃‍♂️💨\n\nAsk me anything about running posture, pacing goals, hydration, or race prep. I can analyze your RunFit history and give you custom elite plans!"
            )
        )
    )
    val chatMessages: StateFlow<List<CoachMessage>> = _chatMessages.asStateFlow()

    private val _isCoachThinking = MutableStateFlow(false)
    val isCoachThinking: StateFlow<Boolean> = _isCoachThinking.asStateFlow()

    // --- Settings States ---
    private val _useMetricUnits = MutableStateFlow(true)
    val useMetricUnits: StateFlow<Boolean> = _useMetricUnits.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    // --- Saved state indicator for new runs ---
    private val _showSaveSuccessToast = MutableStateFlow<String?>(null)
    val showSaveSuccessToast: StateFlow<String?> = _showSaveSuccessToast.asStateFlow()

    // --- Authentication States ---
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isGuestMode = MutableStateFlow(false)
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    fun login(username: String, isGuest: Boolean) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            kotlinx.coroutines.delay(1200) // Realistic secure dynamic load
            if (isGuest) {
                UserRepository.loginUser("Guest Adventurer", isGuest = true)
                _isGuestMode.value = true
                _isLoggedIn.value = true // Either guest or credentials lets you enter the main app! But we also keep isGuestMode separate to show distinct badge in settings profile!
            } else {
                UserRepository.loginUser(username.ifBlank { "Arena Champion" }, isGuest = false)
                _isLoggedIn.value = true
                _isGuestMode.value = false
            }
            _isAuthLoading.value = false
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _isGuestMode.value = false
        UserRepository.logout()
    }

    // --- Actions ---

    fun startRun() {
        TrackingManager.startTracking(getApplication())
    }

    fun pauseRun() {
        TrackingManager.pauseTracking(getApplication())
    }

    fun resumeRun() {
        TrackingManager.resumeTracking(getApplication())
    }

    fun stopAndSaveRun(runTitle: String) {
        viewModelScope.launch {
            val id = TrackingManager.stopAndSaveRun(getApplication(), runTitle)
            if (id > 0) {
                _showSaveSuccessToast.value = "Run saved to local database!"
            } else {
                _showSaveSuccessToast.value = "Run discarded (too short)"
            }
        }
    }

    fun clearSaveSuccessToast() {
        _showSaveSuccessToast.value = null
    }

    fun discardRun() {
        TrackingManager.discardRun(getApplication())
    }

    fun toggleMetricUnits() {
        _useMetricUnits.value = !_useMetricUnits.value
    }

    fun triggerOfflineSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            val syncedCount = repository.triggerServerSync()
            _showSaveSuccessToast.value = "Synced $syncedCount runs to remote cloud!"
            _isSyncing.value = false
        }
    }

    fun toggleLike(postId: String) {
        UserRepository.toggleLikePost(postId)
    }

    fun addComment(postId: String, text: String) {
        UserRepository.addComment(postId, text)
    }

    fun toggleChallenge(challengeId: String) {
        UserRepository.toggleChallengeEnrollment(challengeId)
    }

    fun deleteRun(run: RunEntity) {
        viewModelScope.launch {
            repository.deleteRun(run)
        }
    }

    // --- Chat Coaching Engine ---
    fun askCoach(userQuestion: String) {
        if (userQuestion.isBlank()) return
        
        val userMsg = CoachMessage(sender = "user", text = userQuestion)
        _chatMessages.update { it + userMsg }
        
        viewModelScope.launch {
            _isCoachThinking.value = true
            
            // Build rich context from user history to feed into Gemini!
            val historySummary = buildHistorySummary()
            val systemInstructions = """
                You are Coach Aura, a highly motivational elite running coach at RunFit. 
                Your purpose is to analyze the runner's stats, history, and questions, and give professional, crisp, encouraging training plans, run postures, pacing splits, hydration advice, or race-day nutrition.
                Always write in bullet points and use runner terms like CADENCE, PR, ZONE 2, AEROBIC BASE. 
                Keep responses punchy, conversational, and highly athletic. Never speak like a standard AI assistant.
                
                USER PROFILE CONTEXT:
                - Level: ${userProfile.value.fitnessLevel}
                - Weekly Distance Goal: ${userProfile.value.weeklyGoalKm} km
                - Current Streak: ${userProfile.value.streakDays} days
                - Total Saved Runs: ${allRuns.value.size} runs
                
                $historySummary
            """.trimIndent()

            // Prepare history messages
            val chatHistory = _chatMessages.value.dropLast(1).map { msg ->
                Content(parts = listOf(Part(text = msg.text)))
            }

            // Fire API call
            val coachResponse = GeminiClient.askCoach(
                prompt = userQuestion,
                chatHistory = chatHistory,
                systemPrompt = systemInstructions
            )

            val coachMsg = CoachMessage(sender = "coach", text = coachResponse)
            _chatMessages.update { it + coachMsg }
            _isCoachThinking.value = false
        }
    }

    private fun buildHistorySummary(): String {
        val runs = allRuns.value
        if (runs.isEmpty()) {
            return "No runs saved yet in the user run history database. Advise them to complete their first track run!"
        }
        val sb = StringBuilder()
        sb.append("Run History Database content:\n")
        runs.take(5).forEachIndexed { index, run ->
            sb.append("- Run ${index + 1}: Distance: ${String.format("%.2f km", run.distanceMeters / 1000.0)}, Duration: ${run.durationMillis / 60000} mins, Pace: ${String.format("%.2f min/km", run.avgPaceMinutesPerKm)}\n")
        }
        return sb.toString()
    }
}

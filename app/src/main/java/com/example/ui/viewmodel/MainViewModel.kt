package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.ChatMessage
import com.example.data.database.ClientReview
import com.example.data.database.WorkerProfile
import com.example.data.database.WorkerRepository
import com.example.data.database.WorkerReviewOfClient
import com.example.data.database.Job
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    object Landing : Screen
    object Home : Screen
    data class ProfileDetail(val workerId: Int) : Screen
    data class Chat(val workerId: Int, val clientName: String, val workerName: String, val senderIsWorker: Boolean) : Screen
    object RegisterWorker : Screen
    object ClientReviewHub : Screen
    object HirerMenu : Screen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WorkerRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = WorkerRepository(database.workerDao())
        
        // Seed database if empty
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // Navigation State
    var currentScreen by mutableStateOf<Screen>(Screen.Landing)
        private set

    fun navigateTo(screen: Screen) {
        currentScreen = screen
    }

    // Mode State: "Client" or "Gig Worker"
    var isWorkerMode by mutableStateOf(false)
        private set

    fun toggleUserMode() {
        isWorkerMode = !isWorkerMode
        // When toggling mode, go back to landing page
        navigateTo(Screen.Landing)
    }

    fun updateWorkerMode(isWorker: Boolean) {
        isWorkerMode = isWorker
    }

    // Client/User Info
    var activeClientName by mutableStateOf("Thomas Miller")
        private set

    var activeClientUsername by mutableStateOf("thomas_miller")
        private set

    var activeClientPhone by mutableStateOf("+60 12-345 6789")
        private set

    var isClientRegistered by mutableStateOf(false)
        private set

    fun updateClientName(name: String) {
        if (name.isNotBlank()) {
            activeClientName = name
        }
    }

    fun registerClient(name: String, username: String, phone: String) {
        activeClientName = name
        activeClientUsername = username
        activeClientPhone = phone
        isClientRegistered = true
    }

    // Logged in worker profile (if any)
    var loggedInWorkerId by mutableStateOf<Int?>(null)
        private set

    fun loginWorker(workerId: Int) {
        loggedInWorkerId = workerId
    }

    fun logoutWorker() {
        loggedInWorkerId = null
    }

    // Search and Category Filters
    var searchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf("All") // "All", "Plumbing", "Electrical", "Carpentry", "HVAC", "General Repair"

    val categories = listOf(
        "All",
        "Babysitting",
        "Carpentry",
        "Elderly care",
        "Electrical",
        "Gardening",
        "General construction work",
        "General Repair",
        "Housekeeping",
        "HVAC",
        "Massage therapist",
        "Painting",
        "Personal transporter",
        "Pet Sitting",
        "Plumbing",
        "Swimming instructor",
        "Tutoring"
    )

    // Worker Profiles Flow
    val allWorkers: StateFlow<List<WorkerProfile>> = repository.allWorkers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered Workers Flow
    val filteredWorkers: StateFlow<List<WorkerProfile>> = combine(
        repository.allWorkers,
        MutableStateFlow(0) // Dummy trigger for local changes
    ) { workers, _ ->
        workers.filter { worker ->
            val matchesCategory = selectedCategory == "All" || worker.category.split(",").map { it.trim() }.any { it.equals(selectedCategory, ignoreCase = true) }
            val matchesSearch = searchQuery.isBlank() || 
                    worker.name.contains(searchQuery, ignoreCase = true) ||
                    worker.skillsAndCertifications.contains(searchQuery, ignoreCase = true) ||
                    worker.description.contains(searchQuery, ignoreCase = true) ||
                    worker.location.contains(searchQuery, ignoreCase = true) ||
                    worker.state.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // All Client Reviews of workers
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getReviewsForWorker(workerId: Int): StateFlow<List<ClientReview>> {
        return repository.getReviewsForWorker(workerId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // Google-style reviews left for clients
    val clientReviews: StateFlow<List<WorkerReviewOfClient>> = repository.allWorkerReviewsOfClients
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // View tracking
    fun incrementWorkerProfileViews(workerId: Int) {
        viewModelScope.launch {
            repository.incrementViews(workerId)
        }
    }

    // Engagement tracking
    fun incrementWorkerProfileEngagements(workerId: Int) {
        viewModelScope.launch {
            repository.incrementEngagements(workerId)
        }
    }

    // Private Chats State
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getChatMessages(chatSessionId: String): StateFlow<List<ChatMessage>> {
        return repository.getMessagesForSession(chatSessionId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // Get individual worker by ID Flow
    fun getWorkerById(workerId: Int): StateFlow<WorkerProfile?> {
        return repository.getWorkerById(workerId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    }

    // Active Chat inquiries flow for Worker Dashboard
    val allChatMessages: StateFlow<List<ChatMessage>> = combine(
        repository.allWorkers,
        MutableStateFlow(0)
    ) { _, _ ->
        emptyList<ChatMessage>() // Fallback
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Sending message
    fun sendChatMessage(
        chatSessionId: String,
        senderName: String,
        receiverName: String,
        messageText: String
    ) {
        if (messageText.isBlank()) return
        viewModelScope.launch {
            val message = ChatMessage(
                chatSessionId = chatSessionId,
                senderName = senderName,
                receiverName = receiverName,
                messageText = messageText
            )
            repository.insertChatMessage(message)
        }
    }

    // Submitting review of a worker (by a client)
    fun submitClientReview(workerId: Int, reviewerName: String, rating: Int, comment: String) {
        viewModelScope.launch {
            val review = ClientReview(
                workerId = workerId,
                reviewerName = reviewerName,
                rating = rating,
                comment = comment
            )
            repository.insertClientReview(review)
        }
    }

    // Submitting review of a client (by a worker)
    fun submitWorkerReviewOfClient(clientName: String, workerName: String, rating: Int, comment: String) {
        viewModelScope.launch {
            val review = WorkerReviewOfClient(
                clientName = clientName,
                workerName = workerName,
                rating = rating,
                comment = comment
            )
            repository.insertWorkerReviewOfClient(review)
        }
    }

    // --- Job/Contract Flow & Methods ---

    val allJobs: StateFlow<List<Job>> = repository.getAllJobs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getJobForWorkerAndClient(workerId: Int, clientName: String): StateFlow<Job?> {
        return repository.getJobByWorkerAndClientFlow(workerId, clientName)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    }

    fun startJob(workerId: Int, workerName: String, clientName: String, category: String) {
        viewModelScope.launch {
            val job = Job(
                workerId = workerId,
                workerName = workerName,
                clientName = clientName,
                status = "ACTIVE",
                category = category,
                timestamp = System.currentTimeMillis()
            )
            repository.insertJob(job)
        }
    }

    fun completeJob(jobId: Int) {
        viewModelScope.launch {
            val job = repository.getJobById(jobId)
            if (job != null) {
                repository.updateJob(
                    job.copy(
                        status = "COMPLETED",
                        completionTimestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun submitJobReview(jobId: Int, workerId: Int, reviewerName: String, rating: Int, comment: String) {
        viewModelScope.launch {
            val job = repository.getJobById(jobId)
            if (job != null) {
                submitClientReview(workerId, reviewerName, rating, comment)
                repository.updateJob(
                    job.copy(
                        status = "RATED",
                        rating = rating,
                        feedback = comment
                    )
                )
            }
        }
    }

    // Registration Temp State
    var regName by mutableStateOf("")
    var regUsername by mutableStateOf("")
    var regPhone by mutableStateOf("")
    var regCategory by mutableStateOf("Babysitting")
    var regSkillLevel by mutableStateOf("Basic")
    var regNationality by mutableStateOf("Malaysian")
    var regDescription by mutableStateOf("")
    var regSkillsAndCertifications by mutableStateOf("")
    var regLocation by mutableStateOf("")
    var regState by mutableStateOf("")
    var regAvailability by mutableStateOf("")
    var regFacePhotoPath by mutableStateOf<String?>(null)
    var regIdPhotoPath by mutableStateOf<String?>(null)
    
    // OTP verification simulation variables
    var generatedOTP by mutableStateOf("")
    var otpVerified by mutableStateOf(false)
    var isSendingOTP by mutableStateOf(false)
    var isVerifyingOTP by mutableStateOf(false)
    var otpEntered by mutableStateOf("")
    var showOtpDialog by mutableStateOf(false)

    // Complete registration
    fun completeRegistration(onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            val worker = WorkerProfile(
                name = regName,
                phone = regPhone,
                category = regCategory,
                description = regDescription,
                skillsAndCertifications = regSkillsAndCertifications,
                location = regLocation,
                availability = regAvailability,
                profilePictureUrl = regFacePhotoPath,
                verificationPhotoUrl = regIdPhotoPath,
                isVerified = true, // Set verified true since they provided ID and OTP
                viewsCount = 0,
                engagementsCount = 0,
                ratingSum = 0f,
                ratingCount = 0,
                skillLevel = regSkillLevel,
                nationality = regNationality,
                state = regState,
                username = regUsername
            )
            val newId = repository.insertWorker(worker).toInt()
            loginWorker(newId)
            // Reset registration fields
            resetRegistrationForm()
            onSuccess(newId)
        }
    }

    fun resetRegistrationForm() {
        regName = ""
        regUsername = ""
        regPhone = ""
        regCategory = "Babysitting"
        regSkillLevel = "Basic"
        regNationality = "Malaysian"
        regDescription = ""
        regSkillsAndCertifications = ""
        regLocation = ""
        regState = ""
        regAvailability = ""
        regFacePhotoPath = null
        regIdPhotoPath = null
        generatedOTP = ""
        otpVerified = false
        otpEntered = ""
        showOtpDialog = false
    }

    // Helper to generate a random 4 digit code and simulate SMS sending
    fun sendVerificationOTP() {
        if (regPhone.isBlank()) return
        isSendingOTP = true
        viewModelScope.launch {
            // Simulate brief delay
            kotlinx.coroutines.delay(1000)
            val code = (1000..9999).random().toString()
            generatedOTP = code
            isSendingOTP = false
            showOtpDialog = true
        }
    }

    fun verifyEnteredOTP(): Boolean {
        isVerifyingOTP = true
        return if (otpEntered == generatedOTP) {
            otpVerified = true
            isVerifyingOTP = false
            showOtpDialog = false
            true
        } else {
            isVerifyingOTP = false
            false
        }
    }
}

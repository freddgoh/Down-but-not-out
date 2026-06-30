package com.example.data.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class WorkerRepository(private val workerDao: WorkerDao) {

    val allWorkers: Flow<List<WorkerProfile>> = workerDao.getAllWorkers()
    val allWorkerReviewsOfClients: Flow<List<WorkerReviewOfClient>> = workerDao.getAllWorkerReviewsOfClients()

    fun getWorkerById(id: Int): Flow<WorkerProfile?> = workerDao.getWorkerByIdFlow(id)

    suspend fun getWorkerByIdDirect(id: Int): WorkerProfile? = workerDao.getWorkerById(id)

    fun getReviewsForWorker(workerId: Int): Flow<List<ClientReview>> = workerDao.getReviewsForWorker(workerId)

    fun getMessagesForSession(chatSessionId: String): Flow<List<ChatMessage>> = workerDao.getMessagesForSession(chatSessionId)

    suspend fun insertWorker(worker: WorkerProfile): Long = workerDao.insertWorker(worker)

    suspend fun updateWorker(worker: WorkerProfile) = workerDao.updateWorker(worker)

    suspend fun incrementViews(id: Int) = workerDao.incrementViews(id)

    suspend fun incrementEngagements(id: Int) = workerDao.incrementEngagements(id)

    suspend fun addWorkerRating(id: Int, rating: Float) = workerDao.addWorkerRating(id, rating)

    suspend fun insertClientReview(review: ClientReview) {
        workerDao.insertClientReview(review)
        workerDao.addWorkerRating(review.workerId, review.rating.toFloat())
    }

    suspend fun insertWorkerReviewOfClient(review: WorkerReviewOfClient) = workerDao.insertWorkerReviewOfClient(review)

    suspend fun insertChatMessage(message: ChatMessage) = workerDao.insertChatMessage(message)

    suspend fun seedDatabaseIfEmpty() {
        // No fictitious entries are seeded.
    }

    fun getAllJobs(): Flow<List<Job>> = workerDao.getAllJobs()
    fun getJobsForClient(clientName: String): Flow<List<Job>> = workerDao.getJobsForClient(clientName)
    fun getJobByWorkerAndClientFlow(workerId: Int, clientName: String): Flow<Job?> = workerDao.getJobByWorkerAndClientFlow(workerId, clientName)
    suspend fun getJobByWorkerAndClient(workerId: Int, clientName: String): Job? = workerDao.getJobByWorkerAndClient(workerId, clientName)
    suspend fun insertJob(job: Job): Long = workerDao.insertJob(job)
    suspend fun updateJob(job: Job) = workerDao.updateJob(job)
    suspend fun getJobById(id: Int): Job? = workerDao.getJobById(id)
}

package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    // Workers
    @Query("SELECT * FROM worker_profiles ORDER BY ratingSum / CASE WHEN ratingCount = 0 THEN 1 ELSE ratingCount END DESC")
    fun getAllWorkers(): Flow<List<WorkerProfile>>

    @Query("SELECT * FROM worker_profiles WHERE id = :id")
    fun getWorkerByIdFlow(id: Int): Flow<WorkerProfile?>

    @Query("SELECT * FROM worker_profiles WHERE id = :id")
    suspend fun getWorkerById(id: Int): WorkerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: WorkerProfile): Long

    @Update
    suspend fun updateWorker(worker: WorkerProfile)

    @Query("UPDATE worker_profiles SET viewsCount = viewsCount + 1 WHERE id = :id")
    suspend fun incrementViews(id: Int)

    @Query("UPDATE worker_profiles SET engagementsCount = engagementsCount + 1 WHERE id = :id")
    suspend fun incrementEngagements(id: Int)

    @Query("UPDATE worker_profiles SET ratingSum = ratingSum + :rating, ratingCount = ratingCount + 1 WHERE id = :id")
    suspend fun addWorkerRating(id: Int, rating: Float)

    // Client Reviews (rating a worker)
    @Query("SELECT * FROM client_reviews WHERE workerId = :workerId ORDER BY timestamp DESC")
    fun getReviewsForWorker(workerId: Int): Flow<List<ClientReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClientReview(review: ClientReview)

    // Worker Reviews of Clients (rating a client)
    @Query("SELECT * FROM worker_reviews_of_clients ORDER BY timestamp DESC")
    fun getAllWorkerReviewsOfClients(): Flow<List<WorkerReviewOfClient>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkerReviewOfClient(review: WorkerReviewOfClient)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE chatSessionId = :chatSessionId ORDER BY timestamp ASC")
    fun getMessagesForSession(chatSessionId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    // Jobs/Contracts
    @Query("SELECT * FROM jobs ORDER BY timestamp DESC")
    fun getAllJobs(): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE clientName = :clientName ORDER BY timestamp DESC")
    fun getJobsForClient(clientName: String): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE workerId = :workerId AND clientName = :clientName LIMIT 1")
    fun getJobByWorkerAndClientFlow(workerId: Int, clientName: String): Flow<Job?>

    @Query("SELECT * FROM jobs WHERE workerId = :workerId AND clientName = :clientName LIMIT 1")
    suspend fun getJobByWorkerAndClient(workerId: Int, clientName: String): Job?

    @Query("SELECT * FROM jobs WHERE id = :id")
    suspend fun getJobById(id: Int): Job?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: Job): Long

    @Update
    suspend fun updateJob(job: Job)
}

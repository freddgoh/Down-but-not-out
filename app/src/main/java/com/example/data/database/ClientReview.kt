package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "client_reviews")
data class ClientReview(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workerId: Int,
    val reviewerName: String,
    val rating: Int, // 1-5 stars
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "worker_reviews_of_clients")
data class WorkerReviewOfClient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val workerName: String,
    val rating: Int, // 1-5 stars
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

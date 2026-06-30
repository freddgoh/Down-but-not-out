package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class Job(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workerId: Int,
    val workerName: String,
    val clientName: String,
    val status: String, // "PENDING", "ACTIVE", "COMPLETED"
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val completionTimestamp: Long? = null,
    val rating: Int? = null,
    val feedback: String? = null
)

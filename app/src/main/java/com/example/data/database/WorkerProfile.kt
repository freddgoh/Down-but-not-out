package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "worker_profiles")
data class WorkerProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val category: String, // Plumbing, Electrical, Carpentry, HVAC, General Repair
    val description: String,
    val skillsAndCertifications: String,
    val location: String,
    val availability: String,
    val profilePictureUrl: String? = null,
    val verificationPhotoUrl: String? = null,
    val isVerified: Boolean = false,
    val viewsCount: Int = 0,
    val engagementsCount: Int = 0,
    val ratingSum: Float = 0f,
    val ratingCount: Int = 0,
    val skillLevel: String = "Basic",
    val nationality: String = "Malaysian",
    val state: String = "",
    val username: String = ""
) {
    val averageRating: Float
        get() = if (ratingCount > 0) ratingSum / ratingCount else 0f
}

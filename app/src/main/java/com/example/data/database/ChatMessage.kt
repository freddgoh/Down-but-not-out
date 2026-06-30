package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatSessionId: String, // format: "worker_{workerId}_client_{clientName}"
    val senderName: String,
    val receiverName: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

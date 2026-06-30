package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.theme.KejuLogo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: MainViewModel,
    workerId: Int,
    clientName: String,
    workerName: String,
    senderIsWorker: Boolean,
    onBack: () -> Unit
) {
    val chatSessionId = remember(workerId, clientName) { "worker_${workerId}_client_${clientName}" }
    val messagesFlow = remember(chatSessionId) { viewModel.getChatMessages(chatSessionId) }
    val messages by messagesFlow.collectAsState(initial = emptyList())

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var typedMessage by remember { mutableStateOf("") }
    var isPartnerTyping by remember { mutableStateOf(false) }

    val jobFlow = remember(workerId, clientName) { viewModel.getJobForWorkerAndClient(workerId, clientName) }
    val job by jobFlow.collectAsState(initial = null)

    val workerFlow = remember(workerId) { viewModel.getWorkerById(workerId) }
    val worker by workerFlow.collectAsState(initial = null)

    var ratingSelected by remember { mutableStateOf(5) }
    var feedbackComment by remember { mutableStateOf("") }

    // Scroll to bottom when messages list size changes
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Interactive Predefined Quick Suggestions Chips
    val suggestions = if (!senderIsWorker) {
        listOf(
            "What is your typical hourly rate?",
            "Are you free to stop by tomorrow?",
            "Can you give me a rough price quote?",
            "Do you offer emergency 24/7 service?"
        )
    } else {
        listOf(
            "I can stop by at 3 PM today.",
            "Yes, I have all the proper tools.",
            "My standard rate is $65/hr.",
            "Can you send a photo of the area?"
        )
    }

    fun handleSendMessage(text: String) {
        if (text.isBlank()) return
        val sender = if (senderIsWorker) workerName else clientName
        val receiver = if (senderIsWorker) clientName else workerName

        viewModel.sendChatMessage(
            chatSessionId = chatSessionId,
            senderName = sender,
            receiverName = receiver,
            messageText = text
        )
        typedMessage = ""

        // Simulate smart worker reply if client sends a message
        if (!senderIsWorker) {
            coroutineScope.launch {
                delay(1200) // typing wait simulation
                isPartnerTyping = true
                delay(1500) // active writing delay
                isPartnerTyping = false

                val responsePool = when {
                    text.contains("rate", ignoreCase = true) || text.contains("price", ignoreCase = true) || text.contains("cost", ignoreCase = true) -> listOf(
                        "I typically quote by job size, but my general rate starts around $65/hr. Let's arrange a brief visit to inspect details!",
                        "Every job is unique! If you share a few details or pictures, I'll happily write up a free estimated quote.",
                        "Standard service calls are flat-rate depending on parts. I promise clear, upfront pricing before starting!"
                    )
                    text.contains("free", ignoreCase = true) || text.contains("available", ignoreCase = true) || text.contains("tomorrow", ignoreCase = true) || text.contains("today", ignoreCase = true) -> listOf(
                        "Yes, my schedule is flexible tomorrow! Let me know if morning (9 AM - 11 AM) or afternoon works better.",
                        "I am wrapping up another project close by and can stop by your location in about 2 hours if that works!",
                        "My availability is open! Let's schedule a brief call or direct visit to get this sorted out."
                    )
                    else -> listOf(
                        "Got your message! I'm gather my toolbag right now. Let's lock in an inspection time.",
                        "Thanks for reaching out! Yes, I specialize in exactly this kind of trade support. Let's coordinate details.",
                        "Perfect. Send over any pictures if you can, and I will draft a quick summary of what we need!"
                    )
                }

                viewModel.sendChatMessage(
                    chatSessionId = chatSessionId,
                    senderName = workerName,
                    receiverName = clientName,
                    messageText = responsePool.random()
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (if (senderIsWorker) clientName else workerName).take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (senderIsWorker) clientName else workerName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (isPartnerTyping) "typing..." else "Active Secure Chat",
                                fontSize = 11.sp,
                                color = if (isPartnerTyping) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    KejuLogo(
                        logoSize = 45.dp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    IconButton(onClick = { /* Simulated call */ }) {
                        Icon(Icons.Default.Phone, contentDescription = "Simulate Phone Call", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Private security indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Shield SECURE",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "End-to-End Private Box: Only the 2 of you can view these messages.",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // Job Status / Contract Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("job_status_card"),
                colors = CardDefaults.cardColors(
                    containerColor = when (job?.status) {
                        "ACTIVE" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        "COMPLETED" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                        "RATED" -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = when (job?.status) {
                        "ACTIVE" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        "COMPLETED" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
                        "RATED" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (job?.status) {
                                    "ACTIVE" -> Icons.Default.Schedule
                                    "COMPLETED", "RATED" -> Icons.Default.CheckCircle
                                    else -> Icons.Default.Handyman
                                },
                                contentDescription = "Job Icon",
                                tint = when (job?.status) {
                                    "ACTIVE" -> MaterialTheme.colorScheme.primary
                                    "COMPLETED" -> MaterialTheme.colorScheme.tertiary
                                    "RATED" -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (job?.status) {
                                    "ACTIVE" -> "Active Job In Progress"
                                    "COMPLETED" -> "Job Marked as Completed!"
                                    "RATED" -> "Job Completed & Reviewed"
                                    else -> "Service Booking Status"
                                },
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Short status text
                        Text(
                            text = when (job?.status) {
                                "ACTIVE" -> "ACTIVE"
                                "COMPLETED" -> "COMPLETED"
                                "RATED" -> "RATED"
                                else -> "NO BOOKING"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when (job?.status) {
                                "ACTIVE" -> MaterialTheme.colorScheme.primary
                                "COMPLETED" -> MaterialTheme.colorScheme.tertiary
                                "RATED" -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.outline
                            },
                            modifier = Modifier
                                .background(
                                    color = when (job?.status) {
                                        "ACTIVE" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                        "COMPLETED" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f)
                                        "RATED" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                                    },
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (job == null) {
                        Text(
                            text = if (!senderIsWorker) {
                                "Need ${workerName ?: "this worker"} to start on your ${worker?.category ?: "requested"} job? Open a service project to track completion and submit your official star rating."
                            } else {
                                "No active service project has been opened by $clientName yet. They will hire you to begin tracking."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!senderIsWorker) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val cat = worker?.category?.split(",")?.firstOrNull()?.trim() ?: "General Repair"
                                    viewModel.startJob(workerId, workerName, clientName, cat)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("hire_worker_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Handyman, contentDescription = "Hire Icon", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hire $workerName Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    } else if (job?.status == "ACTIVE") {
                        Text(
                            text = "Project: ${job?.category} service requested by $clientName.\nStarted on ${SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US).format(Date(job!!.timestamp))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                        if (!senderIsWorker) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    viewModel.completeJob(job!!.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("complete_job_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Complete Icon", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mark Job as Complete", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        } else {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Waiting for the client to mark the job as complete.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (job?.status == "COMPLETED") {
                        if (!senderIsWorker) {
                            Text(
                                text = "This job is finished! Share a star-rating and feedback below to help other users make informed decisions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Star-rating selector
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(5) { index ->
                                    val rating = index + 1
                                    val isSelected = rating <= ratingSelected
                                    IconButton(
                                        onClick = { ratingSelected = rating },
                                        modifier = Modifier.size(44.dp).testTag("chat_select_star_$rating")
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Default.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "$rating Star",
                                            tint = Color(0xFFFFD700),
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = feedbackComment,
                                onValueChange = { feedbackComment = it },
                                label = { Text("Write your review comment...") },
                                placeholder = { Text("How was the service, behavior, and final quality?") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .testTag("chat_feedback_input"),
                                maxLines = 2,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    val finalComment = if (feedbackComment.isBlank()) "Excellent work done on time!" else feedbackComment
                                    viewModel.submitJobReview(
                                        jobId = job!!.id,
                                        workerId = workerId,
                                        reviewerName = clientName,
                                        rating = ratingSelected,
                                        comment = finalComment
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("submit_job_review_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Submit Review", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "Job completed on ${job?.completionTimestamp?.let { SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(it)) } ?: "recently"}. Waiting for client to rate and leave a review.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (job?.status == "RATED") {
                        Column {
                            Text(
                                text = "Thank you for the feedback! Your review of $workerName is published under your profile.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(5) { index ->
                                    Icon(
                                        imageVector = if (index < (job?.rating ?: 5)) Icons.Default.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "Star",
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "(${job?.rating ?: 5} Stars)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (!job?.feedback.isNullOrBlank()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "\"${job?.feedback}\"",
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(8.dp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Message display list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("chat_messages_list"),
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Chat,
                                    contentDescription = "New Private Consultation",
                                    tint = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    "Consultation Started",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "All communications are encrypted and kept strictly confidential.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.outline,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(messages) { message ->
                        val isCurrentUserSender = if (senderIsWorker) {
                            message.senderName == workerName
                        } else {
                            message.senderName == clientName
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isCurrentUserSender) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isCurrentUserSender) 16.dp else 2.dp,
                                    bottomEnd = if (isCurrentUserSender) 2.dp else 16.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrentUserSender)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = message.messageText,
                                        color = if (isCurrentUserSender) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 14.sp,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
                                    Text(
                                        text = timeFormat.format(Date(message.timestamp)),
                                        color = (if (isCurrentUserSender) Color.White else MaterialTheme.colorScheme.outline).copy(alpha = 0.7f),
                                        fontSize = 9.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Partner Typing Indicator simulated
                if (isPartnerTyping) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "$workerName is typing...",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick suggestion chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(suggestions) { text ->
                    SuggestionChip(
                        onClick = { handleSendMessage(text) },
                        label = { Text(text, fontSize = 11.sp) },
                        modifier = Modifier.testTag("suggestion_chip_${text.take(15).lowercase().replace(" ", "_")}")
                    )
                }
            }

            // Persistent Chat Box Input row at bottom
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(0.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = typedMessage,
                        onValueChange = { typedMessage = it },
                        placeholder = { Text("Write private message...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text_field"),
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (typedMessage.isNotBlank()) {
                                handleSendMessage(typedMessage)
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .size(44.dp)
                            .testTag("chat_send_message_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

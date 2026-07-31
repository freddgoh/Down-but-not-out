package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import com.example.ui.theme.KejuLogo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(
    viewModel: MainViewModel,
    workerId: Int,
    onBack: () -> Unit,
    onNavigateToChat: (Int, String, String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val workerFlow = remember(workerId) { viewModel.getWorkerById(workerId) }
    val worker by workerFlow.collectAsState(initial = null)

    val reviewsFlow = remember(workerId) { viewModel.getReviewsForWorker(workerId) }
    val reviews by reviewsFlow.collectAsState(initial = emptyList())

    val jobFlow = remember(workerId, viewModel.activeClientName) { viewModel.getJobForWorkerAndClient(workerId, viewModel.activeClientName) }
    val job by jobFlow.collectAsState(initial = null)

    val scrollState = rememberScrollState()

    // Form inputs for leaving review
    var reviewerName by remember { mutableStateOf("") }
    var ratingSelected by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    var showReviewForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Provider Profile", fontWeight = FontWeight.Bold)
                        KejuLogo(logoSize = 50.dp, modifier = Modifier.padding(end = 8.dp))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        if (worker == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading worker details...", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            val currentWorker = worker!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            ) {
                // 1. Profile Header Hero
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        val initial = currentWorker.name.take(1).uppercase()
                        val primaryCategory = currentWorker.category.split(",").firstOrNull()?.trim() ?: ""
                        val avatarBgColor = when (primaryCategory) {
                            "Plumbing" -> Color(0xFF2196F3)
                            "Electrical" -> Color(0xFFFFC107)
                            "Carpentry" -> Color(0xFF8D6E63)
                            "HVAC" -> Color(0xFF00BCD4)
                            "General Repair" -> Color(0xFFE91E63)
                            "Housekeeping" -> Color(0xFF9C27B0)
                            "Babysitting" -> Color(0xFFFF5722)
                            "Gardening" -> Color(0xFF4CAF50)
                            "General construction work" -> Color(0xFF607D8B)
                            "Elderly care" -> Color(0xFF3F51B5)
                            "Tutoring" -> Color(0xFF009688)
                            "Pet Sitting" -> Color(0xFFFF5252)
                            "Painting" -> Color(0xFFFF9800)
                            "Personal transporter" -> Color(0xFF795548)
                            "Massage therapist" -> Color(0xFFE040FB)
                            "Swimming instructor" -> Color(0xFF00796B)
                            else -> Color(0xFF4CAF50)
                        }

                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(avatarBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 32.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentWorker.name,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (currentWorker.isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Partner",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        if (currentWorker.username.isNotEmpty()) {
                            Text(
                                text = "@${currentWorker.username}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Text(
                            text = currentWorker.category.uppercase(),
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // 5 Star Average Rating display
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            repeat(5) { index ->
                                val starRating = currentWorker.averageRating
                                val fillIcon = if (index < starRating.toInt()) Icons.Default.Star else Icons.Outlined.StarBorder
                                Icon(
                                    imageVector = fillIcon,
                                    contentDescription = "Star",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (currentWorker.ratingCount > 0)
                                    String.format(Locale.US, "%.1f (%d reviews)", currentWorker.averageRating, currentWorker.ratingCount)
                                else
                                    "No reviews yet",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 2. Metrics Tracker Stats
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Visibility, contentDescription = "Views", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${currentWorker.viewsCount}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text("Profile Views", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(MaterialTheme.colorScheme.outlineVariant))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Chat, contentDescription = "Chats", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${currentWorker.engagementsCount}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text("Chats Initiated", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(MaterialTheme.colorScheme.outlineVariant))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (currentWorker.isVerified) "Secured" else "Pending",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (currentWorker.isVerified) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                        )
                        Text("Face ID & SMS Checked", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    // 3. Info Details (Location, Availability, Contact)
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Service Particulars", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Location Scope", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    val displayLocation = if (currentWorker.state.isNotEmpty()) "${currentWorker.state}, ${currentWorker.location}" else currentWorker.location
                                    Text(displayLocation, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, contentDescription = "Phone", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Verified Contact", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    Text(currentWorker.phone, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "Skill Level", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Skill Level", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    Text(currentWorker.skillLevel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Language, contentDescription = "Nationality", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Nationality", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    Text(currentWorker.nationality, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    // 4. Bio & Qualifications
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Worker Bio", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentWorker.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Credentials & Certifications", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = currentWorker.skillsAndCertifications,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }

                    // CTA to Chat if not reviewing self
                    if (viewModel.loggedInWorkerId != currentWorker.id) {
                        job?.let { activeJob ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_job_status_banner"),
                                colors = CardDefaults.cardColors(
                                    containerColor = when (activeJob.status) {
                                        "ACTIVE" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        "COMPLETED" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                                    }
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    when (activeJob.status) {
                                        "ACTIVE" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                        "COMPLETED" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (activeJob.status) {
                                            "ACTIVE" -> Icons.Default.Schedule
                                            "COMPLETED" -> Icons.Default.CheckCircle
                                            else -> Icons.Default.Star
                                        },
                                        contentDescription = "Job Status Icon",
                                        tint = when (activeJob.status) {
                                            "ACTIVE" -> MaterialTheme.colorScheme.primary
                                            "COMPLETED" -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.secondary
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = when (activeJob.status) {
                                            "ACTIVE" -> "🟢 Active Project ongoing with ${currentWorker.name}"
                                            "COMPLETED" -> "👋 Job completed! Tap below to leave your rating & review."
                                            "RATED" -> "⭐ You rated this job: ${activeJob.rating} stars"
                                            else -> "Project status: ${activeJob.status}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                viewModel.incrementWorkerProfileEngagements(currentWorker.id)
                                onNavigateToChat(
                                    currentWorker.id,
                                    viewModel.activeClientName,
                                    currentWorker.name,
                                    false // sender is Client
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("initiate_chat_button")
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Send Chat Message")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Initiate Consultation Chat", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                    }

                    // 5. Google-style reviews list
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reviews & Ratings",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (viewModel.loggedInWorkerId != currentWorker.id) {
                            Text(
                                text = if (showReviewForm) "Cancel" else "Rate service",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { showReviewForm = !showReviewForm }
                                    .padding(4.dp)
                                    .testTag("rate_service_toggle")
                            )
                        }
                    }

                    // Collapsible Add review form
                    AnimatedVisibility(visible = showReviewForm) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Write a Google-Style Review", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = reviewerName,
                                    onValueChange = { reviewerName = it },
                                    label = { Text("Your Name") },
                                    modifier = Modifier.fillMaxWidth().testTag("reviewer_name_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Rating: 5-Stars", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    repeat(5) { index ->
                                        val rating = index + 1
                                        val isSelected = rating <= ratingSelected
                                        IconButton(
                                            onClick = { ratingSelected = rating },
                                            modifier = Modifier.size(36.dp).testTag("select_star_$rating")
                                        ) {
                                            Icon(
                                                imageVector = if (isSelected) Icons.Default.Star else Icons.Outlined.StarBorder,
                                                contentDescription = "$rating Star",
                                                tint = Color(0xFFFFD700),
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = reviewComment,
                                    onValueChange = { reviewComment = it },
                                    label = { Text("Review description") },
                                    placeholder = { Text("How was their punctuality, cost, and overall competence?") },
                                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("review_comment_input"),
                                    maxLines = 3
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        if (reviewerName.isBlank() || reviewComment.isBlank()) {
                                            Toast.makeText(context, "Please fill out reviewer name and details.", Toast.LENGTH_SHORT).show()
                                        } else {
                                            viewModel.submitClientReview(
                                                workerId = currentWorker.id,
                                                reviewerName = reviewerName,
                                                rating = ratingSelected,
                                                comment = reviewComment
                                            )
                                            Toast.makeText(context, "Review submitted! Rating updated.", Toast.LENGTH_SHORT).show()
                                            // Reset & collapse
                                            reviewerName = ""
                                            ratingSelected = 5
                                            reviewComment = ""
                                            showReviewForm = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("submit_review_button")
                                ) {
                                    Text("Post Review")
                                }
                            }
                        }
                    }

                    // Review item listings
                    if (reviews.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No reviews written for this worker yet.", color = MaterialTheme.colorScheme.outline)
                        }
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        reviews.forEach { review ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(review.reviewerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
                                        Text(dateFormat.format(Date(review.timestamp)), fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                    }

                                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                        repeat(5) { index ->
                                            Icon(
                                                imageVector = if (index < review.rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                                contentDescription = "Star",
                                                tint = Color(0xFFFFD700),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = review.comment,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

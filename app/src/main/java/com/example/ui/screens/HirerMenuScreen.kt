package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import com.example.ui.theme.KejuLogo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HirerMenuScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Choose a Service", fontWeight = FontWeight.Bold)
                        KejuLogo(logoSize = 50.dp, modifier = Modifier.padding(end = 8.dp))
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("hirer_menu_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Description Header
            Text(
                text = "What kind of help do you need?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Select a specific category below to locate verified, high-quality blue-collar workers who can complete your project.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Search Bar option inside Menu
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.searchQuery = it },
                placeholder = { Text("Search by name, skills, location...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hirer_menu_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Category Cards
            val categoriesWithDescriptions = listOf(
                Triple("Babysitting", Icons.Default.ChildCare, "Trusted child care, feeding, playtime, homework assistance, safety"),
                Triple("Carpentry", Icons.Default.Construction, "Custom cabinets, wood frames, decks, shelves, woodworking"),
                Triple("Elderly care", Icons.Default.Elderly, "Companion care, medicine reminders, grocery shopping, mobility help"),
                Triple("Electrical", Icons.Default.FlashOn, "Home rewiring, smart devices, lighting, EV charges"),
                Triple("Gardening", Icons.Default.Grass, "Lawn mowing, flower planting, hedge trimming, garden maintenance"),
                Triple("General construction work", Icons.Default.Engineering, "Structural framing, brickwork, concrete mixing, renovation help"),
                Triple("General Repair", Icons.Default.Handyman, "Drywall patch, wall painting, desk assembly, shelf mounting"),
                Triple("Housekeeping", Icons.Default.CleaningServices, "Residential cleaning, dusting, laundry, deep cleaning services"),
                Triple("HVAC", Icons.Default.AcUnit, "Heaters, AC recharges, seasonal maintenance, air ducts"),
                Triple("Massage therapist", Icons.Default.Spa, "Therapeutic massage, muscle relaxation, stress relief, wellness treatments"),
                Triple("Painting", Icons.Default.FormatPaint, "Interior & exterior wall painting, trim work, wallpaper removal"),
                Triple("Personal transporter", Icons.Default.DirectionsCar, "Courier delivery, ride sharing, package transport, private driving"),
                Triple("Pet Sitting", Icons.Default.Pets, "Dog walking, cat sitting, overnight boarding, animal feeding & playtime"),
                Triple("Plumbing", Icons.Default.Build, "Leak detection, kitchen/bathroom pipes, heaters, drains"),
                Triple("Swimming instructor", Icons.Default.Pool, "Swimming lessons, water safety training, stroke correction for all ages"),
                Triple("Tutoring", Icons.Default.School, "Academic coaching, exam preparation, math, science, language lessons"),
                Triple("All", Icons.Default.Groups, "View all registered gig workers across disciplines")
            )

            categoriesWithDescriptions.forEach { (catName, icon, descText) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.selectedCategory = catName
                            onNavigateToHome()
                        }
                        .testTag("hirer_menu_category_${catName.lowercase().replace(" ", "_")}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (catName == "All") {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        }
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = if (catName == "All") {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    if (catName == "All") MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    else MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = "$catName Icon",
                                tint = if (catName == "All") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = catName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = descText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Go to category",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

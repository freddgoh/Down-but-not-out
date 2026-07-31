package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import com.example.ui.theme.KejuLogo
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HirerMenuScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (!viewModel.isClientRegistered) "Client Register" else "Choose a Service",
                            fontWeight = FontWeight.Bold
                        )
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
        if (!viewModel.isClientRegistered) {
            var clientName by remember { mutableStateOf("") }
            var clientUsername by remember { mutableStateOf("") }
            var clientPhone by remember { mutableStateOf("") }

            var otpSent by remember { mutableStateOf(false) }
            var generatedOtp by remember { mutableStateOf("") }
            var otpEntered by remember { mutableStateOf("") }
            var isSendingOtp by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Welcome to direct sourcing!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Please take a brief moment to register your client profile. A quick simulated OTP will verify your phone number to prevent spam.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = clientName,
                            onValueChange = { clientName = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Face, contentDescription = "Face Icon") },
                            modifier = Modifier.fillMaxWidth().testTag("client_reg_name_input"),
                            singleLine = true,
                            enabled = !otpSent
                        )

                        OutlinedTextField(
                            value = clientUsername,
                            onValueChange = { clientUsername = it.trim().lowercase() },
                            label = { Text("Username") },
                            leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = "Username Icon") },
                            placeholder = { Text("e.g. thomas_miller") },
                            modifier = Modifier.fillMaxWidth().testTag("client_reg_username_input"),
                            singleLine = true,
                            enabled = !otpSent
                        )

                        OutlinedTextField(
                            value = clientPhone,
                            onValueChange = { clientPhone = it },
                            label = { Text("Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone Icon") },
                            placeholder = { Text("+60 12-345 6789") },
                            modifier = Modifier.fillMaxWidth().testTag("client_reg_phone_input"),
                            singleLine = true,
                            enabled = !otpSent
                        )

                        if (otpSent) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Simulated verification code dispatched:",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "OTP Verification Code: $generatedOtp",
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }

                            OutlinedTextField(
                                value = otpEntered,
                                onValueChange = { otpEntered = it },
                                label = { Text("Enter OTP Code") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock Icon") },
                                placeholder = { Text("Type the code above") },
                                modifier = Modifier.fillMaxWidth().testTag("client_reg_otp_input"),
                                singleLine = true
                            )
                        }
                    }
                }

                if (!otpSent) {
                    Button(
                        onClick = {
                            if (clientName.isBlank() || clientUsername.isBlank() || clientPhone.isBlank()) {
                                Toast.makeText(context, "Please fill in all registration fields.", Toast.LENGTH_SHORT).show()
                            } else {
                                isSendingOtp = true
                                coroutineScope.launch {
                                    kotlinx.coroutines.delay(800)
                                    generatedOtp = (1000..9999).random().toString()
                                    isSendingOtp = false
                                    otpSent = true
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("client_reg_send_otp_button"),
                        enabled = !isSendingOtp
                    ) {
                        if (isSendingOtp) {
                            Text("Sending SMS...")
                        } else {
                            Text("Register & Send OTP Code", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                otpSent = false
                                otpEntered = ""
                            },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Text("Reset")
                        }

                        Button(
                            onClick = {
                                if (otpEntered == generatedOtp) {
                                    viewModel.registerClient(clientName, clientUsername, clientPhone)
                                    Toast.makeText(context, "Welcome, $clientName! Registration complete.", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Incorrect OTP. Please check the code in the banner.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1.5f)
                                .height(50.dp)
                                .testTag("client_reg_verify_otp_button")
                        ) {
                            Text("Verify & Start", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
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
}

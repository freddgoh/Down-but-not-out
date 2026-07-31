package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import com.example.ui.theme.KejuLogo

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegisterWorkerScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) } // 1: Particulars, 2: Skills/Certs, 3: ID Verification, 4: OTP Verification
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Local state for dropdown expansion
    var categoryExpanded by remember { mutableStateOf(false) }
    var skillLevelExpanded by remember { mutableStateOf(false) }
    var nationalityExpanded by remember { mutableStateOf(false) }
    var stateExpanded by remember { mutableStateOf(false) }

    val defaultCountry = remember {
        countriesList.find { it.code == "MY" } ?: countriesList.first()
    }
    var selectedCountry by remember { mutableStateOf(defaultCountry) }
    var localPhoneInput by remember { mutableStateOf("") }

    // Synchronize initial phone value if ViewModel is populated
    LaunchedEffect(Unit) {
        if (viewModel.regPhone.isNotBlank()) {
            val matchingCountry = countriesList.find { viewModel.regPhone.startsWith(it.dialCode) }
            if (matchingCountry != null) {
                selectedCountry = matchingCountry
                localPhoneInput = viewModel.regPhone.substring(matchingCountry.dialCode.length)
            } else {
                localPhoneInput = viewModel.regPhone
            }
        }
    }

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
                            text = "Become a Verified Partner",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        KejuLogo(logoSize = 50.dp, modifier = Modifier.padding(end = 8.dp))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (step > 1) {
                            step--
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (step == 1) {
                        var countryMenuExpanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(
                                onClick = { countryMenuExpanded = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                            ) {
                                Text(selectedCountry.flagEmoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(selectedCountry.code, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Country", modifier = Modifier.size(16.dp))
                            }
                            DropdownMenu(
                                expanded = countryMenuExpanded,
                                onDismissRequest = { countryMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 320.dp)
                            ) {
                                countriesList.forEach { country ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(country.flagEmoji, fontSize = 18.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(country.name, style = MaterialTheme.typography.bodyMedium)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("(${country.dialCode})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                            }
                                        },
                                        onClick = {
                                            selectedCountry = country
                                            val clean = localPhoneInput.replace(Regex("[^0-9]"), "")
                                            viewModel.regPhone = country.dialCode + clean
                                            countryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        ) {
            // Steps indicator header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    "Profile" to 1,
                    "Expertise" to 2,
                    "Security ID" to 3,
                    "OTP Code" to 4
                ).forEach { (label, num) ->
                    val isActive = step == num
                    val isDone = step > num
                    val tint = when {
                        isActive -> MaterialTheme.colorScheme.primary
                        isDone -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(tint.copy(alpha = if (isActive) 0.15f else 0.1f))
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = tint,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Done",
                                    tint = tint,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Text(
                                    text = num.toString(),
                                    color = tint,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                when (step) {
                    1 -> {
                        Text(
                            text = "Primary Particulars",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Enter your primary details so clients know who they are contacting and how to source your skills.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = viewModel.regName,
                                    onValueChange = { viewModel.regName = it },
                                    label = { Text("Full Name") },
                                    leadingIcon = { Icon(Icons.Default.Face, "Name Icon") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reg_name_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = viewModel.regUsername,
                                    onValueChange = { viewModel.regUsername = it.trim().lowercase() },
                                    label = { Text("Username (for advertising)") },
                                    leadingIcon = { Icon(Icons.Default.AlternateEmail, "Username Icon") },
                                    placeholder = { Text("e.g. john_doe") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reg_username_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = localPhoneInput,
                                    onValueChange = { newValue ->
                                        if (newValue.all { it.isDigit() || it == ' ' || it == '-' }) {
                                            localPhoneInput = newValue
                                            val clean = newValue.replace(Regex("[^0-9]"), "")
                                            viewModel.regPhone = selectedCountry.dialCode + clean
                                        }
                                    },
                                    label = { Text("Phone Number") },
                                    leadingIcon = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(start = 12.dp, end = 8.dp)
                                        ) {
                                            Text(selectedCountry.flagEmoji, fontSize = 20.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(selectedCountry.dialCode, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    },
                                    placeholder = { Text(selectedCountry.phonePlaceholder) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reg_phone_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                val selectedCategories = remember(viewModel.regCategory) {
                                    if (viewModel.regCategory.isBlank()) {
                                        emptySet<String>()
                                    } else {
                                        viewModel.regCategory.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
                                    }
                                }

                                Text(
                                    text = "Trade Categories (Select all that apply)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Text(
                                    text = "Choose one or multiple categories to display your diverse skills.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val categories = listOf(
                                        "Babysitting",
                                        "Carpentry",
                                        "Elderly care",
                                        "Electrical",
                                        "Gardening",
                                        "General construction work",
                                        "General Repair",
                                        "Housekeeping",
                                        "HVAC",
                                        "Massage therapist",
                                        "Painting",
                                        "Personal transporter",
                                        "Pet Sitting",
                                        "Plumbing",
                                        "Swimming instructor",
                                        "Tutoring"
                                    )
                                    categories.forEach { selectionOption ->
                                        val isSelected = selectedCategories.contains(selectionOption)
                                        val icon = when (selectionOption) {
                                            "Babysitting" -> Icons.Default.ChildCare
                                            "Carpentry" -> Icons.Default.Construction
                                            "Elderly care" -> Icons.Default.Elderly
                                            "Electrical" -> Icons.Default.FlashOn
                                            "Gardening" -> Icons.Default.Grass
                                            "General construction work" -> Icons.Default.Engineering
                                            "General Repair" -> Icons.Default.Handyman
                                            "Housekeeping" -> Icons.Default.CleaningServices
                                            "HVAC" -> Icons.Default.AcUnit
                                            "Massage therapist" -> Icons.Default.Spa
                                            "Painting" -> Icons.Default.FormatPaint
                                            "Personal transporter" -> Icons.Default.DirectionsCar
                                            "Pet Sitting" -> Icons.Default.Pets
                                            "Plumbing" -> Icons.Default.Build
                                            "Swimming instructor" -> Icons.Default.Pool
                                            "Tutoring" -> Icons.Default.School
                                            else -> Icons.Default.Handyman
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    val newSelected = if (isSelected) {
                                                        selectedCategories - selectionOption
                                                    } else {
                                                        selectedCategories + selectionOption
                                                    }
                                                    viewModel.regCategory = newSelected.sorted().joinToString(", ")
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                                .testTag("reg_category_chip_${selectionOption.lowercase().replace(" ", "_")}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Default.Check else icon,
                                                    contentDescription = selectionOption,
                                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                           else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = selectionOption,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                           else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                ExposedDropdownMenuBox(
                                    expanded = skillLevelExpanded,
                                    onExpandedChange = { skillLevelExpanded = !skillLevelExpanded }
                                ) {
                                    OutlinedTextField(
                                        readOnly = true,
                                        value = viewModel.regSkillLevel,
                                        onValueChange = {},
                                        label = { Text("Skill Level") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = skillLevelExpanded) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Star, "Skill Level Icon")
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                            .testTag("reg_skill_level_input")
                                    )
                                    ExposedDropdownMenu(
                                        expanded = skillLevelExpanded,
                                        onDismissRequest = { skillLevelExpanded = false }
                                    ) {
                                        val skillLevels = listOf("Basic", "Intermediate", "Advanced")
                                        skillLevels.forEach { selectionOption ->
                                            DropdownMenuItem(
                                                text = { Text(selectionOption) },
                                                onClick = {
                                                    viewModel.regSkillLevel = selectionOption
                                                    skillLevelExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                ExposedDropdownMenuBox(
                                    expanded = nationalityExpanded,
                                    onExpandedChange = { nationalityExpanded = !nationalityExpanded }
                                ) {
                                    OutlinedTextField(
                                        readOnly = true,
                                        value = viewModel.regNationality,
                                        onValueChange = {},
                                        label = { Text("Nationality") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = nationalityExpanded) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Language, "Nationality Icon")
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                            .testTag("reg_nationality_input")
                                    )
                                    ExposedDropdownMenu(
                                        expanded = nationalityExpanded,
                                        onDismissRequest = { nationalityExpanded = false }
                                    ) {
                                        val nationalities = listOf(
                                            "Malaysian",
                                            "Indonesian",
                                            "Bangladeshi",
                                            "Myanmarese",
                                            "Nepalese",
                                            "Filipino",
                                            "Others"
                                        )
                                        nationalities.forEach { selectionOption ->
                                            DropdownMenuItem(
                                                text = { Text(selectionOption) },
                                                onClick = {
                                                    viewModel.regNationality = selectionOption
                                                    nationalityExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Country's States Dropdown Menu
                                val statesForCountry = when (viewModel.regNationality) {
                                    "Malaysian" -> listOf(
                                        "Johor", "Kedah", "Kelantan", "Kuala Lumpur", "Labuan", "Melaka", 
                                        "Negeri Sembilan", "Pahang", "Penang", "Perak", "Perlis", "Putrajaya", 
                                        "Sabah", "Sarawak", "Selangor", "Terengganu"
                                    )
                                    "Indonesian" -> listOf(
                                        "Bali", "Banten", "Bengkulu", "Gorontalo", "Jakarta", "Jambi", 
                                        "West Java", "Central Java", "East Java", "West Kalimantan", "South Kalimantan", 
                                        "Central Kalimantan", "East Kalimantan", "North Kalimantan", "Lampung", 
                                        "Maluku", "North Maluku", "Aceh", "Papua", "Riau", "West Sulawesi", 
                                        "South Sulawesi", "Central Sulawesi", "North Sulawesi", "Southeast Sulawesi", 
                                        "West Sumatra", "South Sumatra", "North Sumatra"
                                    )
                                    "Bangladeshi" -> listOf(
                                        "Barisal", "Chittagong", "Dhaka", "Khulna", "Mymensingh", "Rajshahi", "Rangpur", "Sylhet"
                                     )
                                    "Myanmarese" -> listOf(
                                        "Ayeyarwady", "Bago", "Chin", "Kachin", "Kayah", "Kayin", "Magway", 
                                        "Mandalay", "Mon", "Rakhine", "Sagaing", "Shan", "Tanintharyi", "Yangon"
                                    )
                                    "Nepalese" -> listOf(
                                        "Bagmati", "Gandaki", "Karnali", "Koshi", "Lumbini", "Madhesh", "Sudurpashchim"
                                    )
                                    "Filipino" -> listOf(
                                        "Metro Manila", "Ilocos", "Cagayan Valley", "Central Luzon", "Calabarzon", 
                                        "Mimaropa", "Bicol", "Western Visayas", "Central Visayas", "Eastern Visayas", 
                                        "Zamboanga Peninsula", "Northern Mindanao", "Davao", "Soccsksargen", "Caraga", 
                                        "Bangsamoro", "Cordillera"
                                    )
                                    else -> listOf("Other State / International")
                                }

                                // Automatically pick the first state if regState is blank or not in the list
                                LaunchedEffect(viewModel.regNationality) {
                                    if (viewModel.regState.isBlank() || !statesForCountry.contains(viewModel.regState)) {
                                        viewModel.regState = statesForCountry.firstOrNull() ?: ""
                                    }
                                }

                                ExposedDropdownMenuBox(
                                    expanded = stateExpanded,
                                    onExpandedChange = { stateExpanded = !stateExpanded }
                                ) {
                                    OutlinedTextField(
                                        readOnly = true,
                                        value = viewModel.regState,
                                        onValueChange = {},
                                        label = { Text("Service State / Region") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Map, "State Icon")
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                            .testTag("reg_state_input")
                                    )
                                    ExposedDropdownMenu(
                                        expanded = stateExpanded,
                                        onDismissRequest = { stateExpanded = false }
                                    ) {
                                        statesForCountry.forEach { selectionOption ->
                                            DropdownMenuItem(
                                                text = { Text(selectionOption) },
                                                onClick = {
                                                    viewModel.regState = selectionOption
                                                    stateExpanded = false
                                                },
                                                modifier = Modifier.testTag("reg_state_option_${selectionOption.lowercase().replace(" ", "_")}")
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = viewModel.regLocation,
                                    onValueChange = { viewModel.regLocation = it },
                                    label = { Text("Service Location / Neighborhood") },
                                    placeholder = { Text("e.g. Westside, Downtown & Metro") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, "Location Icon") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reg_location_input"),
                                    singleLine = true
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                if (viewModel.regName.isBlank() || viewModel.regUsername.isBlank() || viewModel.regPhone.isBlank() || viewModel.regLocation.isBlank() || viewModel.regState.isBlank()) {
                                    Toast.makeText(context, "Please fill in all profile fields.", Toast.LENGTH_SHORT).show()
                                } else if (viewModel.regCategory.isBlank()) {
                                    Toast.makeText(context, "Please select at least one Trade Category.", Toast.LENGTH_SHORT).show()
                                } else {
                                    step = 2
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("reg_step1_next_button")
                        ) {
                            Text("Next: Worker Expertise", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                        }
                    }

                    2 -> {
                        Text(
                            text = "Worker Expertise",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Describe your unique skills, training, licenses, and certifications to establish trust and reputation with potential clients.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Introduce Yourself",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = viewModel.regDescription,
                                    onValueChange = { viewModel.regDescription = it },
                                    label = { Text("About Me / Short Bio") },
                                    placeholder = { Text("Provide details about your experience, customer policy, and values...") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .testTag("reg_description_input"),
                                    maxLines = 4
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Certifications & Unique Skills",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = viewModel.regSkillsAndCertifications,
                                    onValueChange = { viewModel.regSkillsAndCertifications = it },
                                    label = { Text("Skills, Licenses & Qualifications") },
                                    placeholder = { Text("• Master Plumber License #12345\n• EPA Universal Certification\n• Bonded & Fully Insured") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp)
                                        .testTag("reg_skills_input"),
                                    maxLines = 5
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { step = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text("Back")
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    if (viewModel.regDescription.isBlank() || viewModel.regSkillsAndCertifications.isBlank()) {
                                        Toast.makeText(context, "Please complete your experience and credentials.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        step = 3
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(50.dp)
                                    .testTag("reg_step2_next_button")
                            ) {
                                Text("Next: Verify ID", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                            }
                        }
                    }

                    3 -> {
                        Text(
                            text = "Platform Security Verification",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "To guarantee community safety, gig workers must capture a photo of their face alongside a government-issued photo ID (driver's license or passport).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        var isCameraActive by remember { mutableStateOf(false) }
                        var capturedPhotoPath by remember { mutableStateOf<String?>(null) }
                        var flashAnimationTrigger by remember { mutableStateOf(false) }

                        val flashAlpha by animateFloatAsState(
                            targetValue = if (flashAnimationTrigger) 1f else 0f,
                            animationSpec = tween(durationMillis = 150),
                            finishedListener = { flashAnimationTrigger = false }
                        )

                        if (!isCameraActive && capturedPhotoPath == null) {
                            // Camera Start Screen
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = "Shield Security",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(60.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Secure Verification Camera",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Please prepare your physical ID and make sure you are in a well-lit room.",
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { isCameraActive = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.testTag("open_verification_camera_button")
                                    ) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = "Camera")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Open Security Camera")
                                    }
                                }
                            }
                        } else if (isCameraActive) {
                            // Immersive Camera Finder Viewport Simulation
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(320.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                            ) {
                                // Simulated camera preview feed with drawings
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Draw an ambient abstract face overlay and ID card frame
                                    val canvasWidth = size.width
                                    val canvasHeight = size.height

                                    // Outer dim overlay
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.7f),
                                        size = size
                                    )

                                    // 1. Cutout for Face Oval
                                    val faceCenter = Offset(canvasWidth * 0.3f, canvasHeight * 0.45f)
                                    val faceRx = canvasWidth * 0.2f
                                    val faceRy = canvasHeight * 0.3f
                                    val facePath = Path().apply {
                                        addOval(Rect(faceCenter.x - faceRx, faceCenter.y - faceRy, faceCenter.x + faceRx, faceCenter.y + faceRy))
                                    }

                                    // 2. Cutout for ID card
                                    val cardLeft = canvasWidth * 0.58f
                                    val cardTop = canvasHeight * 0.28f
                                    val cardWidth = canvasWidth * 0.36f
                                    val cardHeight = canvasHeight * 0.36f
                                    val cardPath = Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                rect = Rect(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight),
                                                cornerRadius = CornerRadius(20f, 20f)
                                            )
                                        )
                                    }

                                    // Blend/Cutout the shapes from the dim overlay
                                    drawPath(
                                        path = facePath,
                                        color = Color.Transparent,
                                        blendMode = BlendMode.Clear
                                    )
                                    drawPath(
                                        path = cardPath,
                                        color = Color.Transparent,
                                        blendMode = BlendMode.Clear
                                    )

                                    // Draw helpful outline guides
                                    drawOval(
                                        color = Color.Cyan.copy(alpha = 0.8f),
                                        topLeft = Offset(faceCenter.x - faceRx, faceCenter.y - faceRy),
                                        size = Size(faceRx * 2, faceRy * 2),
                                        style = Stroke(width = 4f)
                                    )

                                    drawRoundRect(
                                        color = Color.Green.copy(alpha = 0.8f),
                                        topLeft = Offset(cardLeft, cardTop),
                                        size = Size(cardWidth, cardHeight),
                                        cornerRadius = CornerRadius(20f, 20f),
                                        style = Stroke(width = 4f)
                                    )
                                }

                                // Interactive Text Overlays inside camera
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.Red.copy(alpha = 0.8f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("● LIVE SECURE FEED", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }

                                        IconButton(
                                            onClick = { isCameraActive = false },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(Color.DarkGray.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Close Camera", tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        Text(
                                            "Align your face here",
                                            color = Color.Cyan,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            "Place physical ID here",
                                            color = Color.Green,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Capture Button at bottom center
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(Color.White)
                                                .border(4.dp, Color.LightGray, CircleShape)
                                                .clickable {
                                                    // Trigger flash animation
                                                    flashAnimationTrigger = true
                                                    // Store simulated image
                                                    capturedPhotoPath = "face_id_secured_token_38402.png"
                                                    viewModel.regFacePhotoPath = "face_id_secured_token_38402.png"
                                                    viewModel.regIdPhotoPath = "face_id_secured_token_38402.png"
                                                    isCameraActive = false
                                                }
                                                .testTag("camera_shutter_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = "Capture", tint = Color.Black)
                                        }
                                    }
                                }

                                // White Flash Overlay
                                if (flashAlpha > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.White.copy(alpha = flashAlpha))
                                    )
                                }
                            }
                        } else if (capturedPhotoPath != null) {
                            // Captured Verification Preview
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Success",
                                            tint = Color(0xFF4CAF50),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Face & ID Captured",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Simulated Verification Token graphics representation
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        MaterialTheme.colorScheme.primaryContainer,
                                                        MaterialTheme.colorScheme.tertiaryContainer
                                                    )
                                                )
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "SECURE IDENTITY TOKEN",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                                    )
                                                    Text(
                                                        text = viewModel.regName,
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = "Security Token",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "VERIFIED PHONE: " + viewModel.regPhone,
                                                        fontSize = 9.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                    Text(
                                                        text = "ID SOURCE: Gov. Photo Card",
                                                        fontSize = 9.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .background(Color.White, RoundedCornerShape(4.dp))
                                                        .padding(4.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.QrCode,
                                                        contentDescription = "QR Validation",
                                                        tint = Color.Black,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                capturedPhotoPath = null
                                                viewModel.regFacePhotoPath = null
                                                viewModel.regIdPhotoPath = null
                                                isCameraActive = true
                                            },
                                            modifier = Modifier.height(40.dp)
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = "Retake")
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retake Photo")
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { step = 2 },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text("Back")
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    if (capturedPhotoPath == null) {
                                        Toast.makeText(context, "ID Verification is required.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        step = 4
                                        // Auto trigger OTP sending
                                        viewModel.sendVerificationOTP()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(50.dp)
                                    .testTag("reg_step3_next_button")
                            ) {
                                Text("Continue to OTP", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                            }
                        }
                    }

                    4 -> {
                        Text(
                            text = "OTP Phone Verification",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "A secure verification code has been generated and simulated for the phone number: " + viewModel.regPhone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "OTP Lock",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Enter 4-Digit One-Time Password",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = viewModel.otpEntered,
                                    onValueChange = { if (it.length <= 4) viewModel.otpEntered = it },
                                    label = { Text("Verification Code") },
                                    placeholder = { Text("0000") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 4.sp
                                    ),
                                    modifier = Modifier
                                        .width(180.dp)
                                        .testTag("otp_code_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                if (viewModel.isSendingOTP) {
                                    Text("Generating secure OTP...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                } else if (viewModel.generatedOTP.isNotBlank()) {
                                    // Visual Receipt simulator notification
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                            .padding(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Info, contentDescription = "SMS Code", tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Simulated SMS Notification:\nYour KEJU verification OTP is: ${viewModel.generatedOTP}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { viewModel.sendVerificationOTP() },
                                    enabled = !viewModel.isSendingOTP
                                ) {
                                    Text("Resend SMS OTP")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { step = 3 },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text("Back")
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    if (viewModel.otpEntered != viewModel.generatedOTP) {
                                        Toast.makeText(context, "Incorrect OTP. Please check the simulated SMS notification above.", Toast.LENGTH_LONG).show()
                                    } else {
                                        viewModel.completeRegistration { newWorkerId ->
                                            Toast.makeText(context, "Registration Complete! Welcome to KEJU.", Toast.LENGTH_SHORT).show()
                                            onBack() // Navigate back to list, now registered & verified!
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(50.dp)
                                    .testTag("verify_otp_complete_button")
                            ) {
                                Text("Verify & Launch", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.Check, contentDescription = "Complete")
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simple composable helper to avoid importing native border package conflicting names
@Composable
fun borderStroke(color: Color) = androidx.compose.foundation.BorderStroke(1.dp, color)

data class CountryInfo(
    val code: String,
    val name: String,
    val dialCode: String,
    val flagEmoji: String,
    val phonePlaceholder: String
)

val countriesList = listOf(
    CountryInfo("AR", "Argentina", "54", "🇦🇷", "9 11 1234-5678"),
    CountryInfo("AU", "Australia", "61", "🇦🇺", "412 345 678"),
    CountryInfo("BD", "Bangladesh", "880", "🇧🇩", "1712-345678"),
    CountryInfo("BR", "Brazil", "55", "🇧🇷", "11 91234-5678"),
    CountryInfo("KH", "Cambodia", "855", "🇰🇭", "12 345 678"),
    CountryInfo("CA", "Canada", "1", "🇨🇦", "555-0199"),
    CountryInfo("CN", "China", "86", "🇨🇳", "138 1234 5678"),
    CountryInfo("EG", "Egypt", "20", "🇪🇬", "100 123 4567"),
    CountryInfo("FR", "France", "33", "🇫🇷", "6 12 34 56 78"),
    CountryInfo("DE", "Germany", "49", "🇩🇪", "170 1234567"),
    CountryInfo("IN", "India", "91", "🇮🇳", "91234 56789"),
    CountryInfo("ID", "Indonesia", "62", "🇮🇩", "812-3456-7890"),
    CountryInfo("IT", "Italy", "39", "🇮🇹", "312 345 6789"),
    CountryInfo("JP", "Japan", "81", "🇯🇵", "90-1234-5678"),
    CountryInfo("KE", "Kenya", "254", "🇰🇪", "712 345678"),
    CountryInfo("LA", "Laos", "856", "🇱🇦", "20 12 34 56 7"),
    CountryInfo("MY", "Malaysia", "60", "🇲🇾", "12-345 6789"),
    CountryInfo("MX", "Mexico", "52", "🇲🇽", "55 1234 5678"),
    CountryInfo("MM", "Myanmar", "95", "🇲🇲", "9 123 4567"),
    CountryInfo("NP", "Nepal", "977", "🇳🇵", "981-2345678"),
    CountryInfo("NL", "Netherlands", "31", "🇳🇱", "6 12345678"),
    CountryInfo("NZ", "New Zealand", "64", "🇳🇿", "21 234 5678"),
    CountryInfo("NG", "Nigeria", "234", "🇳🇬", "803 123 4567"),
    CountryInfo("PK", "Pakistan", "92", "🇵🇰", "312 3456789"),
    CountryInfo("PH", "Philippines", "63", "🇵🇭", "912 345 6789"),
    CountryInfo("SA", "Saudi Arabia", "966", "🇸🇦", "50 123 4567"),
    CountryInfo("SG", "Singapore", "65", "🇸🇬", "8123 4567"),
    CountryInfo("ZA", "South Africa", "27", "🇿🇦", "82 123 4567"),
    CountryInfo("KR", "South Korea", "82", "🇰🇷", "10-1234-5678"),
    CountryInfo("ES", "Spain", "34", "🇪🇸", "612 34 56 78"),
    CountryInfo("LK", "Sri Lanka", "94", "🇱🇰", "71 234 5678"),
    CountryInfo("TH", "Thailand", "66", "🇹🇭", "81 234 5678"),
    CountryInfo("TR", "Turkey", "90", "🇹🇷", "532 123 45 67"),
    CountryInfo("AE", "UAE", "971", "🇦🇪", "50 123 4567"),
    CountryInfo("GB", "United Kingdom", "44", "🇬🇧", "7123 456789"),
    CountryInfo("US", "United States", "1", "🇺🇸", "555-0199"),
    CountryInfo("VN", "Vietnam", "84", "🇻🇳", "91 234 5678")
)

package com.example.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.KundliData
import com.example.viewmodel.AstrologyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AstrologyViewModel) {
    var activeTab by remember { mutableStateOf(0) }
    
    // Core states
    val kundli by viewModel.kundliData.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val isSendingChat by viewModel.isSendingChat.collectAsStateWithLifecycle()
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()
    
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF131522),
                contentColor = Color.LightGray
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.AccountBox, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFF9933),
                        selectedTextColor = Color(0xFFFF9933),
                        indicatorColor = Color(0xFF241C16),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Kundli & predictions") },
                    label = { Text("Kundli", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFF9933),
                        selectedTextColor = Color(0xFFFF9933),
                        indicatorColor = Color(0xFF241C16),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Send, contentDescription = "Vedic AI Guru Chat") },
                    label = { Text("Guru AI", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFF9933),
                        selectedTextColor = Color(0xFFFF9933),
                        indicatorColor = Color(0xFF241C16),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Dakshina offerings") },
                    label = { Text("Dakshina", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFF9933),
                        selectedTextColor = Color(0xFFFF9933),
                        indicatorColor = Color(0xFF241C16),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0C0D14)) // Deep space backdrop
        ) {
            when (activeTab) {
                0 -> ProfileTab(viewModel = viewModel, kundli = kundli, isGenerating = isGenerating, errorMsg = errorMsg)
                1 -> KundliTab(viewModel = viewModel, kundli = kundli)
                2 -> VedicChatView(
                    kundli = kundli,
                    chatHistory = chatHistory,
                    isSending = isSendingChat,
                    onSendMessage = { viewModel.sendChatMessage(it) }
                )
                3 -> DakshinaView()
            }
        }
    }
}

@Composable
fun ProfileTab(
    viewModel: AstrologyViewModel,
    kundli: KundliData?,
    isGenerating: Boolean,
    errorMsg: String?
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Celestial Header
        Text(
            text = "ॐ",
            fontSize = 44.sp,
            color = Color(0xFFFF9933),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Vedic Kundli AI",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD700), // Rich Gold
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Calculate divisions d1 to d60, identify Raj Yogas, dashas, and predictions using genuine cosmic layouts.",
            fontSize = 13.sp,
            color = Color.LightGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        )

        if (kundli != null) {
            // Profile Summary loaded state
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141F1A)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFFF9933), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = kundli.name.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active: ${kundli.name}",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "${kundli.dob} • ${kundli.tob}",
                            color = Color.LightGray,
                            fontSize = 13.sp
                        )
                        Text(
                            text = kundli.place,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = { viewModel.clearActiveProfile() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear profile", tint = Color.Red)
                    }
                }
            }
        }

        // Form Fields Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Enter Birth Coordinates",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // Name
                OutlinedTextField(
                    value = viewModel.inputName,
                    onValueChange = { viewModel.inputName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF9933),
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // DOB divided fields for extreme robustness
                Column {
                    Text(
                        text = "Date of Birth",
                        fontSize = 13.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = viewModel.inputDobDay,
                            onValueChange = { if (it.length <= 2) viewModel.inputDobDay = it },
                            label = { Text("DD") },
                            placeholder = { Text("31") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFFF9933)
                            )
                        )
                        OutlinedTextField(
                            value = viewModel.inputDobMonth,
                            onValueChange = { if (it.length <= 2) viewModel.inputDobMonth = it },
                            label = { Text("MM") },
                            placeholder = { Text("12") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFFF9933)
                            )
                        )
                        OutlinedTextField(
                            value = viewModel.inputDobYear,
                            onValueChange = { if (it.length <= 4) viewModel.inputDobYear = it },
                            label = { Text("YYYY") },
                            placeholder = { Text("2000") },
                            singleLine = true,
                            modifier = Modifier.weight(1.5f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFFF9933)
                            )
                        )
                    }
                }

                // TOB divided fields
                Column {
                    Text(
                        text = "Time of Birth",
                        fontSize = 13.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = viewModel.inputTobHour,
                            onValueChange = { if (it.length <= 2) viewModel.inputTobHour = it },
                            label = { Text("Hour") },
                            placeholder = { Text("12") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFFF9933)
                            )
                        )
                        OutlinedTextField(
                            value = viewModel.inputTobMin,
                            onValueChange = { if (it.length <= 2) viewModel.inputTobMin = it },
                            label = { Text("Min") },
                            placeholder = { Text("30") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFFF9933)
                            )
                        )
                        // AM/PM selector chips
                        Column(
                            modifier = Modifier.weight(1.5f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFF242735), RoundedCornerShape(8.dp))
                                    .padding(2.dp)
                            ) {
                                val amColor = if (viewModel.inputTobAmPm == "AM") Color(0xFFFF9933) else Color.Transparent
                                val pmColor = if (viewModel.inputTobAmPm == "PM") Color(0xFFFF9933) else Color.Transparent
                                
                                Box(
                                    modifier = Modifier
                                        .background(amColor, RoundedCornerShape(6.dp))
                                        .clickable { viewModel.inputTobAmPm = "AM" }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text("AM", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(pmColor, RoundedCornerShape(6.dp))
                                        .clickable { viewModel.inputTobAmPm = "PM" }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text("PM", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Place of Birth
                OutlinedTextField(
                    value = viewModel.inputPlace,
                    onValueChange = { viewModel.inputPlace = it },
                    label = { Text("Place of Birth (City, State, Country)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF9933),
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Gender Row selection
                Column {
                    Text(
                        text = "Gender",
                        fontSize = 13.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            val selected = viewModel.inputGender == g
                            val bg = if (selected) Color(0xFFFF9933) else Color(0xFF242735)
                            Box(
                                modifier = Modifier
                                    .background(bg, RoundedCornerShape(12.dp))
                                    .clickable { viewModel.inputGender = g }
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                            ) {
                                Text(g, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Display Errors elegantly
                if (errorMsg != null) {
                    Text(
                        text = errorMsg,
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Launch Calculation Trigger button with loading
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.generateKundli()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9933)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text(
                            text = if (kundli != null) "Re-Calculate Alignments" else "Generate Vedic Kundli",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun KundliTab(
    viewModel: AstrologyViewModel,
    kundli: KundliData?
) {
    if (kundli == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Empty",
                tint = Color(0xFFFF9933),
                modifier = Modifier.size(60.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Kundli Loaded State: Empty",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter your birth metadata on the 'Profile' tab first. Guru Dev will calculate your zodiac signs, dasha positions, divisional charts (d1 to d60) and predictions immediately.",
                fontSize = 13.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    } else {
        val selectedChart by viewModel.selectedChartType.collectAsStateWithLifecycle()
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Screen Title
            Text(
                text = "${kundli.name}'s Divisional Charts",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD700)
            )

            // Horizontal divisional charts chips bar
            val chartsAvailable = listOf("D1", "D2", "D3", "D4", "D6", "D9", "D10", "D60")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chartsAvailable.forEach { key ->
                    val active = selectedChart == key
                    val label = when(key) {
                        "D1" -> "D1 (Lagna)"
                        "D2" -> "D2 (Hora)"
                        "D3" -> "D3 (Drekkana)"
                        "D4" -> "D4 (Chaturthamsa)"
                        "D6" -> "D6 (Shashthamsa)"
                        "D9" -> "D9 (Navamsha)"
                        "D10" -> "D10 (Dashamsha)"
                        "D60" -> "D60 (Shastiamsha)"
                        else -> key
                    }
                    FilterChip(
                        selected = active,
                        onClick = { viewModel.selectChart(key) },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Color.Gray) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1E110A), // Dark saffron
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF131522),
                            labelColor = Color.Gray
                        )
                    )
                }
            }

            // Dynamic Custom North Indian Kundli Chart Drawing
            val activeChartData = kundli.charts[selectedChart]
            if (activeChartData != null) {
                KundliChartView(
                    chart = activeChartData,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(0xFF1B1B2A), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Configuring $selectedChart orbits...", color = Color.Gray)
                }
            }

            // Planets Placements Table/Grid representation
            Text(
                text = "Planetary Placements (Lagna Chart)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 10.dp)
            )
            
            // Grid layout
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                kundli.planets.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEach { p ->
                            PlanetDetailCard(planet = p, modifier = Modifier.weight(1f))
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Raj Yogas Listing
            Text(
                text = "Applicable Raj Yogas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF9933),
                modifier = Modifier.padding(top = 12.dp)
            )
            if (kundli.rajYogas.isEmpty()) {
                Text(
                    text = "No severe Raj Yogas calculated in current period.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    kundli.rajYogas.filter { it.isApplicable }.forEach { y ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Yoga icon",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = y.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = y.description,
                                        fontSize = 13.sp,
                                        color = Color.LightGray,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Maha Dasha & Auspicious directions
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Timing Dasha
                Card(
                    modifier = Modifier.weight(1.2f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF241C16)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Current Period (Maha Dasha)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9933)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = kundli.dasha.currentMahaDasha.planet,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Active Till: ${kundli.dasha.currentMahaDasha.endDate}",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Sub Period (Antar Dasha)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = kundli.dasha.currentAntarDasha.planet,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Ends: ${kundli.dasha.currentAntarDasha.endDate}",
                            fontSize = 10.sp,
                            color = Color.LightGray
                        )
                    }
                }

                // Directions Disha mapping
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Auspicious Directions",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        kundli.auspiciousDirections.forEach { (cat, dir) ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$cat: ",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = dir,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Real Detailed predictions
            Text(
                text = "Real Vedic Kundli Predictions (Details)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 12.dp)
            )

            PredictionCard(
                title = "1. Personality & Swabhava",
                content = kundli.generalPredictions["personality"] ?: "Detailed calculations of ascendant sign trends...",
                icon = Icons.Default.Face
            )

            PredictionCard(
                title = "2. Career & Artha (Finance)",
                content = kundli.generalPredictions["career"] ?: "10th house dashboard calculations...",
                icon = Icons.Default.Build
            )

            PredictionCard(
                title = "3. Kama (Love & Family)",
                content = kundli.generalPredictions["relationships"] ?: "7th house Venus placements...",
                icon = Icons.Default.FavoriteBorder
            )

            PredictionCard(
                title = "4. Health & Wellness",
                content = kundli.generalPredictions["health"] ?: "6th house health indicators...",
                icon = Icons.Default.List
            )

            // Limit Warning / Vedic Facts
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF211111)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF532222))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = Color(0xFFFF5555),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Astrology Boundaries (Must Read)",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = kundli.limitationsWarning,
                        color = Color(0xFFFFCCCC),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun PlanetDetailCard(
    planet: com.example.model.PlanetPosition,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = planet.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFFFFD700)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Sign:", fontSize = 11.sp, color = Color.Gray)
                Text(text = planet.sign, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Degree:", fontSize = 11.sp, color = Color.Gray)
                Text(text = "${planet.degree}°", fontSize = 11.sp, color = Color.White)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "House:", fontSize = 11.sp, color = Color.Gray)
                Text(text = "${planet.house}H", fontSize = 11.sp, color = Color(0xFFFF9933), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PredictionCard(
    title: String,
    content: String,
    icon: ImageVector
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Icon",
                    tint = Color(0xFFFF9933),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = Color.Gray
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color.DarkGray)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = content,
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Justify
                )
            }
        }
    }
}

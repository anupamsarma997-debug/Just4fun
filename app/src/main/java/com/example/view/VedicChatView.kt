package com.example.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KundliData
import kotlinx.coroutines.launch

import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import com.example.util.Translations

import com.example.viewmodel.AppLanguage

@Composable
fun VedicChatView(
    kundli: KundliData?,
    chatHistory: List<Pair<String, Boolean>>, // userPrompt -> isUser
    isSending: Boolean,
    onSendMessage: (String) -> Unit,
    currentlyPlayingText: String?,
    onSpeak: (String) -> Unit,
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    var textState by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(chatHistory.size - 1)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C0D14)) // Elegant cosmic black
    ) {
        // Warning Banner if no profile loaded
        if (kundli == null) {
            Surface(
                color = Color(0xFF2C1910),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Warning",
                        tint = Color(0xFFFF9933),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Note: No active Kundli. Guru Dev will answer general astrology queries. Enter details in the Profile tab for personal reading.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        } else {
            // Profile indicator
            Surface(
                color = Color(0xFF131522),
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${Translations.string("active_profile", currentLanguage)} ${kundli.name}",
                            color = Color(0xFFFFD700),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Lagna: ${kundli.lagna} | ${Translations.string("current_period", currentLanguage)}: ${kundli.dasha.currentMahaDasha.planet}",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Chat Bubble list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (chatHistory.isEmpty()) {
                // Sacred Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ॐ",
                        fontSize = 60.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF9933)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Vedic Jyotish AI Guru",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ask anything about Vedic charts, dashas, planet transit results, or spiritual guidance. Calculations represent 100% genuine classical Vedic tenets.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Quick starters
                    Text(
                        text = Translations.string("try_asking", currentLanguage),
                        fontSize = 11.sp,
                        color = Color(0xFFFFD700),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    val starters = if (kundli != null) {
                        listOf(
                            "What is my current Mahadasha effect?",
                            "Tell me about my Raj Yogas.",
                            "What does my D9 (Navamsha) chart signify?",
                            "Which directions are auspicious for me?"
                        )
                    } else {
                        listOf(
                            "Explain Gajakesari Yoga in Kundli.",
                            "What is Sade Sati & its remedies?",
                            "What does the 9th house signify in Vedic charts?",
                            "How is Navamsha D9 chart interpreted?"
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        starters.forEach { suggestion ->
                            SuggestionChipText(suggestion) {
                                textState = suggestion
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(chatHistory) { turn ->
                        val isUser = turn.second
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isUser) 16.dp else 4.dp,
                                            bottomEnd = if (isUser) 4.dp else 16.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) Color(0xFF1B1B2A) else Color(0xFF2C1910)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .widthIn(max = 290.dp)
                             ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isUser) "You" else "Jyotish Guru",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUser) Color(0xFF8CD8FF) else Color(0xFFFF9933),
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        if (!isUser) {
                                            val isPlaying = currentlyPlayingText == turn.first
                                            IconButton(
                                                onClick = { onSpeak(turn.first) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                                                    contentDescription = "Speak response",
                                                    tint = if (isPlaying) Color.Green else Color(0xFFFF9933),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = turn.first,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active typing indicator
        AnimatedVisibility(
            visible = isSending,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFFFF9933)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = Translations.string("contemplating", currentLanguage),
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }

        // Send row
        Surface(
            color = Color(0xFF131522),
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textState,
                    onValueChange = { textState = it },
                    placeholder = { Text(Translations.string("ask_placeholder", currentLanguage), color = Color.Gray) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF9933),
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                )

                IconButton(
                    onClick = {
                        if (textState.trim().isNotEmpty() && !isSending) {
                            val msg = textState.trim()
                            textState = ""
                            focusManager.clearFocus()
                            onSendMessage(msg)
                        }
                    },
                    enabled = textState.trim().isNotEmpty() && !isSending,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color(0xFFFF9933),
                        contentColor = Color.White,
                        disabledContainerColor = Color.DarkGray
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message"
                    )
                }
            }
        }
    }
}

@Composable
fun SuggestionChipText(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable { onClick() }
            .border(1.dp, Color.DarkGray, RoundedCornerShape(20.dp)),
        color = Color(0xFF191B25),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = text,
            color = Color.LightGray,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

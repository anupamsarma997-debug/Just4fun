package com.example.view

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DakshinaView(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var inputUpiId by remember { mutableStateOf("anupamsarma997-1@oksbi") }
    var payeeName by remember { mutableStateOf("Anupam sarma") }
    var isEditingUPI by remember { mutableStateOf(false) }

    // Amount Selection States
    var selectedAmountType by remember { mutableStateOf("101") } // "11", "51", "101", "251", "501", "1008", "Custom"
    var customAmountVal by remember { mutableStateOf("150") }

    val activeAmount = remember(selectedAmountType, customAmountVal) {
        if (selectedAmountType == "Custom") {
            customAmountVal.filter { it.isDigit() }
        } else {
            selectedAmountType
        }
    }

    val upiUri = remember(inputUpiId, payeeName, activeAmount) {
        val cleanAmount = activeAmount.trim()
        val amountParam = if (cleanAmount.isNotEmpty() && cleanAmount.toIntOrNull() != null && cleanAmount.toInt() > 0) {
            "&am=$cleanAmount"
        } else {
            ""
        }
        "upi://pay?pa=$inputUpiId&pn=${Uri.encode(payeeName)}&tn=Vedic%20Kundli%20AI%20Dakshina$amountParam&cu=INR"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1C1B1F)) // Elegant Dark Canvas background
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Celestial Header consistent with Elegant Dark theme
        Text(
            text = "ॐ",
            fontSize = 36.sp,
            color = Color(0xFFD0BCFF), // Elegant Purple Accent
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = "दक्षिणा (Dakshina Offerings)",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD700), // Saffron gold headers
            modifier = Modifier.padding(bottom = 6.dp)
        )
        
        Text(
            text = "Honor the ancient tradition of offering voluntary respect to your Jyotish Guru for cosmic line calculations.",
            fontSize = 13.sp,
            color = Color(0xFFCAC4D0),
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 20.dp, start = 12.dp, end = 12.dp)
        )

        // Sacred UPI Donation Card decorated beautifully
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2B2930) // Match Elegant Dark card background
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF49454F)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Auspicious Dakshina QR",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF), // Accent Lavender
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Beautiful custom interactive QR Canvas with center amount display
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                        .clickable {
                            triggerUpiIntent(context, upiUri)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    UpiQrCanvas(
                        modifier = Modifier.fillMaxSize(),
                        amountText = activeAmount,
                        qrColor = Color(0xFF2B2930), // Dark block color
                        symbolColor = Color(0xFFFF9933) // Saffron accent
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Display active payee and UPI instructions
                Text(
                    text = "UPI Recipient: $payeeName",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "UPI ID: $inputUpiId",
                    fontSize = 12.sp,
                    color = Color(0xFFCAC4D0),
                    modifier = Modifier.padding(top = 2.dp)
                )

                if (activeAmount.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .background(Color(0xFF1C1B1F), RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Selected Offering: ₹$activeAmount",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFD700)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Selectable Offering Amount Grid/Chips Section
                Text(
                    text = "Select Offering Amount (INR)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                // Row 1 of presets
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("11", "51", "101", "251").forEach { amt ->
                        val isSel = selectedAmountType == amt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSel) Color(0xFFFF9933) else Color(0xFF1C1B1F),
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSel) Color(0xFFFFD700) else Color(0xFF49454F),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedAmountType = amt }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "₹$amt",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else Color(0xFFE6E1E5)
                            )
                        }
                    }
                }

                // Row 2 of presets
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("501", "1008", "Custom").forEach { amt ->
                        val isSel = selectedAmountType == amt
                        val label = if (amt == "Custom") "Custom" else "₹$amt"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSel) Color(0xFFFF9933) else Color(0xFF1C1B1F),
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSel) Color(0xFFFFD700) else Color(0xFF49454F),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedAmountType = amt }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else Color(0xFFE6E1E5)
                            )
                        }
                    }
                }

                // Custom amount input field
                if (selectedAmountType == "Custom") {
                    OutlinedTextField(
                        value = customAmountVal,
                        onValueChange = { customAmountVal = it },
                        label = { Text("Enter custom amount (₹)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFF9933),
                            unfocusedBorderColor = Color.DarkGray
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = { triggerUpiIntent(context, upiUri) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9933),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    val label = if (activeAmount.isNotEmpty()) "Send ₹$activeAmount Pay Dakshina" else "Send Dakshina via UPI"
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Informational Advice Card
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = Color(0xFF2B2930)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Offerings Info",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Suggested Offering Alignment",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                BulletRule("Recommended: ₹51 - ₹101 for basic chart validation.")
                BulletRule("Suggested: ₹251 - ₹501 for exhaustive divisional chart and Maha Dasha alignment queries.")
                BulletRule("The voluntary offerings support continuing astronomical server operations.")
            }
        }

        // Custom UPI Settings modifier
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2B2930)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isEditingUPI = !isEditingUPI }
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Edit UPI",
                        tint = Color(0xFFD0BCFF),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Customize Payee Details (Optional)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (isEditingUPI) "Collapse" else "Configure",
                        fontSize = 12.sp,
                        color = Color(0xFFFF9933),
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isEditingUPI) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "You can customize the payment recipient details. The system default corresponds to Anupam Sarma's designated UPI coordinate.",
                        fontSize = 12.sp,
                        color = Color(0xFFCAC4D0),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = inputUpiId,
                        onValueChange = { inputUpiId = it },
                        label = { Text("UPI ID (VPA)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFF9933),
                            unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = payeeName,
                        onValueChange = { payeeName = it },
                        label = { Text("Payee Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFF9933),
                            unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun BulletRule(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("• ", color = Color(0xFFFF9933), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = text, color = Color(0xFFCAC4D0), fontSize = 12.sp, lineHeight = 16.sp)
    }
}

private fun triggerUpiIntent(context: Context, uri: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(uri)
        }
        context.startActivity(Intent.createChooser(intent, "Pay Dakshina with..."))
    } catch (e: Exception) {
        Toast.makeText(context, "No UPI payment applications found. Please scan the QR Code instead.", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun UpiQrCanvas(
    modifier: Modifier = Modifier,
    amountText: String = "",
    qrColor: Color = Color.Black,
    symbolColor: Color = Color(0xFFFF9933)
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val unit = w / 15f // Divide into fifteen columns/rows

        // Helper to draw a square block
        fun drawBlock(col: Int, row: Int, sizeCols: Int = 1, sizeRows: Int = 1) {
            drawRect(
                color = qrColor,
                topLeft = Offset(col * unit, row * unit),
                size = Size(sizeCols * unit, sizeRows * unit)
            )
        }

        // Inner function to draw a Finder Pattern (large corners)
        fun drawFinder(col: Int, row: Int) {
            // Outlying square
            drawRect(
                color = qrColor,
                topLeft = Offset(col * unit, row * unit),
                size = Size(3.5f * unit, 3.5f * unit),
                style = Stroke(width = unit)
            )
            // Centered block
            drawRect(
                color = qrColor,
                topLeft = Offset((col + 1) * unit, (row + 1) * unit),
                size = Size(1.5f * unit, 1.5f * unit)
            )
        }

        // 1. Finder Patterns in 3 Corners
        drawFinder(0, 0) // Top-Left
        drawFinder(11, 0) // Top-Right
        drawFinder(0, 11) // Bottom-Left

        // 2. Mock random QR data blocks (aesthetic placement)
        // Horizontal/vertical alignment lines
        drawBlock(6, 0, 1, 15)
        drawBlock(0, 6, 15, 1)

        // Random dots filling the remainder
        val dotCoordinates = listOf(
            Pair(4, 1), Pair(5, 2), Pair(8, 1), Pair(9, 3), Pair(10, 2),
            Pair(1, 4), Pair(2, 5), Pair(4, 5), Pair(5, 4), Pair(8, 4), Pair(9, 5),
            Pair(1, 8), Pair(2, 9), Pair(4, 9), Pair(5, 8), Pair(8, 8), Pair(9, 9),
            Pair(4, 13), Pair(5, 12), Pair(8, 13), Pair(10, 12), Pair(13, 10),
            Pair(12, 12), Pair(14, 13), Pair(11, 8), Pair(13, 5), Pair(8, 11)
        )
        for (coord in dotCoordinates) {
            drawBlock(coord.first, coord.second)
        }

        // 3. Central Saffron Vedic Symbol representation with active amount
        val centerSize = 2.6f * unit
        
        // Draw white mask/card background behind center of QR code
        drawCircle(
            color = Color.White,
            radius = centerSize * 1.1f,
            center = Offset(w / 2, h / 2)
        )
        
        drawCircle(
            color = symbolColor.copy(alpha = 0.15f),
            radius = centerSize,
            center = Offset(w / 2, h / 2)
        )
        
        // Draw the inner focus chakra
        drawCircle(
            color = symbolColor,
            radius = 1.0f * unit,
            center = Offset(w / 2, h / 2)
        )

        // Draw amountText inside center chakra
        if (amountText.isNotEmpty()) {
            val amtString = "₹$amountText"
            val textLayoutResult = textMeasurer.measure(
                text = amtString,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )
            val textOffset = Offset(
                x = (w / 2f) - (textLayoutResult.size.width / 2f),
                y = (h / 2f) - (textLayoutResult.size.height / 2f)
            )
            drawText(textLayoutResult, topLeft = textOffset)
        } else {
            // Draw a tiny Om or centered cross lines
            drawLine(
                color = Color.White,
                start = Offset(w / 2, h / 2 - unit * 0.6f),
                end = Offset(w / 2, h / 2 + unit * 0.6f),
                strokeWidth = 2f
            )
            drawLine(
                color = Color.White,
                start = Offset(w / 2 - unit * 0.6f, h / 2),
                end = Offset(w / 2 + unit * 0.6f, h / 2),
                strokeWidth = 2f
            )
        }
    }
}

package com.example.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AstrologicalChart

@Composable
fun KundliChartView(
    chart: AstrologicalChart,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    
    // Rich colors for dark theme representation
    val gridColor = Color(0xFFFFD700) // Beautiful Saffron Gold for Vedic look
    val signColor = Color(0xFFFF9933) // Light Orange/Saffron for house signs
    val planetColor = Color.White // Sharp white for clear planet markers
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(Color(0xFF121420)) // Deep Cosmic Navy/Black
            .border(2.dp, gridColor)
            .padding(2.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val s = w // Since aspect ratio is 1:1, w == h

            // 1. Draw outer boundary lines
            drawRect(
                color = gridColor,
                size = size,
                style = Stroke(width = 3.dp.toPx())
            )

            // 2. Draw standard diagonal lines (cutting corner to corner)
            drawLine(
                color = gridColor,
                start = Offset(0f, 0f),
                end = Offset(s, s),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(s, 0f),
                end = Offset(0f, s),
                strokeWidth = 2.dp.toPx()
            )

            // 3. Draw diamond lines (connecting midpoints of border lines)
            drawLine(
                color = gridColor,
                start = Offset(s / 2, 0f),
                end = Offset(0f, h / 2),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(s / 2, 0f),
                end = Offset(s, h / 2),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(s, h / 2),
                end = Offset(s / 2, h),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(s / 2, h),
                end = Offset(0f, h / 2),
                strokeWidth = 2.dp.toPx()
            )

            // 4. Draw House signs and Planets inside houses
            // Mathematical centroids of all 12 Houses
            val centroids = mapOf(
                1 to Offset(0.50f * s, 0.25f * s),
                2 to Offset(0.25f * s, 0.083f * s),
                3 to Offset(0.083f * s, 0.25f * s),
                4 to Offset(0.25f * s, 0.50f * s),
                5 to Offset(0.083f * s, 0.75f * s),
                6 to Offset(0.25f * s, 0.917f * s),
                7 to Offset(0.50f * s, 0.75f * s),
                8 to Offset(0.75f * s, 0.917f * s),
                9 to Offset(0.917f * s, 0.75f * s),
                10 to Offset(0.75f * s, 0.50f * s),
                11 to Offset(0.917f * s, 0.25f * s),
                12 to Offset(0.75f * s, 0.083f * s)
            )

            for (house in 1..12) {
                val center = centroids[house] ?: continue
                val signNum = chart.houseSigns[house] ?: house
                val planets = chart.housePlacements[house] ?: emptyList()

                // Draw Sign Number (Traditionally drawn small near/above centroid)
                val signText = signNum.toString()
                val signResult = textMeasurer.measure(
                    text = signText,
                    style = TextStyle(
                        color = signColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )
                // Draw sign number shifted slightly up-left to avoid overlaps with planets
                val signOffset = Offset(
                    x = center.x - signResult.size.width / 2f,
                    y = center.y - 18.dp.toPx() // Shift up
                )
                drawText(signResult, topLeft = signOffset)

                // Draw Planets (comma separated, list styled vertically if needed, or horizontally mapped)
                if (planets.isNotEmpty()) {
                    val planetText = planets.joinToString(" ")
                    val planetResult = textMeasurer.measure(
                        text = planetText,
                        style = TextStyle(
                            color = planetColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    )
                    val planetOffset = Offset(
                        x = center.x - planetResult.size.width / 2f,
                        y = center.y - planetResult.size.height / 3f // Centered under house label
                    )
                    drawText(planetResult, topLeft = planetOffset)
                }
            }
        }
    }
}

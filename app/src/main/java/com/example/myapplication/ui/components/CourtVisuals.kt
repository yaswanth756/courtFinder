package com.example.myapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Clean Modern Sports Palette matching user reference designs
val SportPrimaryGreen = Color(0xFF15803D) // Athletic Lawn Green
val SportBrightGreen = Color(0xFF22C55E)  // Vibrant Lime Court
val SportSoftGreen = Color(0xFFDCFCE7)    // Badge background green
val SportDark = Color(0xFF0F172A)         // Deep slate text
val SportMuted = Color(0xFF64748B)        // Neutral subtitle text
val SportBorder = Color(0xFFE2E8F0)       // Subtle card border
val SportCard = Color(0xFFFFFFFF)         // Clean card surface
val SportBackground = Color(0xFFF8FAFC)   // Clean modern light background
val SportAmber = Color(0xFFF59E0B)        // Star ratings
val SportBlue = Color(0xFF2563EB)         // Location & Google blue
val SportClay = Color(0xFFC2410C)         // Clay court accent
val SportTeal = Color(0xFF0D9488)         // Pickleball teal

/**
 * Top illustration matching Reference Image 1 (Sporty Login/Signup).
 * Shows tennis and badminton rackets, balls, and soft sports court patterns.
 */
@Composable
fun SportyHeaderIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE8F5E9),
                        Color(0xFFF1F8E9),
                        Color(0xFFF8FAFC)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Background subtle grid/dots
            val dotSpacing = 28f
            for (x in 0..(width / dotSpacing).toInt()) {
                for (y in 0..(height / dotSpacing).toInt()) {
                    drawCircle(
                        color = Color(0xFF81C784).copy(alpha = 0.14f),
                        radius = 2.5f,
                        center = Offset(x * dotSpacing, y * dotSpacing)
                    )
                }
            }

            // Left Tennis/Badminton Racket Frame
            val racketRadius = height * 0.28f
            val leftCenter = Offset(width * 0.38f, height * 0.48f)

            // Racket head
            drawCircle(
                color = Color(0xFF4CAF50),
                radius = racketRadius,
                center = leftCenter,
                style = Stroke(width = 8f)
            )

            // Racket strings (mesh)
            for (i in -3..3) {
                val offsetVal = i * (racketRadius / 4f)
                drawLine(
                    color = Color(0xFF81C784).copy(alpha = 0.55f),
                    start = Offset(leftCenter.x + offsetVal, leftCenter.y - racketRadius * 0.88f),
                    end = Offset(leftCenter.x + offsetVal, leftCenter.y + racketRadius * 0.88f),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color(0xFF81C784).copy(alpha = 0.55f),
                    start = Offset(leftCenter.x - racketRadius * 0.88f, leftCenter.y + offsetVal),
                    end = Offset(leftCenter.x + racketRadius * 0.88f, leftCenter.y + offsetVal),
                    strokeWidth = 2f
                )
            }

            // Racket shaft & handle
            drawLine(
                color = Color(0xFF2E7D32),
                start = Offset(leftCenter.x + racketRadius * 0.7f, leftCenter.y + racketRadius * 0.7f),
                end = Offset(leftCenter.x + racketRadius * 1.7f, leftCenter.y + racketRadius * 1.7f),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )

            // Right Racket Frame (Blue / Padel)
            val rightCenter = Offset(width * 0.65f, height * 0.42f)
            drawCircle(
                color = Color(0xFF388E3C),
                radius = racketRadius * 0.85f,
                center = rightCenter,
                style = Stroke(width = 7f)
            )
            for (i in -2..2) {
                val offsetVal = i * (racketRadius / 3.5f)
                drawLine(
                    color = Color(0xFF81C784).copy(alpha = 0.45f),
                    start = Offset(rightCenter.x + offsetVal, rightCenter.y - racketRadius * 0.75f),
                    end = Offset(rightCenter.x + offsetVal, rightCenter.y + racketRadius * 0.75f),
                    strokeWidth = 2f
                )
            }
            drawLine(
                color = Color(0xFF1B5E20),
                start = Offset(rightCenter.x - racketRadius * 0.6f, rightCenter.y + racketRadius * 0.6f),
                end = Offset(rightCenter.x - racketRadius * 1.4f, rightCenter.y + racketRadius * 1.4f),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )

            // Tennis Ball (Vibrant Neon Yellow)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE8F54A), Color(0xFFC6D926)),
                    center = Offset(width * 0.52f, height * 0.32f),
                    radius = 24f
                ),
                radius = 22f,
                center = Offset(width * 0.52f, height * 0.32f)
            )

            // White seam curve on tennis ball
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = 45f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(width * 0.52f - 18f, height * 0.32f - 18f),
                size = Size(36f, 36f),
                style = Stroke(width = 2.5f)
            )
        }
    }
}

/**
 * Draws a realistic, high-end court venue banner for cards and details.
 */
@Composable
fun CourtHeroBanner(
    courtId: String,
    sportType: String,
    modifier: Modifier = Modifier
) {
    val gradientColors = when (sportType.lowercase()) {
        "tennis" -> if (courtId == "c6") {
            listOf(Color(0xFFB45309), Color(0xFF78350F), Color(0xFF451A03)) // Clay Court
        } else {
            listOf(Color(0xFF15803D), Color(0xFF166534), Color(0xFF14532D)) // Grass/Turf Court
        }
        "badminton" -> listOf(Color(0xFF047857), Color(0xFF065F46), Color(0xFF064E3B)) // Emerald Indoor
        "basketball" -> listOf(Color(0xFF1E3A8A), Color(0xFF1E40AF), Color(0xFF172554)) // Hardwood/Olympic Blue
        "pickleball" -> listOf(Color(0xFF0D9488), Color(0xFF0F766E), Color(0xFF115E59)) // Cyan/Teal Court
        "padel" -> listOf(Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF075985))      // Panoramic Blue
        else -> listOf(Color(0xFF15803D), Color(0xFF14532D), Color(0xFF052E16))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(gradientColors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Outer court border
            drawRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(width * 0.08f, height * 0.12f),
                size = Size(width * 0.84f, height * 0.76f),
                style = Stroke(width = 3.5f)
            )

            // Center Net Line
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = Offset(width * 0.5f, height * 0.08f),
                end = Offset(width * 0.5f, height * 0.92f),
                strokeWidth = 4.5f
            )

            // Service Boxes / Key Lines
            when (sportType.lowercase()) {
                "tennis", "padel" -> {
                    // Service line left & right
                    drawLine(
                        color = Color.White.copy(alpha = 0.28f),
                        start = Offset(width * 0.28f, height * 0.24f),
                        end = Offset(width * 0.28f, height * 0.76f),
                        strokeWidth = 2.5f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.28f),
                        start = Offset(width * 0.72f, height * 0.24f),
                        end = Offset(width * 0.72f, height * 0.76f),
                        strokeWidth = 2.5f
                    )
                    // Center service divider
                    drawLine(
                        color = Color.White.copy(alpha = 0.28f),
                        start = Offset(width * 0.28f, height * 0.5f),
                        end = Offset(width * 0.72f, height * 0.5f),
                        strokeWidth = 2.5f
                    )
                }
                "basketball" -> {
                    // Center circle
                    drawCircle(
                        color = Color.White.copy(alpha = 0.35f),
                        radius = height * 0.22f,
                        center = Offset(width * 0.5f, height * 0.5f),
                        style = Stroke(width = 3f)
                    )
                    // Free throw key
                    drawRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(width * 0.08f, height * 0.32f),
                        size = Size(width * 0.22f, height * 0.36f),
                        style = Stroke(width = 2.5f)
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(width * 0.7f, height * 0.32f),
                        size = Size(width * 0.22f, height * 0.36f),
                        style = Stroke(width = 2.5f)
                    )
                }
                "pickleball" -> {
                    // Non-Volley Zone (The Kitchen)
                    drawRect(
                        color = Color.White.copy(alpha = 0.18f),
                        topLeft = Offset(width * 0.34f, height * 0.12f),
                        size = Size(width * 0.32f, height * 0.76f)
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(width * 0.34f, height * 0.12f),
                        end = Offset(width * 0.34f, height * 0.88f),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(width * 0.66f, height * 0.12f),
                        end = Offset(width * 0.66f, height * 0.88f),
                        strokeWidth = 3f
                    )
                }
            }
        }

        // Sport Emblem Chip in the corner
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.Black.copy(alpha = 0.35f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = "${getSportEmoji(sportType)} $sportType Arena",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
    }
}

fun getSportEmoji(sportType: String): String {
    return when (sportType.lowercase()) {
        "tennis" -> "🎾"
        "badminton" -> "🏸"
        "basketball" -> "🏀"
        "pickleball" -> "🏓"
        "padel" -> "🎾"
        else -> "🏆"
    }
}

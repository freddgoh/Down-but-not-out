package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Custom-drawn cartoonish slice of yellow Swiss cheese with craters and rind.
 */
@Composable
fun KejuIcon(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            
            // Draw cheese slice wedge (pointing right and slightly tilted)
            val cheesePath = Path().apply {
                moveTo(w * 0.15f, h * 0.25f)
                // Top curved edge of cheese wedge
                quadraticBezierTo(w * 0.5f, h * 0.15f, w * 0.85f, h * 0.45f)
                // Front right edge
                lineTo(w * 0.85f, h * 0.65f)
                // Bottom edge
                quadraticBezierTo(w * 0.45f, h * 0.85f, w * 0.15f, h * 0.75f)
                close()
            }
            
            // Main yellow cheese color
            val cheeseYellow = Color(0xFFFFD54F)
            // Orange cheese rind on the left
            val rindOrange = Color(0xFFFF9100)
            // Crater shadow color
            val craterYellow = Color(0xFFFBC02D).copy(alpha = 0.8f)
            // Outer navy outline
            val navyOutline = Color(0xFF0F1B2F)
            
            // Draw rind (behind cheese slice, curve on the left side)
            val rindPath = Path().apply {
                moveTo(w * 0.15f, h * 0.25f)
                quadraticBezierTo(w * 0.08f, h * 0.5f, w * 0.15f, h * 0.75f)
                lineTo(w * 0.2f, h * 0.73f)
                quadraticBezierTo(w * 0.13f, h * 0.5f, w * 0.2f, h * 0.27f)
                close()
            }
            
            // Draw rind first
            drawPath(path = rindPath, color = rindOrange)
            
            // Draw main cheese body
            drawPath(path = cheesePath, color = cheeseYellow)
            
            // Draw circular Swiss cheese holes (craters)
            // Hole 1 (Middle-left)
            drawCircle(color = craterYellow, radius = w * 0.08f, center = Offset(w * 0.35f, h * 0.42f))
            // Hole 2 (Bottom-middle)
            drawCircle(color = craterYellow, radius = w * 0.06f, center = Offset(w * 0.52f, h * 0.65f))
            // Hole 3 (Top-right)
            drawCircle(color = craterYellow, radius = w * 0.05f, center = Offset(w * 0.68f, h * 0.42f))
            // Hole 4 (Left edge half-cut)
            drawCircle(color = craterYellow, radius = w * 0.04f, center = Offset(w * 0.22f, h * 0.58f))

            // Draw cute face on the cheese itself! (Big anime eyes and a happy smile)
            val eyeColor = Color(0xFF1E2638)
            // Left Eye
            drawCircle(color = eyeColor, radius = w * 0.04f, center = Offset(w * 0.44f, h * 0.48f))
            drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.43f, h * 0.46f)) // Sparkle
            
            // Right Eye
            drawCircle(color = eyeColor, radius = w * 0.04f, center = Offset(w * 0.60f, h * 0.52f))
            drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.59f, h * 0.50f)) // Sparkle

            // Tiny happy smile
            val smilePath = Path().apply {
                arcTo(
                    rect = Rect(
                        left = w * 0.48f,
                        top = h * 0.53f,
                        right = w * 0.56f,
                        bottom = h * 0.61f
                    ),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = true
                )
            }
            drawPath(path = smilePath, color = eyeColor, style = Stroke(width = w * 0.025f, cap = StrokeCap.Round))

            // Tiny rosy cheeks
            drawCircle(color = Color(0xFFFF8A80), radius = w * 0.03f, center = Offset(w * 0.38f, h * 0.52f))
            drawCircle(color = Color(0xFFFF8A80), radius = w * 0.03f, center = Offset(w * 0.65f, h * 0.57f))

            // Outline of the whole cheese wedge for premium high-contrast vector look
            drawPath(
                path = cheesePath,
                color = navyOutline,
                style = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
            )
            drawPath(
                path = rindPath,
                color = navyOutline,
                style = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Wordmark with separated custom cheese icon on top and thick outlined "KEJU" text below.
 * Fully bespoke cartoonish brand identity for KEJU!
 */
@Composable
fun KejuLogo(
    modifier: Modifier = Modifier,
    showText: Boolean = true, // Matches prior signature for compatibility
    logoSize: Dp = 120.dp
) {
    val scaleFactor = logoSize.value / 120f
    val textFontSize = (36 * scaleFactor).sp
    val letterSpacing = (1 * scaleFactor).sp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        // 1. High-contrast deep royal blue outline layer (Back)
        Text(
            text = "KEJU",
            color = Color(0xFF0033A0), // Deep royal blue outline
            fontSize = textFontSize,
            fontWeight = FontWeight.Black,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = letterSpacing,
            style = androidx.compose.ui.text.TextStyle(
                drawStyle = Stroke(
                    width = 14f * scaleFactor,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            )
        )

        // 2. Bright yellow fill layer (Front)
        Text(
            text = "KEJU",
            color = Color(0xFFFFEA00), // Vibrant cheese yellow
            fontSize = textFontSize,
            fontWeight = FontWeight.Black,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = letterSpacing
        )
    }
}

// Aliases for compatibility
@Composable
fun MooningLogo(
    modifier: Modifier = Modifier,
    showText: Boolean = true,
    logoSize: Dp = 120.dp
) {
    KejuLogo(modifier = modifier, showText = showText, logoSize = logoSize)
}

@Composable
fun MooningIcon(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    KejuIcon(modifier = modifier, size = size)
}

/**
 * 5 Unique Mascot Poses of a cute little mouse:
 * 1. HUNGRY: Waving and licking its lips near a floating cheese wedge. (Landing Screen)
 * 2. SEARCHING: Wearing a monocle or holding a magnifying glass to locate helper categories. (Hirer/Search Screen)
 * 3. WORKING: Wearing a cute orange hardhat and wielding a tiny grey wrench. (Worker Profiles & Dashboard Screen)
 * 4. CHATTING: Wearing communication headset and smiling happily. (Chat screen)
 * 5. CELEBRATING: Cheering and holding a giant 5-point golden star! (Client Review Hub Screen)
 */
enum class MousePose {
    HUNGRY,
    SEARCHING,
    WORKING,
    CHATTING,
    CELEBRATING
}

@Composable
fun MouseMascot(
    pose: MousePose,
    modifier: Modifier = Modifier,
    mascotSize: Dp = 64.dp
) {
    Box(
        modifier = modifier.size(mascotSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.55f // Centered slightly lower to leave room for large mouse ears

            // Colors
            val mouseGrey = Color(0xFFCFD8DC)
            val pinkInner = Color(0xFFFF8A80)
            val eyeColor = Color(0xFF1E2638)
            val outlineColor = Color(0xFF0F1B2F)
            val yellowGold = Color(0xFFFFD54F)

            // DRAW MOUSE TAIL (Pink curvy tail)
            val tailPath = Path().apply {
                moveTo(cx - w * 0.2f, cy + h * 0.25f)
                quadraticBezierTo(cx - w * 0.45f, cy + h * 0.3f, cx - w * 0.4f, cy + h * 0.1f)
                quadraticBezierTo(cx - w * 0.35f, cy - h * 0.1f, cx - w * 0.5f, cy - h * 0.05f)
            }
            drawPath(
                path = tailPath,
                color = pinkInner,
                style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
            )
            drawPath(
                path = tailPath,
                color = outlineColor,
                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
            )
            drawPath(
                path = tailPath,
                color = pinkInner,
                style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
            )

            // DRAW MOUSE EARS
            // Left Ear
            val leCx = cx - w * 0.22f
            val leCy = cy - h * 0.28f
            val earRadius = w * 0.22f
            drawCircle(color = outlineColor, radius = earRadius, center = Offset(leCx, leCy))
            drawCircle(color = mouseGrey, radius = earRadius - w * 0.03f, center = Offset(leCx, leCy))
            drawCircle(color = pinkInner, radius = earRadius * 0.65f, center = Offset(leCx, leCy))

            // Right Ear
            val reCx = cx + w * 0.22f
            val reCy = cy - h * 0.28f
            drawCircle(color = outlineColor, radius = earRadius, center = Offset(reCx, reCy))
            drawCircle(color = mouseGrey, radius = earRadius - w * 0.03f, center = Offset(reCx, reCy))
            drawCircle(color = pinkInner, radius = earRadius * 0.65f, center = Offset(reCx, reCy))

            // DRAW MOUSE BODY / HEAD (Oval shaped mouse body)
            val bodyWidth = w * 0.52f
            val bodyHeight = h * 0.58f
            drawOval(
                color = outlineColor,
                topLeft = Offset(cx - bodyWidth / 2f, cy - bodyHeight / 2f),
                size = Size(bodyWidth, bodyHeight)
            )
            drawOval(
                color = mouseGrey,
                topLeft = Offset(cx - (bodyWidth - w * 0.06f) / 2f, cy - (bodyHeight - w * 0.06f) / 2f),
                size = Size(bodyWidth - w * 0.06f, bodyHeight - w * 0.06f)
            )

            // White soft belly patch
            drawOval(
                color = Color.White.copy(alpha = 0.6f),
                topLeft = Offset(cx - (bodyWidth * 0.6f) / 2f, cy),
                size = Size(bodyWidth * 0.6f, bodyHeight * 0.35f)
            )

            // DRAW MOUSE EYES
            val eyeRadius = w * 0.045f
            val eyeLeftX = cx - w * 0.11f
            val eyeRightX = cx + w * 0.11f
            val eyeY = cy - h * 0.06f

            // Left Eye
            drawCircle(color = eyeColor, radius = eyeRadius, center = Offset(eyeLeftX, eyeY))
            drawCircle(color = Color.White, radius = eyeRadius * 0.35f, center = Offset(eyeLeftX - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f))

            // Right Eye
            drawCircle(color = eyeColor, radius = eyeRadius, center = Offset(eyeRightX, eyeY))
            drawCircle(color = Color.White, radius = eyeRadius * 0.35f, center = Offset(eyeRightX - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f))

            // DRAW PINK NOSE
            val noseY = cy + h * 0.03f
            drawCircle(color = pinkInner, radius = w * 0.045f, center = Offset(cx, noseY))
            drawCircle(color = outlineColor, radius = w * 0.045f, center = Offset(cx, noseY), style = Stroke(width = w * 0.015f))

            // WHISKERS
            // Left whiskers
            drawLine(color = outlineColor, start = Offset(cx - w * 0.06f, noseY), end = Offset(cx - w * 0.24f, noseY - h * 0.03f), strokeWidth = w * 0.015f)
            drawLine(color = outlineColor, start = Offset(cx - w * 0.06f, noseY), end = Offset(cx - w * 0.26f, noseY + h * 0.02f), strokeWidth = w * 0.015f)
            // Right whiskers
            drawLine(color = outlineColor, start = Offset(cx + w * 0.06f, noseY), end = Offset(cx + w * 0.24f, noseY - h * 0.03f), strokeWidth = w * 0.015f)
            drawLine(color = outlineColor, start = Offset(cx + w * 0.06f, noseY), end = Offset(cx + w * 0.26f, noseY + h * 0.02f), strokeWidth = w * 0.015f)

            // HAPPY SMILE
            val mouthPath = Path().apply {
                arcTo(
                    rect = Rect(cx - w * 0.05f, noseY + h * 0.02f, cx + w * 0.05f, noseY + h * 0.08f),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = true
                )
            }
            drawPath(path = mouthPath, color = outlineColor, style = Stroke(width = w * 0.02f, cap = StrokeCap.Round))

            // ROSY CHEEKS
            drawCircle(color = pinkInner.copy(alpha = 0.5f), radius = w * 0.035f, center = Offset(cx - w * 0.17f, cy + h * 0.02f))
            drawCircle(color = pinkInner.copy(alpha = 0.5f), radius = w * 0.035f, center = Offset(cx + w * 0.17f, cy + h * 0.02f))

            // DRAW POSE-SPECIFIC ACCESSORIES
            when (pose) {
                MousePose.HUNGRY -> {
                    // Draw a tiny cartoon wedge of yellow cheese next to the mouse (lick lips look!)
                    val cheeseW = w * 0.22f
                    val cheeseH = h * 0.2f
                    val chX = cx + w * 0.18f
                    val chY = cy + h * 0.1f

                    val cheesePath = Path().apply {
                        moveTo(chX, chY)
                        lineTo(chX + cheeseW, chY - cheeseH * 0.3f)
                        lineTo(chX + cheeseW * 0.6f, chY + cheeseH * 0.8f)
                        close()
                    }
                    // Yellow Cheese fill
                    drawPath(path = cheesePath, color = yellowGold)
                    // Outline
                    drawPath(path = cheesePath, color = outlineColor, style = Stroke(width = w * 0.02f))
                    // Holes
                    drawCircle(color = Color(0xFFF9A825), radius = cheeseW * 0.18f, center = Offset(chX + cheeseW * 0.5f, chY + cheeseH * 0.1f))
                    drawCircle(color = Color(0xFFF9A825), radius = cheeseW * 0.14f, center = Offset(chX + cheeseW * 0.6f, chY + cheeseH * 0.4f))
                }

                MousePose.SEARCHING -> {
                    // Holding a cute blue magnifying glass
                    val handleX = cx - w * 0.12f
                    val handleY = cy + h * 0.08f
                    // Draw handle
                    drawLine(
                        color = outlineColor,
                        start = Offset(handleX, handleY),
                        end = Offset(handleX - w * 0.18f, handleY + h * 0.18f),
                        strokeWidth = w * 0.035f,
                        cap = StrokeCap.Round
                    )
                    // Draw lens rim
                    val lensX = handleX - w * 0.15f
                    val lensY = handleY + h * 0.15f
                    drawCircle(color = Color(0xFF81D4FA), radius = w * 0.1f, center = Offset(lensX, lensY))
                    drawCircle(color = outlineColor, radius = w * 0.1f, center = Offset(lensX, lensY), style = Stroke(width = w * 0.025f))
                    // Gleam
                    drawLine(
                        color = Color.White,
                        start = Offset(lensX - w * 0.04f, lensY - w * 0.04f),
                        end = Offset(lensX + w * 0.02f, lensY + w * 0.02f),
                        strokeWidth = w * 0.015f,
                        cap = StrokeCap.Round
                    )
                }

                MousePose.WORKING -> {
                    // Wear a bright orange construction hardhat on top of head!
                    val hatW = w * 0.44f
                    val hatH = h * 0.14f
                    val hatX = cx - hatW / 2f
                    val hatY = cy - h * 0.48f

                    val hatPath = Path().apply {
                        arcTo(
                            rect = Rect(hatX, hatY, hatX + hatW, hatY + hatH * 2f),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 180f,
                            forceMoveTo = true
                        )
                        // Rim of helmet
                        lineTo(hatX + hatW + w * 0.04f, hatY + hatH)
                        lineTo(hatX - w * 0.04f, hatY + hatH)
                        close()
                    }
                    drawPath(path = hatPath, color = Color(0xFFFF6D00)) // Bright orange builder hat
                    drawPath(path = hatPath, color = outlineColor, style = Stroke(width = w * 0.02f))
                }

                MousePose.CHATTING -> {
                    // Red communication headphones!
                    val headArc = Path().apply {
                        arcTo(
                            rect = Rect(cx - w * 0.24f, cy - h * 0.42f, cx + w * 0.24f, cy - h * 0.1f),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 180f,
                            forceMoveTo = true
                        )
                    }
                    drawPath(path = headArc, color = Color(0xFFD50000), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round))
                    drawPath(path = headArc, color = outlineColor, style = Stroke(width = w * 0.07f, cap = StrokeCap.Round))
                    drawPath(path = headArc, color = Color(0xFFD50000), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round))

                    // Earmuff Left
                    drawCircle(color = outlineColor, radius = w * 0.08f, center = Offset(cx - w * 0.24f, cy - h * 0.25f))
                    drawCircle(color = Color(0xFFD50000), radius = w * 0.06f, center = Offset(cx - w * 0.24f, cy - h * 0.25f))

                    // Earmuff Right
                    drawCircle(color = outlineColor, radius = w * 0.08f, center = Offset(cx + w * 0.24f, cy - h * 0.25f))
                    drawCircle(color = Color(0xFFD50000), radius = w * 0.06f, center = Offset(cx + w * 0.24f, cy - h * 0.25f))
                }

                MousePose.CELEBRATING -> {
                    // Holding a shiny yellow 5-point star
                    val starX = cx + w * 0.14f
                    val starY = cy - h * 0.05f
                    val r = w * 0.15f
                    
                    val starPath = Path().apply {
                        // Math for a simple 5-pointed star
                        for (i in 0..10) {
                            val angle = i * Math.PI / 5 - Math.PI / 2
                            val radiusLen = if (i % 2 == 0) r else r * 0.4f
                            val px = starX + Math.cos(angle).toFloat() * radiusLen
                            val py = starY + Math.sin(angle).toFloat() * radiusLen
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(path = starPath, color = Color(0xFFFFD54F))
                    drawPath(path = starPath, color = outlineColor, style = Stroke(width = w * 0.02f))
                }
            }
        }
    }
}

package com.example.ui.companion

import android.graphics.Color.parseColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun ChibiCompanionView(
    gender: String, // BOY or GIRL
    hairColorHex: String, // Hex string
    outfitTheme: String, // UNIFORM, HOODIE, CASUAL, MAID_BUTLER
    expression: String, // happy, excited, sleepy, worried, cheering
    modifier: Modifier = Modifier
) {
    // Elegant soft bouncing animation for a high-feeling professional liveness
    val infiniteTransition = rememberInfiniteTransition(label = "ChibiBounce")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BounceY"
    )

    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreathScale"
    )

    // Parse safety for colors
    val hairColor = remember(hairColorHex) {
        try {
            Color(parseColor(hairColorHex))
        } catch (e: Exception) {
            Color(0xFFFEA3B4) // Soft Pastel Pink
        }
    }

    val shadowColor = Color(0x20000000)
    val skinColor = Color(0xFFFFE0D0)
    val skinShadowColor = Color(0xFFF2CBB5)
    val eyeColor = Color(0xFF333333)

    // Determine outfit colors
    val outfitMainColor = when (outfitTheme.uppercase()) {
        "UNIFORM" -> Color(0xFF5C6BC0) // Indigo Blue blazer/sailor
        "HOODIE" -> Color(0xFF81C784) // Soft green hoodie
        "CASUAL" -> Color(0xFFFFB74D) // Gentle Orange tee
        "MAID_BUTLER" -> Color(0xFF424242) // Dark butler suit
        else -> Color(0xFFEC407A) // Pink casual
    }
    val outfitAccentColor = when (outfitTheme.uppercase()) {
        "UNIFORM" -> Color(0xFFFFEB3B) // Gold buttons/lines
        "HOODIE" -> Color(0xFFE8F5E9) // Milk white strings
        "CASUAL" -> Color(0xFFECEFF1) // White collar
        "MAID_BUTLER" -> Color(0xFFFFFFFF) // White apron/shirt
        else -> Color(0xFFF8BBD0)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(240.dp)
                .offset(y = bounceOffset.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            val centerX = canvasWidth / 2f
            val centerY = canvasHeight / 2f

            // Character dimensions scaling with breathing
            val faceRadius = 45f * breathingScale
            val headY = centerY - 15f

            // 1. Draw Body & Outfit
            val bodyWidth = 60f * breathingScale
            val bodyHeight = 55f
            val bodyY = headY + faceRadius - 10f

            // Shoulder curves
            val bodyPath = Path().apply {
                moveTo(centerX - bodyWidth / 2f, bodyY + bodyHeight)
                lineTo(centerX - bodyWidth * 0.4f, bodyY)
                lineTo(centerX + bodyWidth * 0.4f, bodyY)
                lineTo(centerX + bodyWidth / 2f, bodyY + bodyHeight)
                close()
            }
            drawPath(bodyPath, outfitMainColor)

            // Outfit specific highlights
            when (outfitTheme.uppercase()) {
                "UNIFORM" -> {
                    // Draw white sailor triangle/collar
                    val collarPath = Path().apply {
                        moveTo(centerX - bodyWidth * 0.35f, bodyY)
                        lineTo(centerX, bodyY + bodyHeight * 0.5f)
                        lineTo(centerX + bodyWidth * 0.35f, bodyY)
                        close()
                    }
                    drawPath(collarPath, Color.White)
                    
                    // Tiny bow or tie
                    val tiePath = Path().apply {
                        moveTo(centerX - 8f, bodyY + bodyHeight * 0.2f)
                        lineTo(centerX + 8f, bodyY + bodyHeight * 0.2f)
                        lineTo(centerX, bodyY + bodyHeight * 0.6f)
                        close()
                    }
                    drawPath(tiePath, Color.Red)
                }
                "HOODIE" -> {
                    // Cute drawstring pocket
                    drawRoundRect(
                        color = outfitAccentColor,
                        topLeft = Offset(centerX - bodyWidth * 0.25f, bodyY + bodyHeight * 0.4f),
                        size = Size(bodyWidth * 0.5f, bodyHeight * 0.4f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    // Draw hoodie hood behind head
                    drawCircle(
                        color = outfitMainColor,
                        radius = faceRadius * 1.15f,
                        center = Offset(centerX, headY)
                    )
                }
                "MAID_BUTLER" -> {
                    if (gender.uppercase() == "GIRL") {
                        // Drawing White Apron
                        val apronPath = Path().apply {
                            moveTo(centerX - bodyWidth * 0.3f, bodyY + bodyHeight * 0.2f)
                            lineTo(centerX + bodyWidth * 0.3f, bodyY + bodyHeight * 0.2f)
                            lineTo(centerX + bodyWidth * 0.4f, bodyY + bodyHeight)
                            lineTo(centerX - bodyWidth * 0.4f, bodyY + bodyHeight)
                            close()
                        }
                        drawPath(apronPath, outfitAccentColor)
                        
                        // Apron Straps
                        drawCircle(color = outfitAccentColor, radius = 5f, center = Offset(centerX - bodyWidth * 0.2f, bodyY + bodyHeight * 0.3f))
                        drawCircle(color = outfitAccentColor, radius = 5f, center = Offset(centerX + bodyWidth * 0.2f, bodyY + bodyHeight * 0.3f))
                    } else {
                        // Drawing Butler White Shirt triangular opening
                        val vPath = Path().apply {
                            moveTo(centerX - 10f, bodyY)
                            lineTo(centerX, bodyY + 25f)
                            lineTo(centerX + 10f, bodyY)
                            close()
                        }
                        drawPath(vPath, Color.White)
                        // Tiny red/black bowtie
                        drawCircle(color = Color.Red, radius = 6f, center = Offset(centerX, bodyY + 8f))
                    }
                }
                else -> {
                    // Casual T-Shirt round collar
                    drawCircle(
                        color = outfitAccentColor,
                        radius = 16f,
                        center = Offset(centerX, bodyY)
                    )
                }
            }

            // Hands
            drawCircle(color = skinColor, radius = 10f, center = Offset(centerX - bodyWidth * 0.5f, bodyY + bodyHeight * 0.7f))
            drawCircle(color = skinColor, radius = 10f, center = Offset(centerX + bodyWidth * 0.5f, bodyY + bodyHeight * 0.7f))

            // 2. Chibi Face Base
            drawCircle(
                color = skinShadowColor,
                radius = faceRadius,
                center = Offset(centerX, headY + 3f)
            )
            drawCircle(
                color = skinColor,
                radius = faceRadius,
                center = Offset(centerX, headY)
            )

            // Rosy Blushing Cheeks (Excited or Cheering or Happy)
            if (expression == "excited" || expression == "cheering" || expression == "happy") {
                drawCircle(
                    color = Color(0x40FF8A80), // Soft warm red blush
                    radius = 14f,
                    center = Offset(centerX - faceRadius * 0.6f, headY + 12f)
                )
                drawCircle(
                    color = Color(0x40FF8A80),
                    radius = 14f,
                    center = Offset(centerX + faceRadius * 0.6f, headY + 12f)
                )
            }

            // Worry lines for worried look
            if (expression == "worried") {
                // Blue forehead tint
                val worryBgPath = Path().apply {
                    moveTo(centerX - faceRadius * 0.4f, headY - faceRadius * 0.6f)
                    lineTo(centerX + faceRadius * 0.4f, headY - faceRadius * 0.6f)
                    lineTo(centerX + faceRadius * 0.3f, headY - faceRadius * 0.2f)
                    lineTo(centerX - faceRadius * 0.3f, headY - faceRadius * 0.2f)
                    close()
                }
                drawPath(worryBgPath, Color(0x2029B6F6)) // light icy blue translucent
                
                // Fine lines
                drawLine(Color(0xFF03A9F4), Offset(centerX - 10f, headY - faceRadius * 0.5f), Offset(centerX - 10f, headY - faceRadius * 0.3f), strokeWidth = 2f)
                drawLine(Color(0xFF03A9F4), Offset(centerX, headY - faceRadius * 0.5f), Offset(centerX, headY - faceRadius * 0.3f), strokeWidth = 2f)
                drawLine(Color(0xFF03A9F4), Offset(centerX + 10f, headY - faceRadius * 0.5f), Offset(centerX + 10f, headY - faceRadius * 0.3f), strokeWidth = 2f)
            }

            // 3. Draw Eyes based on Expression
            val eyeSpacing = faceRadius * 0.4f
            val eyeY = headY + 5f

            when (expression.lowercase()) {
                "happy" -> {
                    // Arched happy eyes (^-^ style)
                    val leftEyePath = Path().apply {
                        moveTo(centerX - eyeSpacing - 12f, eyeY + 4f)
                        quadraticTo(centerX - eyeSpacing, eyeY - 8f, centerX - eyeSpacing + 12f, eyeY + 4f)
                    }
                    val rightEyePath = Path().apply {
                        moveTo(centerX + eyeSpacing - 12f, eyeY + 4f)
                        quadraticTo(centerX + eyeSpacing, eyeY - 8f, centerX + eyeSpacing + 12f, eyeY + 4f)
                    }
                    drawPath(leftEyePath, eyeColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
                    drawPath(rightEyePath, eyeColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
                }
                "excited" -> {
                    // Big round circular pupils with starry white shine
                    drawCircle(color = eyeColor, radius = 12f, center = Offset(centerX - eyeSpacing, eyeY))
                    drawCircle(color = eyeColor, radius = 12f, center = Offset(centerX + eyeSpacing, eyeY))
                    
                    // Star shines (white crosses/stars)
                    drawCircle(color = Color.White, radius = 4f, center = Offset(centerX - eyeSpacing - 4f, eyeY - 4f))
                    drawCircle(color = Color.White, radius = 2.5f, center = Offset(centerX - eyeSpacing + 4f, eyeY + 4f))
                    drawCircle(color = Color.White, radius = 4f, center = Offset(centerX + eyeSpacing - 4f, eyeY - 4f))
                    drawCircle(color = Color.White, radius = 2.5f, center = Offset(centerX + eyeSpacing + 4f, eyeY + 4f))
                }
                "sleepy" -> {
                    // Drowsy flat horizontal line eyes
                    drawLine(eyeColor, Offset(centerX - eyeSpacing - 12f, eyeY), Offset(centerX - eyeSpacing + 12f, eyeY), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(eyeColor, Offset(centerX + eyeSpacing - 12f, eyeY), Offset(centerX + eyeSpacing + 12f, eyeY), strokeWidth = 5f, cap = StrokeCap.Round)
                }
                "worried" -> {
                    // Dumbbell / teardrop / diagonal slanting eyes
                    drawLine(eyeColor, Offset(centerX - eyeSpacing - 10f, eyeY - 4f), Offset(centerX - eyeSpacing + 10f, eyeY + 6f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(eyeColor, Offset(centerX + eyeSpacing - 10f, eyeY + 6f), Offset(centerX + eyeSpacing + 10f, eyeY - 4f), strokeWidth = 5f, cap = StrokeCap.Round)

                    // Sweat drop at cheek side
                    val sweatColor = Color(0xFF4FC3F7)
                    drawCircle(color = sweatColor, radius = 4f, center = Offset(centerX + faceRadius * 0.75f, headY + 15f))
                }
                "cheering" -> {
                    // Arch upward active determined eyes
                    drawCircle(color = eyeColor, radius = 10f, center = Offset(centerX - eyeSpacing, eyeY))
                    drawCircle(color = eyeColor, radius = 10f, center = Offset(centerX + eyeSpacing, eyeY))
                    
                    drawCircle(color = Color.White, radius = 3.5f, center = Offset(centerX - eyeSpacing - 2f, eyeY - 2f))
                    drawCircle(color = Color.White, radius = 3.5f, center = Offset(centerX + eyeSpacing - 2f, eyeY - 2f))

                    // Determined slanted eyebrows
                    drawLine(eyeColor, Offset(centerX - eyeSpacing - 12f, eyeY - 14f), Offset(centerX - eyeSpacing + 10f, eyeY - 8f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(eyeColor, Offset(centerX + eyeSpacing + 12f, eyeY - 14f), Offset(centerX + eyeSpacing - 10f, eyeY - 8f), strokeWidth = 3f, cap = StrokeCap.Round)
                }
                else -> { // Default normal eyes
                    drawCircle(color = eyeColor, radius = 10f, center = Offset(centerX - eyeSpacing, eyeY))
                    drawCircle(color = eyeColor, radius = 10f, center = Offset(centerX + eyeSpacing, eyeY))
                    drawCircle(color = Color.White, radius = 3f, center = Offset(centerX - eyeSpacing - 3f, eyeY - 3f))
                    drawCircle(color = Color.White, radius = 3f, center = Offset(centerX + eyeSpacing - 3f, eyeY - 3f))
                }
            }

            // 4. Draw Mouth based on Expression
            val mouthY = headY + 22f

            when (expression.lowercase()) {
                "happy" -> {
                    // Cute curve smile w style or open smile
                    val mouthPath = Path().apply {
                        moveTo(centerX - 8f, mouthY)
                        quadraticTo(centerX, mouthY + 10f, centerX + 8f, mouthY)
                    }
                    drawPath(mouthPath, eyeColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
                }
                "excited" -> {
                    // Open D-shape cute smiling mouth with tongue details!
                    val mouthPath = Path().apply {
                        moveTo(centerX - 10f, mouthY - 2f)
                        quadraticTo(centerX, mouthY + 14f, centerX + 10f, mouthY - 2f)
                        close()
                    }
                    drawPath(mouthPath, Color(0xFFD32F2F)) // Red outline/tongue fill
                    drawPath(mouthPath, eyeColor, style = Stroke(width = 3f))
                }
                "sleepy" -> {
                    // Small yawning circle `o`
                    drawCircle(
                        color = Color(0xFFB0BEC5), // dark inside mouth
                        radius = 6f,
                        center = Offset(centerX, mouthY)
                    )
                    drawCircle(
                        color = eyeColor,
                        radius = 6f,
                        center = Offset(centerX, mouthY),
                        style = Stroke(width = 3f)
                    )
                }
                "worried" -> {
                    // Wavy anxious/worried line mouth
                    val wavyPath = Path().apply {
                        moveTo(centerX - 10f, mouthY)
                        quadraticTo(centerX - 5f, mouthY - 4f, centerX, mouthY)
                        quadraticTo(centerX + 5f, mouthY + 4f, centerX + 10f, mouthY)
                    }
                    drawPath(wavyPath, eyeColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                }
                "cheering" -> {
                    // Wide circular cheering chant mouth (O shaped)
                    drawCircle(
                        color = Color(0xFFFF8A80),
                        radius = 9f,
                        center = Offset(centerX, mouthY)
                    )
                    drawCircle(
                        color = eyeColor,
                        radius = 9f,
                        center = Offset(centerX, mouthY),
                        style = Stroke(width = 4f)
                    )
                }
                else -> {
                    // Simple smile line
                    val simpleMouth = Path().apply {
                        moveTo(centerX - 6f, mouthY)
                        quadraticTo(centerX, mouthY + 5f, centerX + 6f, mouthY)
                    }
                    drawPath(simpleMouth, eyeColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                }
            }

            // 5. Hair (Draw over the face)
            // Draw back hair first
            if (gender.uppercase() == "GIRL") {
                // Long side hair or twintails
                // Left side/shoulder hair
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(centerX - faceRadius - 8f, headY - 10f),
                    size = Size(20f, faceRadius * 1.6f),
                    cornerRadius = CornerRadius(20f, 20f)
                )
                // Right side/shoulder hair
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(centerX + faceRadius - 12f, headY - 10f),
                    size = Size(20f, faceRadius * 1.6f),
                    cornerRadius = CornerRadius(20f, 20f)
                )

                // Girls ribbons/bows (e.g. pink)
                drawCircle(color = outfitAccentColor, radius = 9f, center = Offset(centerX - faceRadius - 5f, headY - 15f))
                drawCircle(color = outfitAccentColor, radius = 9f, center = Offset(centerX + faceRadius + 5f, headY - 15f))
            } else {
                // Boys hair shadow/back styling, short fluffy cut-out points
                drawCircle(
                    color = hairColor,
                    radius = faceRadius * 1.05f,
                    center = Offset(centerX, headY - 8f)
                )
            }

            // Top Head Hair Cap (unifies boy/girl scalp outline)
            val hairCapPath = Path().apply {
                moveTo(centerX - faceRadius - 4f, headY)
                quadraticTo(centerX, headY - faceRadius * 1.3f, centerX + faceRadius + 4f, headY)
                lineTo(centerX + faceRadius + 4f, headY - faceRadius * 0.4f)
                quadraticTo(centerX, headY - faceRadius * 1.4f, centerX - faceRadius - 4f, headY - faceRadius * 0.4f)
                close()
            }
            drawPath(hairCapPath, hairColor)

            // 6. Draw Bangs (front hair locks layered beautifully on front forehead)
            val bangsPath = Path().apply {
                // Start left temple
                moveTo(centerX - faceRadius, headY - 10f)
                // First lock draping down
                lineTo(centerX - faceRadius * 0.7f, headY - faceRadius * 0.2f)
                lineTo(centerX - faceRadius * 0.5f, headY - faceRadius * 0.6f)
                // Center left lock
                lineTo(centerX - faceRadius * 0.2f, headY - faceRadius * 0.1f)
                lineTo(centerX, headY - faceRadius * 0.5f)
                // Center right lock
                lineTo(centerX + faceRadius * 0.2f, headY - faceRadius * 0.1f)
                lineTo(centerX + faceRadius * 0.5f, headY - faceRadius * 0.6f)
                // Right temple drape
                lineTo(centerX + faceRadius * 0.7f, headY - faceRadius * 0.2f)
                lineTo(centerX + faceRadius, headY - 10f)
                // Close back on scalp top
                quadraticTo(centerX, headY - faceRadius * 1.4f, centerX - faceRadius, headY - 10f)
                close()
            }
            drawPath(bangsPath, hairColor)

            // Draw extra cute side long tuft lock for girl (Hime style bangs)
            if (gender.uppercase() == "GIRL") {
                val leftTuft = Path().apply {
                    moveTo(centerX - faceRadius * 0.95f, headY)
                    lineTo(centerX - faceRadius * 0.85f, headY + faceRadius * 0.8f)
                    lineTo(centerX - faceRadius * 0.65f, headY)
                    close()
                }
                val rightTuft = Path().apply {
                    moveTo(centerX + faceRadius * 0.95f, headY)
                    lineTo(centerX + faceRadius * 0.85f, headY + faceRadius * 0.8f)
                    lineTo(centerX + faceRadius * 0.65f, headY)
                    close()
                }
                drawPath(leftTuft, hairColor)
                drawPath(rightTuft, hairColor)
            } else {
                // Fluffy spike for boys on top
                val spikePath = Path().apply {
                    moveTo(centerX - 15f, headY - faceRadius * 1.1f)
                    lineTo(centerX - 5f, headY - faceRadius * 1.4f)
                    lineTo(centerX + 8f, headY - faceRadius * 1.1f)
                    close()
                }
                drawPath(spikePath, hairColor)
            }

            // Maid white head band or Butler mini-hat ornament if outfit is MAID_BUTLER
            if (outfitTheme.uppercase() == "MAID_BUTLER") {
                if (gender.uppercase() == "GIRL") {
                    // White lace headpiece
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(centerX - faceRadius * 0.5f, headY - faceRadius * 1.05f),
                        size = Size(faceRadius, 12f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(color = outfitAccentColor, radius = 4f, center = Offset(centerX, headY - faceRadius * 1.02f))
                } else {
                    // Small black top hat tilted slightly
                    val hatPath = Path().apply {
                        moveTo(centerX + 5f, headY - faceRadius * 1.1f)
                        lineTo(centerX + 35f, headY - faceRadius * 1.2f)
                        lineTo(centerX + 30f, headY - faceRadius * 1.45f)
                        lineTo(centerX + 10f, headY - faceRadius * 1.4f)
                        close()
                    }
                    drawPath(hatPath, Color(0xFF212121))
                    // Red band on hat
                    val hatBandPath = Path().apply {
                        moveTo(centerX + 7f, headY - faceRadius * 1.13f)
                        lineTo(centerX + 33f, headY - faceRadius * 1.23f)
                        lineTo(centerX + 31f, headY - faceRadius * 1.29f)
                        lineTo(centerX + 8f, headY - faceRadius * 1.19f)
                        close()
                    }
                    drawPath(hatBandPath, Color.Red)
                }
            }
        }
    }
}

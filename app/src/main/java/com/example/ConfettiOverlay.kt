package com.example

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ConfettiShape {
    RIBBON,
    CIRCLE,
    DIAMOND,
}

private data class ConfettiParticle(
    val colorIndex: Int,
    val shape: ConfettiShape,
    val angleRad: Float,
    val speedFactor: Float,
    val gravityFactor: Float,
    val sizeDp: Float,
    val spinSpeed: Float,
    val initialRotation: Float,
    val wobblePhase: Float,
    val wobbleAmpDp: Float,
)

private val DefaultConfettiPalette = listOf(
    Color(0xFFDD5336), // Coral primary
    Color(0xFFF2C45A), // Marigold gold
    Color(0xFF4F9D8A), // Warm sage teal
    Color(0xFFF6997E), // Soft peach
    Color(0xFF2B3540), // Deep slate ink
    Color(0xFFE86F8A), // Playful rose
)

/**
 * Celebratory confetti burst overlay drawn via Canvas that fires from the upper-center
 * area (right over the result card) without intercepting touch input.
 */
@Composable
fun ConfettiBurstOverlay(
    triggerKey: Int,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    if (triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }

    val particles = remember(triggerKey) {
        val rng = Random(triggerKey * 31 + 17)
        List(56) {
            // Fan upward and outward in a satisfying fountain arc around the result card
            val spreadDeg = rng.nextFloat() * 140f - 70f // -70°..+70° from straight up
            val fullArc = rng.nextFloat() < 0.28f
            val angleDeg = if (fullArc) {
                rng.nextFloat() * 360f
            } else {
                -90f + spreadDeg
            }
            ConfettiParticle(
                colorIndex = rng.nextInt(DefaultConfettiPalette.size),
                shape = when (rng.nextInt(3)) {
                    0 -> ConfettiShape.RIBBON
                    1 -> ConfettiShape.CIRCLE
                    else -> ConfettiShape.DIAMOND
                },
                angleRad = (angleDeg * PI / 180.0).toFloat(),
                speedFactor = if (fullArc) {
                    0.28f + rng.nextFloat() * 0.48f
                } else {
                    0.45f + rng.nextFloat() * 0.65f
                },
                gravityFactor = 0.65f + rng.nextFloat() * 0.45f,
                sizeDp = 5.5f + rng.nextFloat() * 5f,
                spinSpeed = (rng.nextFloat() * 540f + 180f) * if (rng.nextBoolean()) 1f else -1f,
                initialRotation = rng.nextFloat() * 360f,
                wobblePhase = rng.nextFloat() * (2f * PI.toFloat()),
                wobbleAmpDp = 6f + rng.nextFloat() * 14f,
            )
        }
    }

    val palette = remember(isDarkTheme) {
        if (isDarkTheme) {
            DefaultConfettiPalette.map { color ->
                if (color == Color(0xFF2B3540)) Color(0xFFF3F0EB) else color
            }
        } else {
            DefaultConfettiPalette
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1450, easing = LinearEasing),
        )
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("confetti_overlay"),
    ) {
        val originX = size.width * 0.5f
        val originY = size.height * 0.24f
        val baseBurstPx = size.minDimension * 0.72f
        val gravityPx = size.height * 0.62f

        // Smooth fade-out during the last 35% of the burst
        val globalAlpha = when {
            t < 0.62f -> 1f
            else -> ((1f - t) / 0.38f).coerceIn(0f, 1f)
        }

        // Gentle exponential air drag curve for snappy launch + soft float
        val dragT = 1f - (1f - t) * (1f - t) * (1f - t)

        particles.forEach { p ->
            val speed = baseBurstPx * p.speedFactor
            val wobbleX = sin(t * 9f + p.wobblePhase) * (p.wobbleAmpDp.dp.toPx()) * t

            val x = originX + cos(p.angleRad) * speed * dragT + wobbleX
            val y = originY + sin(p.angleRad) * speed * dragT + gravityPx * p.gravityFactor * t * t

            if (y > size.height + 40f || x < -40f || x > size.width + 40f) return@forEach

            val particleSize = p.sizeDp.dp.toPx()
            val color = palette[p.colorIndex].copy(alpha = globalAlpha)
            val rotation = p.initialRotation + p.spinSpeed * t
            val flipScale = (0.35f + 0.65f * kotlin.math.abs(cos(t * 10f + p.wobblePhase)))

            rotate(degrees = rotation, pivot = Offset(x, y)) {
                when (p.shape) {
                    ConfettiShape.RIBBON -> {
                        val w = particleSize * 1.45f
                        val h = particleSize * 0.58f * flipScale
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x - w / 2f, y - h / 2f),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(h * 0.3f, h * 0.3f),
                        )
                    }

                    ConfettiShape.CIRCLE -> {
                        drawCircle(
                            color = color,
                            radius = particleSize * 0.45f,
                            center = Offset(x, y),
                        )
                    }

                    ConfettiShape.DIAMOND -> {
                        val halfW = particleSize * 0.55f * flipScale
                        val halfH = particleSize * 0.7f
                        val path = Path().apply {
                            moveTo(x, y - halfH)
                            lineTo(x + halfW, y)
                            lineTo(x, y + halfH)
                            lineTo(x - halfW, y)
                            close()
                        }
                        drawPath(path = path, color = color)
                    }
                }
            }
        }
    }
}

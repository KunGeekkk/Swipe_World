package com.hfad.swipe_world

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// DESIGN TOKENS

 object Glass {
    val surface        = Color.White.copy(alpha = 0.08f)
    val surfaceMid     = Color.White.copy(alpha = 0.12f)
    val surfaceHigh    = Color.White.copy(alpha = 0.18f)
    val border         = Color.White.copy(alpha = 0.20f)
    val borderBright   = Color.White.copy(alpha = 0.35f)
    val shimmer        = Color.White.copy(alpha = 0.06f)
}

 object Palette {
    val deepPurple     = Color(0xFF1A0A2E)
    val midnightBlue   = Color(0xFF0A0E2E)
    val darkRuby       = Color(0xFF2E0A1A)
    val cosmicTeal     = Color(0xFF051820)
    val accentViolet   = Color(0xFF9B6FFF)
    val accentCyan     = Color(0xFF00E8FF)
    val accentPink     = Color(0xFFFF3E9D)
    val accentGold     = Color(0xFFFFD166)
    val textPrimary    = Color(0xFFF0EEFF)
    val textSecondary  = Color(0xFFB0A8CC)
    val textDim        = Color(0xFF6A6080)
    val knowGreen      = Color(0xFF00FF94)
    val unknownRed     = Color(0xFFFF3E6C)
}

  val GlassShape12  = RoundedCornerShape(12.dp)
  val GlassShape16  = RoundedCornerShape(16.dp)
  val GlassShape20  = RoundedCornerShape(20.dp)
  val GlassShape24  = RoundedCornerShape(24.dp)
  val GlassShape32  = RoundedCornerShape(32.dp)


// ANIMATED DEEP-SPACE BACKGROUND  (shared across the whole app)


@Composable
  fun DeepSpaceBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val inf = rememberInfiniteTransition(label = "bg")

    // four colour stops that slowly drift
    val c1 by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Reverse), label = "c1")
    val c2 by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Reverse), label = "c2")
    val c3 by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(11_000, easing = LinearEasing), RepeatMode.Reverse), label = "c3")
    val c4 by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(22_000, easing = LinearEasing), RepeatMode.Reverse), label = "c4")

    // subtle nebula pulse
    val pulse by inf.animateFloat(
        0.3f, 0.55f,
        infiniteRepeatable(tween(8_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                // ── base void ──────────────────────────────────────────────
                drawRect(Color(0xFF06040F))

                // ── fluid blob 1: purple-violet ────────────────────────────
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Palette.deepPurple.copy(alpha = 0.80f),
                            Color.Transparent
                        ),
                        radius = size.minDimension * 0.85f
                    ),
                    radius = size.minDimension * 0.85f,
                    center = Offset(
                        size.width  * (0.15f + c1 * 0.35f),
                        size.height * (0.10f + c2 * 0.25f)
                    )
                )

                // ── fluid blob 2: midnight blue ────────────────────────────
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Palette.midnightBlue.copy(alpha = 0.75f),
                            Color.Transparent
                        ),
                        radius = size.minDimension * 0.80f
                    ),
                    radius = size.minDimension * 0.80f,
                    center = Offset(
                        size.width  * (0.70f + c3 * 0.25f),
                        size.height * (0.60f + c4 * 0.30f)
                    )
                )

                // ── fluid blob 3: dark ruby ────────────────────────────────
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Palette.darkRuby.copy(alpha = 0.60f),
                            Color.Transparent
                        ),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(
                        size.width  * (0.80f - c2 * 0.30f),
                        size.height * (0.15f + c1 * 0.20f)
                    )
                )

                // ── fluid blob 4: teal ─────────────────────────────────────
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Palette.cosmicTeal.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        radius = size.minDimension * 0.60f
                    ),
                    radius = size.minDimension * 0.60f,
                    center = Offset(
                        size.width  * (0.25f + c4 * 0.20f),
                        size.height * (0.75f - c3 * 0.20f)
                    )
                )

                // ── nebula glow (centre) ────────────────────────────────────
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Palette.accentViolet.copy(alpha = pulse * 0.18f),
                            Color.Transparent
                        ),
                        radius = size.minDimension * 0.50f
                    ),
                    radius = size.minDimension * 0.50f,
                    center = Offset(size.width * 0.50f, size.height * 0.45f)
                )

                // ── star field ─────────────────────────────────────────────
                drawStarField(pulse)
            },
        content = content
    )
}

  fun DrawScope.drawStarField(twinkle: Float) {
    val rng = java.util.Random(42L)
    repeat(110) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        val r = rng.nextFloat() * 1.5f + 0.4f
        val base = rng.nextFloat() * 0.55f + 0.15f
        val alpha = (base + (twinkle - 0.4f) * rng.nextFloat()).coerceIn(0.05f, 0.85f)
        drawCircle(Color.White.copy(alpha = alpha), radius = r, center = Offset(x, y))
    }
}

// ───────────────────────────────────────────────────────────────────────────────
// GLASS MODIFIER HELPERS
// ───────────────────────────────────────────────────────────────────────────────

  fun Modifier.glassCard(
    shape: Shape        = GlassShape20,
    alpha: Float        = 0.10f,
    borderAlpha: Float  = 0.22f,
    elevation: Dp       = 0.dp
): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = alpha))
    .border(1.dp, Color.White.copy(alpha = borderAlpha), shape)

  fun Modifier.glassButton(shape: Shape = GlassShape32): Modifier = this
    .clip(shape)
    .background(
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.07f)
            )
        )
    )
    .border(
        1.dp,
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.10f)
            )
        ),
        shape
    )

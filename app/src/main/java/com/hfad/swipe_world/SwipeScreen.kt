package com.hfad.swipe_world

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// ───────────────────────────────────────────────────────────────────────────────
// 4. SWIPE SCREEN
// ───────────────────────────────────────────────────────────────────────────────

@Composable
fun SwipeScreen(viewModel: SwipeViewModel) {
    val currentWord by viewModel.currentWord.collectAsStateWithLifecycle()
    val unlearned   by viewModel.unlearnedWords.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

        // ── progress ring behind card ─────────────────────────────────────────
        val total   = (unlearned.size + 1).coerceAtLeast(1)
        val progress by animateFloatAsState((1f / total), tween(500), label = "prog")

        Canvas(modifier = Modifier.size(320.dp)) {
            val stroke = 1.5f
            drawCircle(
                color  = Color.White.copy(alpha = 0.06f),
                radius = size.minDimension / 2f - stroke,
                style  = androidx.compose.ui.graphics.drawscope.Stroke(stroke.dp.toPx())
            )
            drawArc(
                brush       = Brush.sweepGradient(listOf(Palette.accentViolet, Palette.accentCyan, Palette.accentViolet)),
                startAngle  = -90f,
                sweepAngle  = 360f * progress,
                useCenter   = false,
                style       = androidx.compose.ui.graphics.drawscope.Stroke(stroke.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        if (currentWord != null) {
            // Передаем ЦЕЛИКОМ всё слово, а не только его ID
            AnimatedContent(
                targetState = currentWord!!,
                transitionSpec = {
                    fadeIn(tween(350, easing = FastOutSlowInEasing)) +
                            scaleIn(tween(350), 0.88f) togetherWith
                            fadeOut(tween(200)) + scaleOut(tween(200), 1.06f)
                },
                label = "card_swap"
            ) { targetWord -> // ЯВНО называем параметр, чтобы студия не путалась!

                TinderWordCard(
                    word            = targetWord, // Используем слово из анимации
                    onSwipe         = { isKnown -> viewModel.swipeWord(isKnown) },
                    onFavoriteClick = { viewModel.toggleFavorite(targetWord.id) }
                )

            }
        } else {
            AllDoneCard()
        }

        // ── remaining count ───────────────────────────────────────────────────
        if (currentWord != null) {
            Text(
                "${unlearned.size} remaining",
                modifier   = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),
                fontSize   = 11.sp,
                letterSpacing = 2.sp,
                color      = Palette.textDim
            )
        }
    }
}

@Composable
private fun AllDoneCard() {
    val inf = rememberInfiniteTransition(label = "done")
    val sparkle by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(6_000, easing = LinearEasing)), label = "spark")

    Column(
        modifier = Modifier
            .size(280.dp, 180.dp)
            .glassCard(GlassShape24, 0.12f, 0.25f, 24.dp)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "✦",
            fontSize = 36.sp,
            modifier = Modifier.graphicsLayer { rotationZ = sparkle * 0.3f },
            color = Palette.accentGold
        )
        Spacer(Modifier.height(12.dp))
        Text("All done!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Palette.textPrimary)
        Text("Session complete", fontSize = 13.sp, color = Palette.textSecondary.copy(0.6f))
    }
}




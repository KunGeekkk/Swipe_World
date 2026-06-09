package com.hfad.swipe_world

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// ───────────────────────────────────────────────────────────────────────────────
// 6. TINDER WORD CARD
// ───────────────────────────────────────────────────────────────────────────────

@Composable
fun TinderWordCard(
    word: Word,
    onSwipe: (isKnown: Boolean) -> Unit,
    onFavoriteClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    // ── flip state ────────────────────────────────────────────────────────────
    var flipped by remember { mutableStateOf(false) }
    val rotY by animateFloatAsState(
        if (flipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 280f),
        label = "card_rot"
    )

    // ── drag state ────────────────────────────────────────────────────────────
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    val animOffX by animateFloatAsState(offsetX, spring(stiffness = Spring.StiffnessMediumLow), label = "drag_x")
    val animOffY by animateFloatAsState(offsetY, spring(stiffness = Spring.StiffnessMediumLow), label = "drag_y")

    val rotation       = (animOffX / 22f).coerceIn(-28f, 28f)
    val swipeThreshold = 280f

    // know / unknown stamp alpha
    val knowAlpha    = ((animOffX / swipeThreshold) * 1.4f).coerceIn(0f, 1f)
    val unknownAlpha = ((-animOffX / swipeThreshold) * 1.4f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .size(300.dp, 420.dp)
            .graphicsLayer {
                translationX = animOffX
                translationY = animOffY
                rotationZ    = rotation
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        scope.launch {
                            when {
                                offsetX > swipeThreshold  -> {
                                    offsetX = 1000f // Запускаем карточку далеко вправо
                                    kotlinx.coroutines.delay(250) // Ждем долю секунды, пока она летит
                                    onSwipe(true) // И ТОЛЬКО ТЕПЕРЬ меняем слово
                                }
                                offsetX < -swipeThreshold -> {
                                    offsetX = -1000f // Запускаем далеко влево
                                    kotlinx.coroutines.delay(250)
                                    onSwipe(false)
                                }
                                else -> {
                                    offsetX = 0f; offsetY = 0f // Если не дотянули, возвращаем в центр
                                }
                            }
                        }
                    },
                    onDragCancel = { offsetX = 0f; offsetY = 0f },
                    onDrag = { change, drag ->
                        change.consume()
                        offsetX += drag.x
                        offsetY += drag.y * 0.4f
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(onTap = { flipped = !flipped })
            }
    ) {
        // ── card FRONT ────────────────────────────────────────────────────────
        if (rotY <= 90f) {
            CardFace(
                modifier = Modifier.graphicsLayer { rotationY = rotY },
                front = true,
                word  = word,
                knowAlpha    = knowAlpha,
                unknownAlpha = unknownAlpha,
                currentRotationY = rotY,
                onFavoriteClick  = onFavoriteClick
            )
        }

        // ── card BACK ─────────────────────────────────────────────────────────
        if (rotY > 90f) {
            CardFace(
                modifier = Modifier.graphicsLayer { rotationY = rotY },
                front = false,
                word  = word,
                knowAlpha    = knowAlpha,
                unknownAlpha = unknownAlpha,
                currentRotationY = rotY,
                onFavoriteClick  = onFavoriteClick
            )
        }
    }
}

@Composable
private fun CardFace(
    modifier: Modifier,
    front: Boolean,
    word: Word,
    knowAlpha: Float,
    unknownAlpha: Float,
    currentRotationY: Float,
    onFavoriteClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .glassCard(GlassShape24, 0.12f, 0.25f, 32.dp)
    ) {
        // ── inner shimmer gradient ────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.09f), Color.Transparent)))
        )

        // ── language tag ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .graphicsLayer { if (!front) rotationY = 180f } // ИСПРАВЛЕНО: Анти-зеркало для плашки языка
                .clip(GlassShape32)
                .background(Color.White.copy(alpha = 0.10f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), GlassShape32)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(word.language, fontSize = 10.sp, letterSpacing = 2.sp, color = Palette.accentCyan.copy(0.80f))
        }

        // ── level pips ────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(18.dp)
                .graphicsLayer { if (!front) rotationY = 180f }, // ИСПРАВЛЕНО: Анти-зеркало для точек
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(5) { idx ->
                val filled = idx < word.level
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            if (filled) Palette.accentViolet.copy(0.85f) else Color.White.copy(0.12f),
                            CircleShape
                        )
                )
            }
        }

        // ── main text ─────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (front) {
                Text(word.wordText, fontSize = 38.sp, fontWeight = FontWeight.Black, color = Palette.textPrimary, textAlign = TextAlign.Center, lineHeight = 44.sp)
                Spacer(Modifier.height(14.dp))
                Text("tap to reveal", fontSize = 11.sp, letterSpacing = 2.sp, color = Palette.textDim, fontStyle = FontStyle.Italic)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                    Text(word.wordText, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Palette.textSecondary.copy(0.70f), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth(0.45f).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(0.20f), Color.Transparent))))
                    Spacer(Modifier.height(12.dp))
                    Text(word.translation, fontSize = 38.sp, fontWeight = FontWeight.Black, color = Palette.textPrimary, textAlign = TextAlign.Center, lineHeight = 44.sp)
                }
            }
        }

        // ── ЗНАЮ stamp ────────────────────────────────────────────────────────
        if (knowAlpha > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 20.dp, top = 60.dp)
                    .graphicsLayer { alpha = knowAlpha; rotationZ = -14f }
                    .clip(GlassShape12)
                    .border(2.5.dp, Palette.knowGreen.copy(alpha = 0.90f), GlassShape12)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("ЗНАЮ", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.knowGreen, letterSpacing = 3.sp)
            }
        }

        // ── НЕ ЗНАЮ stamp ─────────────────────────────────────────────────────
        if (unknownAlpha > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 20.dp, top = 60.dp)
                    .graphicsLayer { alpha = unknownAlpha; rotationZ = 14f }
                    .clip(GlassShape12)
                    .border(2.5.dp, Palette.unknownRed.copy(alpha = 0.90f), GlassShape12)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("НЕ ЗНАЮ", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Palette.unknownRed, letterSpacing = 2.sp)
            }
        }

        // ── favourite star ────────────────────────────────────────────────────
        FavoriteStarButton(
            isFavorite       = word.isFavorite,
            onClick          = onFavoriteClick,
            modifier         = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            currentRotationY = currentRotationY
        )

        // ── swipe hint arrows at bottom ───────────────────────────────────────
        // ИСПРАВЛЕНО: Убрано if(!front), теперь отображается на обеих сторонах
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 24.dp)
                .graphicsLayer { if (!front) rotationY = 180f }, // ИСПРАВЛЕНО: Анти-зеркало
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { Text("‹", fontSize = 16.sp, color = Palette.unknownRed.copy(0.50f - it * 0.13f)) }
            Spacer(Modifier.width(4.dp))
            Text("swipe", fontSize = 9.sp, letterSpacing = 2.sp, color = Palette.textDim)
            Spacer(Modifier.width(4.dp))
            repeat(3) { Text("›", fontSize = 16.sp, color = Palette.knowGreen.copy(0.26f + it * 0.13f)) }
        }
    }
}

// ───────────────────────────────────────────────────────────────────────────────
// 7. FAVORITE STAR BUTTON
// ───────────────────────────────────────────────────────────────────────────────

@Composable
fun FavoriteStarButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentRotationY: Float
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        when {
            pressed    -> 1.35f
            isFavorite -> 1.10f
            else       -> 1.00f
        },
        spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessHigh),
        label = "star_scale"
    )
    val inf = rememberInfiniteTransition(label = "star_glow")
    val glowPulse by inf.animateFloat(
        0.5f, 1f,
        infiniteRepeatable(tween(1_200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    Box(
        modifier = modifier
            .size(46.dp)
            .graphicsLayer {
                // counteract card flip so star never mirrors
                this.rotationY = -currentRotationY
                scaleX = scale
                scaleY = scale
            }
            .glassButton(CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress  = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap    = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // glow halo when favourite
        if (isFavorite) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Palette.accentGold.copy(alpha = glowPulse * 0.30f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
        }

        Text(
            if (isFavorite) "★" else "☆",
            fontSize = 20.sp,
            color    = if (isFavorite) Palette.accentGold else Palette.textDim.copy(0.65f)
        )
    }
}
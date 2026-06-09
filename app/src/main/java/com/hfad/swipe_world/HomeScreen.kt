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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle


// ───────────────────────────────────────────────────────────────────────────────
// 2. LANGUAGE SELECTION SCREEN
// ───────────────────────────────────────────────────────────────────────────────

@Composable
fun LanguageSelectionScreen(onSelectLanguage: (String) -> Unit) {
    val inf = rememberInfiniteTransition(label = "lang_glow")
    val glowAlpha by inf.animateFloat(
        0.3f, 0.7f,
        infiniteRepeatable(tween(2_400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // ── logotype ──────────────────────────────────────────────────────────
        Box(contentAlignment = Alignment.Center) {
            // outer glow ring
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Palette.accentViolet.copy(alpha = glowAlpha * 0.45f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .glassButton(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", fontSize = 26.sp, color = Palette.accentCyan.copy(alpha = 0.90f))
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "SWIPE WORLD",
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 10.sp,
            color = Palette.textPrimary
        )
        Text(
            "swipe your world",
            fontSize = 13.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 3.sp,
            color = Palette.textSecondary.copy(alpha = 0.60f)
        )

        Spacer(Modifier.height(52.dp))

        // ── language cards ─────────────────────────────────────────────────────
        LanguageCard(
            emoji    = "🇬🇧",
            label    = "English",
            sublabel = "International",
            accent   = Palette.accentCyan,
            onClick  = { onSelectLanguage("en") }
        )

        Spacer(Modifier.height(16.dp))

        LanguageCard(
            emoji    = "🇵🇱",
            label    = "Polski",
            sublabel = "Język polski",
            accent   = Palette.accentPink,
            onClick  = { onSelectLanguage("pl") }
        )

        Spacer(Modifier.height(56.dp))

        Text(
            "swipe to learn · tap to reveal",
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = Palette.textDim,
            fontStyle = FontStyle.Italic
        )
    }
}

@Composable
private fun LanguageCard(
    emoji: String,
    label: String,
    sublabel: String,
    accent: Color,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, spring(stiffness = Spring.StiffnessMediumLow), label = "lc_scale")
    val bgAlpha by animateFloatAsState(if (pressed) 0.18f else 0.10f, tween(120), label = "lc_bg")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .glassCard(GlassShape20, bgAlpha, 0.25f, 12.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
    ) {
        // left accent bar
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.90f), accent.copy(alpha = 0.30f))
                    )
                )
        )
        // top shimmer streak
        Box(
            modifier = Modifier
                .fillMaxWidth(0.60f)
                .height(1.dp)
                .align(Alignment.TopStart)
                .padding(start = 12.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.White.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.width(18.dp))
            Column {
                Text(label,    fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = Palette.textPrimary)
                Text(sublabel, fontSize = 12.sp, color = Palette.textSecondary.copy(alpha = 0.55f), letterSpacing = 1.sp)
            }
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = accent.copy(alpha = 0.70f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
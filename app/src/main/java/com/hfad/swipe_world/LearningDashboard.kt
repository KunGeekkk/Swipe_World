package com.hfad.swipe_world

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle


@Composable
fun LearningDashboardScreen(viewModel: SwipeViewModel) {
    val unlearned  by viewModel.unlearnedWords.collectAsStateWithLifecycle()
    val learned    by viewModel.learnedWords.collectAsStateWithLifecycle()
    val favorites  by viewModel.favoriteWords.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Учу" to unlearned.size, "Знаю" to learned.size, "Избранное" to favorites.size)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {

        // ── section header ────────────────────────────────────────────────────
        Spacer(Modifier.height(8.dp))
        Text(
            "LIBRARY",
            fontSize = 11.sp,
            letterSpacing = 4.sp,
            color = Palette.textDim,
            modifier = Modifier.padding(start = 4.dp)
        )
        Spacer(Modifier.height(14.dp))

        // ── segmented pill tabs ───────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .glassCard(GlassShape32, 0.08f, 0.18f)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            tabs.forEachIndexed { idx, (label, count) ->
                val selected = idx == activeTab
                val bgAlpha by animateFloatAsState(if (selected) 0.22f else 0f, tween(200), label = "seg_bg")

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(GlassShape32)
                        .background(Color.White.copy(alpha = bgAlpha))
                        .clickable { activeTab = idx },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) Palette.textPrimary else Palette.textSecondary.copy(0.55f)
                        )
                        if (count > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected)
                                            Brush.horizontalGradient(listOf(Palette.accentViolet.copy(0.8f), Palette.accentCyan.copy(0.8f)))
                                        else
                                            Brush.horizontalGradient(listOf(Color.White.copy(0.10f), Color.White.copy(0.10f)))
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("$count", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Palette.textDim)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // ── word list ─────────────────────────────────────────────────────────
        val wordList = when (activeTab) { 0 -> unlearned; 1 -> learned; else -> favorites }

        AnimatedContent(
            targetState  = activeTab,
            transitionSpec = {
                fadeIn(tween(280)) togetherWith fadeOut(tween(180))
            },
            label = "list_anim"
        ) { _ ->
            if (wordList.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Nothing here yet",
                        fontSize = 15.sp,
                        color    = Palette.textDim,
                        fontStyle = FontStyle.Italic
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(wordList, key = { it.id }) { word ->
                        WordListItem(word = word)
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun WordListItem(word: Word) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val alpha   by animateFloatAsState(if (visible) 1f else 0f, tween(360), label = "wi_alpha")
    val offsetY by animateFloatAsState(if (visible) 0f else 18f, tween(360, easing = FastOutSlowInEasing), label = "wi_off")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha; translationY = offsetY }
            .glassCard(GlassShape16, 0.09f, 0.18f, 8.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // level indicator dot
        val levelColor = when {
            word.level >= 3 -> Palette.knowGreen
            word.level >= 1 -> Palette.accentGold
            else            -> Palette.accentPink
        }
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(levelColor, CircleShape)
                .shadow(4.dp, CircleShape, spotColor = levelColor)
        )
        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(word.wordText,    fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(word.translation, fontSize = 12.sp, color = Palette.textSecondary.copy(0.60f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        if (word.isFavorite) {
            Text("★", fontSize = 14.sp, color = Palette.accentGold.copy(0.85f))
        }
    }
}
package com.hfad.swipe_world



import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlin.math.*




//APP ROOT SCREEN

@Composable
fun AppRootScreen(viewModel: SwipeViewModel) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()

    DeepSpaceBackground {
        AnimatedContent(
            targetState = selectedLanguage,
            transitionSpec = {
                fadeIn(tween(600)) + scaleIn(tween(600), initialScale = 0.94f) togetherWith
                        fadeOut(tween(400)) + scaleOut(tween(400), targetScale = 1.04f)
            },
            label = "root_nav"
        ) { lang ->
            if (lang == null) {
                LanguageSelectionScreen(onSelectLanguage = { viewModel.selectLanguage(it) })
            } else {
                MainScreen(viewModel = viewModel, onBackToMenu = { viewModel.exitToMenu() })
            }
        }
    }
}


//MAIN SCREEN  (TopBar + BottomDock + Content)


@Composable
fun MainScreen(viewModel: SwipeViewModel, onBackToMenu: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {

        //content area
        Column(modifier = Modifier.fillMaxSize()) {
            GlassTopBar(onBack = onBackToMenu)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 90.dp) // clear above floating dock
            ) {
                AnimatedContent(
                    targetState  = selectedTab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        slideInHorizontally(tween(380)) { it * dir } + fadeIn(tween(280)) togetherWith
                                slideOutHorizontally(tween(300)) { -it * dir } + fadeOut(tween(200))
                    },
                    label = "tab_content"
                ) { tab ->
                    when (tab) {
                        0 -> SwipeScreen(viewModel)
                        1 -> LearningDashboardScreen(viewModel)
                        else -> SwipeScreen(viewModel)
                    }
                }
            }
        }

        //floating bottom dock
        FloatingBottomDock(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

//Glass Top Bar

@Composable
private fun GlassTopBar(onBack: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, spring(stiffness = Spring.StiffnessHigh), label = "back_scale")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // back button
        Box(
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .glassButton(CircleShape)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                        onTap   = { onBack() }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Back",
                tint  = Palette.textPrimary,
                modifier = Modifier.size(16.dp)
            )
        }

        // centre title
        Text(
            "SWIPE WORLD",
            modifier = Modifier.align(Alignment.Center),
            fontSize  = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 5.sp,
            color = Palette.textSecondary
        )
    }
}

//Floating Bottom Dock

private data class DockItem(val icon: androidx.compose.ui.graphics.vector.ImageVector, val label: String)

@Composable
private fun FloatingBottomDock(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        DockItem(Icons.Rounded.Style,       "Swipe"),
        DockItem(Icons.Rounded.AutoStories, "Library")
    )

    val inf = rememberInfiniteTransition(label = "dock")
    val shimmerX by inf.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(3_000, easing = LinearEasing), RepeatMode.Restart),
        label = "shimX"
    )

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 20.dp)
            .wrapContentWidth()
    ) {
        // dock pill
        Row(
            modifier = Modifier
                .height(68.dp)
                .glassCard(GlassShape32, 0.13f, 0.28f, 28.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { idx, item ->
                DockTab(
                    item       = item,
                    isSelected = idx == selectedTab,
                    onClick    = { onTabSelected(idx) }
                )
                if (idx < items.lastIndex) {
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(1.dp))
                    )
                    Spacer(Modifier.width(4.dp))
                }
            }
        }
    }
}

@Composable
private fun DockTab(
    item: DockItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale    by animateFloatAsState(when { pressed -> 0.88f; isSelected -> 1.08f; else -> 1f }, spring(stiffness = Spring.StiffnessMedium), label = "dt_scale")
    val bgAlpha  by animateFloatAsState(if (isSelected) 0.22f else 0f, tween(220), label = "dt_bg")
    val iconAlpha by animateFloatAsState(if (isSelected) 1f else 0.45f, tween(220), label = "dt_ic")
    val iconColor = if (isSelected) Palette.accentCyan else Palette.textSecondary

    Box(
        modifier = Modifier
            .size(width = 80.dp, height = 56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(GlassShape20)
            .background(Color.White.copy(alpha = bgAlpha))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap   = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(
                item.icon,
                contentDescription = item.label,
                tint = iconColor.copy(alpha = iconAlpha),
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                item.label,
                fontSize   = 9.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                letterSpacing = 1.sp,
                color = iconColor.copy(alpha = iconAlpha * 0.85f)
            )
        }

        // selected underline accent
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .width(20.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Palette.accentCyan, Palette.accentViolet)),
                        RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}
package com.masjidassunnah.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.state.AppViewModel
import com.masjidassunnah.app.state.Tab
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.LocalReduceMotion
import com.masjidassunnah.app.ui.theme.Motion
import com.masjidassunnah.app.ui.theme.softShadow
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.animateDpAsState

/** Height of the floating tab bar itself. */
val TabBarHeight = 64.dp

/** Side/bottom breathing room around the floating bar. */
val TabBarMargin = 16.dp

/** How much clear space screens must leave at the bottom for the bar. */
val TabBarClearance: Dp = TabBarHeight + TabBarMargin * 2 + 8.dp

/**
 * Shows the branded splash until the first paint, then cross-fades into the tabs.
 */
@Composable
fun RootScreen(viewModel: AppViewModel) {
    val reduce = LocalReduceMotion.current

    LaunchedEffect(Unit) { viewModel.bootstrap() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brand.Surface),
    ) {
        AnimatedVisibility(
            visible = viewModel.phase == AppViewModel.Phase.READY,
            enter = fadeIn(Motion.easeOut(550)),
            exit = fadeOut(Motion.easeOut(550)),
        ) {
            MainTabs(viewModel = viewModel)
        }

        AnimatedVisibility(
            visible = viewModel.phase == AppViewModel.Phase.LOADING,
            enter = fadeIn(Motion.easeOut(if (reduce) 0 else 550)),
            exit = fadeOut(Motion.easeOut(if (reduce) 0 else 550)),
            modifier = Modifier.zIndex(1f),
        ) {
            LoadingScreen()
        }
    }
}

@Composable
private fun MainTabs(viewModel: AppViewModel) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomClearance = TabBarClearance + navBottom
    val hazeState = remember { HazeState() }

    // Android back moves to the previous *page*: an open detail closes first,
    // then the current tab unwinds to Home. Only Home's root exits the app.
    BackHandler(enabled = viewModel.detail != null || viewModel.tab != Tab.HOME) {
        when {
            viewModel.detail != null -> viewModel.detail = null
            else -> viewModel.tab = Tab.HOME
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Brand.Surface)) {
        // iOS keeps every tab's state alive and slides between them; AnimatedContent
        // + `rememberSaveable` scroll states inside each screen give the same feel.
        // The content is hazeSource, so the floating glass bar genuinely refracts it.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState),
        ) {
            AnimatedContent(
                targetState = viewModel.tab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val distance = 90
                    val from = if (forward) distance else -distance
                    val to = if (forward) -distance else distance
                    (fadeIn(Motion.easeOut(360)) +
                        slideInHorizontally(initialOffsetX = { from })) togetherWith
                        (fadeOut(Motion.easeOut(360)) +
                            slideOutHorizontally(targetOffsetX = { to }))
                },
                label = "tabTransition",
            ) { tab ->
                when (tab) {
                    Tab.HOME -> HomeScreen(viewModel = viewModel, bottomPadding = bottomClearance)
                    Tab.PRAYER -> PrayerScreen(viewModel = viewModel, bottomPadding = bottomClearance)
                    Tab.EVENTS -> EventsScreen(viewModel = viewModel, bottomPadding = bottomClearance)
                    Tab.SETTINGS -> SettingsScreen(viewModel = viewModel, bottomPadding = bottomClearance)
                }
            }
        }

        // The bar slides away when a detail screen is pushed — iOS push behaviour.
        AnimatedVisibility(
            visible = !viewModel.detailOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(Motion.easeOut(300)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(Motion.easeOut(300)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(2f),
        ) {
            LiquidGlassTabBar(
                selected = viewModel.tab,
                onSelect = { viewModel.tab = it },
                hazeState = hazeState,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = TabBarMargin + navBottom),
            )
        }
    }
}

/**
 * Android's counterpart of the iOS 26 Liquid Glass bar: a floating glass
 * capsule with a specular sheen, and a selection lens that glides between
 * items with a springy overshoot — the tap itself squishes the glass and a
 * haptic tick lands, so it feels physical, not painted on.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun LiquidGlassTabBar(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(percent = 50)
    val tabs = Tab.entries
    val haptic = LocalHapticFeedback.current
    val glassStyle = HazeMaterials.thin(Color.White)

    BoxWithConstraints(
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .height(TabBarHeight)
            .softShadow(shape)
            .clip(shape)
            // Real Liquid Glass: the bar refracts whatever scrolls beneath it.
            // Below API 31 the blur gracefully falls back to the tint alone.
            .hazeEffect(hazeState) {
                style = glassStyle
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.40f),
                    ),
                ),
            )
            .border(
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.95f),
                            Brand.Line.copy(alpha = 0.9f),
                        ),
                    ),
                ),
                shape = shape,
            )
            .padding(4.dp),
    ) {
        val itemWidth = maxWidth / tabs.size
        val density = LocalDensity.current
        val selectedIndex = tabs.indexOf(selected).coerceAtLeast(0)

        // The glass "lens" under the current tab — glides with a springy
        // overshoot, the way the iOS 26 selection capsule arrives.
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = animateDpAsState(
                    targetValue = itemWidth * selectedIndex,
                    animationSpec = Motion.spring(dampingRatio = 0.55f, stiffness = 500f),
                    label = "tabLens",
                ).value)
                .width(itemWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color.White.copy(alpha = 0.92f),
                        ),
                    ),
                )
                .border(
                    border = BorderStroke(1.dp, Brand.Line.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(percent = 50),
                ),
        )

        // Specular sheen — the thin light streak along the top of the glass.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.85f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        val itemWidthPx = with(density) { itemWidth.toPx() }
        var lastPicked by remember { mutableIntStateOf(-1) }
        fun tick() {
            if (Motion.haptics) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }

        // Hold the glass and slide: the selection follows the finger tab by
        // tab, with the pages switching underneath — the iOS bar's gesture.
        Row(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(itemWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            lastPicked = (offset.x / itemWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                            tick()
                            onSelect(tabs[lastPicked])
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val picked = (change.position.x / itemWidthPx)
                                .toInt().coerceIn(0, tabs.lastIndex)
                            if (picked != lastPicked) {
                                lastPicked = picked
                                tick()
                                onSelect(tabs[picked])
                            }
                        },
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (tab in tabs) {
                TabItem(
                    tab = tab,
                    selected = tab == selected,
                    onClick = {
                        if (Motion.haptics) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSelect(tab)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: Tab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) Brand.Green else Brand.Muted
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    // Selected icon springs up and settles; pressed icon squishes — the
    // physical two-stage response of the iOS 26 bar.
    val iconScale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.86f
            selected -> 1.12f
            else -> 1f
        },
        animationSpec = Motion.spring(dampingRatio = 0.45f, stiffness = 700f),
        label = "tabIconScale",
    )
    val labelAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.82f,
        animationSpec = Motion.easeOut(),
        label = "tabLabelAlpha",
    )

    Column(
        modifier = modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = tab.title
                this.selected = selected
                role = Role.Tab
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(21.dp)
                .scale(iconScale),
        )
        Text(
            text = tab.title,
            fontFamily = AppFonts.Inter,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint,
            modifier = Modifier
                .padding(top = 4.dp)
                .alpha(labelAlpha),
        )
    }
}

private val Tab.icon: ImageVector
    get() = when (this) {
        Tab.HOME -> Lucide.House
        Tab.PRAYER -> Lucide.Clock
        Tab.EVENTS -> Lucide.CalendarDays
        Tab.SETTINGS -> Lucide.Settings
    }

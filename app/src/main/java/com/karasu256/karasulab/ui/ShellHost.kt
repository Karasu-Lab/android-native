package com.karasu256.karasulab.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.karasu256.accounts.pages.settings.AccountMenuViewModel
import com.karasu256.accounts.pages.settings.LocalAccountMenu
import com.karasu256.accounts.ui.components.layout.PaneMaximizer
import com.ramcosta.composedestinations.generated.destinations.ShellLayoutDestination
import com.ramcosta.composedestinations.generated.destinations.SignInScreenDestination

internal data class ShellNavigation(
    val settings: Boolean,
    val listOutsideNavHost: Boolean,
    val onSelect: (Boolean) -> Unit,
)

internal val LocalShellNavigation =
    compositionLocalOf<ShellNavigation> { error("Missing ShellHost") }

internal enum class ShellPaneMode {
    Both,
    Content,
    Navigation,
}

@Composable
internal fun ShellHost(
    navController: NavHostController,
    accountMenu: AccountMenuViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    var settings by rememberSaveable { mutableStateOf(false) }
    var fraction by rememberSaveable { mutableFloatStateOf(0.38f) }
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val root = ShellLayoutDestination.route
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val panes =
            currentShellPanes(maxWidth).takeUnless { route == SignInScreenDestination.route }
        val resizable = panes != null && panes.minLeft < panes.maxLeft
        val hasDetail = route != null && route != root
        var selectedMode by remember(resizable) { mutableStateOf(ShellPaneMode.Both) }
        val mode = panes?.displayMode(hasDetail, selectedMode)
        val resize = remember(panes, hasDetail) { ShellResize() }
        var dragStart by remember(panes) { mutableStateOf<Dp?>(null) }
        val navigation =
            ShellNavigation(settings, panes != null) { selected ->
                resize.reset()
                selectedMode = ShellPaneMode.Both
                if (settings != selected) {
                    if (route != root) navController.popBackStack(root, inclusive = false)
                    settings = selected
                }
            }
        val targetPosition =
            when {
                panes == null -> 0.dp
                mode == ShellPaneMode.Navigation -> maxWidth
                mode == ShellPaneMode.Content -> -panes.dividerWidth
                else -> panes.navigationWidth(fraction)
            }
        val dragPosition = resize.position
        val animatedPosition by
            animateDpAsState(
                targetValue = dragPosition ?: targetPosition,
                animationSpec =
                    if (dragPosition != null || panes == null) snap()
                    else tween(durationMillis = 260, easing = EaseInOut),
                label = "Shell pane boundary",
            )
        val position = if (panes == null) 0.dp else dragPosition ?: animatedPosition
        val resizing = panes != null && (dragPosition != null || animatedPosition != targetPosition)
        if (!resizing && dragStart != null) SideEffect { dragStart = null }
        val frozen = if (resizing) panes?.resizeWidths(dragStart) else null
        val canMaximize = mode == ShellPaneMode.Both && !resizing
        val maximizeNavigation =
            remember(canMaximize, resizable) {
                PaneMaximizer(
                    if (canMaximize) {
                        { selectedMode = ShellPaneMode.Navigation }
                    } else null,
                )
            }
        val maximizeContent =
            remember(canMaximize, resizable) {
                PaneMaximizer(
                    if (canMaximize) {
                        { selectedMode = ShellPaneMode.Content }
                    } else null,
                )
            }
        val left = position.coerceIn(0.dp, maxWidth)
        val rightStart = (position + (panes?.dividerWidth ?: 0.dp)).coerceIn(0.dp, maxWidth)
        val openingContent =
            mode == ShellPaneMode.Both &&
                dragStart == null &&
                dragPosition == null &&
                position > targetPosition
        val contentWidth =
            if (openingContent && panes != null) panes.availableWidth - targetPosition
            else maxWidth - rightStart
        CompositionLocalProvider(
            LocalShellNavigation provides navigation,
            LocalAccountMenu provides accountMenu,
        ) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier.weight(1f)
                        .fillMaxSize()
                        .clipToBounds()
                        .then(
                            if (panes != null)
                                Modifier.consumeWindowInsets(WindowInsets.navigationBars)
                            else Modifier,
                        ),
                ) {
                    if (panes != null) {
                        val covered = selectedMode == ShellPaneMode.Content
                        val navigationWidth =
                            if (covered) panes.availableWidth + panes.dividerWidth else left
                        Box(
                            Modifier.align(AbsoluteAlignment.CenterLeft)
                                .width(left)
                                .fillMaxHeight()
                                .clipToBounds()
                                .wrapContentWidth(AbsoluteAlignment.Left, unbounded = true)
                                .width(navigationWidth),
                        ) {
                            ShellPane(
                                if (covered) null else frozen?.navigation,
                                maximizeNavigation,
                            ) {
                                ShellList(
                                    onNavigate = { destination ->
                                        resize.reset()
                                        selectedMode = ShellPaneMode.Both
                                        navController.navigate(destination.route) {
                                            popUpTo(root)
                                            launchSingleTop = true
                                        }
                                    },
                                )
                            }
                        }
                    }
                    Box(
                        Modifier.fillMaxSize()
                            .absolutePadding(left = rightStart)
                            .clipToBounds()
                            .wrapContentWidth(AbsoluteAlignment.Right, unbounded = true)
                            .width(contentWidth),
                    ) {
                        ShellPane(
                            if (openingContent) null else frozen?.content,
                            maximizeContent.takeIf { panes != null },
                            content,
                        )
                    }
                    if (panes != null && mode == ShellPaneMode.Both) {
                        ShellDivider(
                            panes = panes,
                            position = position,
                            resize = resize,
                            onDragStart = { dragStart = it },
                            onCommit = { result, width ->
                                when (result) {
                                    ShellPaneMode.Both -> fraction = width / panes.availableWidth
                                    ShellPaneMode.Navigation -> {
                                        if (route != root)
                                            navController.popBackStack(root, inclusive = false)
                                    }
                                    ShellPaneMode.Content -> Unit
                                }
                                selectedMode = result
                            },
                            modifier =
                                Modifier.align(AbsoluteAlignment.CenterLeft)
                                    .absoluteOffset(x = position),
                        )
                    }
                }
                if (panes != null) ShellNavigationBar(settings, navigation.onSelect)
            }
        }
    }
}

@Composable
private fun currentShellPanes(width: Dp): ShellPanes? {
    val activity = LocalActivity.current ?: return null
    val layouts =
        remember(activity) { WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity) }
    val layout by layouts.collectAsStateWithLifecycle(initialValue = null)
    val fold = layout?.displayFeatures?.filterIsInstance<FoldingFeature>()?.firstOrNull()
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    if (fold != null) {
        if (activity.isInMultiWindowMode || fold.state != FoldingFeature.State.FLAT) return null
        if (fold.orientation == FoldingFeature.Orientation.VERTICAL) {
            val bounds = fold.bounds
            return with(LocalDensity.current) {
                shellPanes(width, bounds.left.toDp(), bounds.width().toDp())
            }
        }
        if (fold.isSeparating) return null
    }
    return if (tablet || fold != null) shellPanes(width) else null
}

internal data class ShellPaneWidths(val navigation: Dp, val content: Dp)

internal data class ShellPanes(
    val availableWidth: Dp,
    val dividerWidth: Dp,
    val minNavigation: Dp,
    val minContent: Dp,
    val foldLeft: Dp?,
) {
    val minLeft = foldLeft ?: minNavigation
    val maxLeft = foldLeft ?: (availableWidth - minContent)

    fun resizeWidths(dragStart: Dp?): ShellPaneWidths =
        if (dragStart == null) ShellPaneWidths(minNavigation, minContent)
        else
            ShellPaneWidths(
                dragStart.coerceAtLeast(0.dp),
                (availableWidth - dragStart).coerceAtLeast(0.dp),
            )

    fun displayMode(hasDetail: Boolean, selectedMode: ShellPaneMode): ShellPaneMode =
        if (hasDetail) selectedMode else ShellPaneMode.Navigation

    fun navigationWidth(fraction: Float): Dp =
        (availableWidth * fraction).coerceIn(minLeft, maxLeft)

    fun dragPosition(position: Dp, delta: Dp): Dp =
        (position + delta).coerceIn(0.dp, availableWidth)

    fun releaseMode(position: Dp, snapDistance: Dp = 24.dp): ShellPaneMode =
        when {
            minLeft == maxLeft -> ShellPaneMode.Both
            position <= snapDistance -> ShellPaneMode.Content
            availableWidth - position <= snapDistance -> ShellPaneMode.Navigation
            else -> ShellPaneMode.Both
        }

    fun targetPosition(position: Dp, mode: ShellPaneMode): Dp =
        when (mode) {
            ShellPaneMode.Content -> -dividerWidth
            ShellPaneMode.Navigation -> availableWidth + dividerWidth
            ShellPaneMode.Both -> position.coerceIn(minLeft, maxLeft)
        }
}

internal fun shellPanes(
    width: Dp,
    foldLeft: Dp? = null,
    dividerWidth: Dp = if (foldLeft == null) 32.dp else 0.dp,
    minNavigation: Dp = 240.dp,
    minContent: Dp = 320.dp,
): ShellPanes? {
    val available = width - dividerWidth
    val maxNavigation = available - minContent
    if (maxNavigation < minNavigation) return null
    if (foldLeft != null && foldLeft !in minNavigation..maxNavigation) return null
    return ShellPanes(available, dividerWidth, minNavigation, minContent, foldLeft)
}

private class ShellResize {
    var position by mutableStateOf<Dp?>(null)
    var releasedAt by mutableStateOf<Dp?>(null)

    fun reset() {
        position = null
        releasedAt = null
    }
}

@Composable
private fun ShellDivider(
    panes: ShellPanes,
    position: Dp,
    resize: ShellResize,
    onDragStart: (Dp) -> Unit,
    onCommit: (ShellPaneMode, Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val releasedAt = resize.releasedAt
    LaunchedEffect(resize, releasedAt) {
        if (releasedAt == null) return@LaunchedEffect
        val mode = panes.releaseMode(releasedAt)
        val target = panes.targetPosition(releasedAt, mode)
        if (target != releasedAt) {
            animate(
                initialValue = releasedAt.value,
                targetValue = target.value,
                animationSpec = tween(durationMillis = 260, easing = EaseInOut),
            ) { value, _ ->
                resize.position = value.dp
            }
        }
        onCommit(mode, target)
        resize.reset()
    }

    val resizable = panes.minLeft < panes.maxLeft
    val drag = rememberDraggableState { delta ->
        resize.position =
            panes.dragPosition(resize.position ?: position, with(density) { delta.toDp() })
    }
    val handle =
        if (resizable) {
            Modifier.draggable(
                    state = drag,
                    orientation = Orientation.Horizontal,
                    startDragImmediately = releasedAt != null,
                    onDragStarted = {
                        resize.releasedAt = null
                        resize.position = position
                        onDragStart(position)
                    },
                    onDragStopped = { resize.releasedAt = resize.position },
                )
                .progressSemantics(
                    position.value.coerceIn(0f, panes.availableWidth.value),
                    0f..panes.availableWidth.value,
                )
                .semantics {
                    setProgress { value ->
                        resize.releasedAt = value.dp.coerceIn(0.dp, panes.availableWidth)
                        true
                    }
                }
        } else Modifier
    Box(
        modifier.width(panes.dividerWidth).fillMaxHeight().then(handle),
        contentAlignment = Alignment.Center,
    ) {
        VerticalDivider(Modifier.requiredWidth(1.dp))
        if (resizable) {
            Box(
                Modifier.width(4.dp)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.outline, CircleShape),
            )
        }
    }
}

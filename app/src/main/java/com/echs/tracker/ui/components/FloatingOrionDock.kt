package com.echs.tracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.echs.tracker.ui.theme.SurfaceMode
import com.echs.tracker.ui.viewmodel.EchsTab

/**
 * Orion Store floating Pill Dock + optional ShortNavigationBar dock mode.
 * Slides away smoothly on downward scroll via [shown].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OrionBottomDock(
    activeTab: EchsTab,
    onSelectTab: (EchsTab) -> Unit,
    actionBadgeCount: Int,
    shown: Boolean,
    surfaceMode: SurfaceMode,
    useShortNavBar: Boolean,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val dn = LocalDensity.current
    val navInsetPx = WindowInsets.navigationBars.getBottom(dn)
    val drop by animateFloatAsState(
        targetValue = if (shown) 0f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "dock_drop"
    )
    val slideModifier = Modifier.graphicsLayer {
        translationY = drop * (size.height + navInsetPx + 32.dp.toPx())
    }

    if (useShortNavBar) {
        ShortNavigationBar(
            modifier = modifier.then(slideModifier),
            containerColor = if (surfaceMode == SurfaceMode.OLED) Color.Black else cs.surfaceContainerHigh
        ) {
            EchsTab.entries.forEach { tab ->
                val selected = activeTab == tab
                ShortNavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = { DockTabIcon(tab, selected, actionBadgeCount) },
                    label = {
                        Text(
                            text = tab.label,
                            style = if (selected) {
                                MaterialTheme.typography.labelMediumEmphasized
                            } else {
                                MaterialTheme.typography.labelMedium
                            }
                        )
                    }
                )
            }
        }
        return
    }

    val isOled = surfaceMode == SurfaceMode.OLED
    val dockColor = if (isOled) Color.Black else cs.surfaceContainerHigh.copy(alpha = 0.96f)
    val dockBorder = if (isOled) BorderStroke(1.dp, cs.outline.copy(alpha = 0.5f)) else null

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 12.dp)
            .then(slideModifier),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = CircleShape,
            color = dockColor,
            shadowElevation = 8.dp,
            border = dockBorder
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val fxColor = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
                val spExpand = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()

                EchsTab.entries.forEach { tab ->
                    val on = activeTab == tab
                    val bg by animateColorAsState(
                        targetValue = if (on) cs.secondaryContainer else Color.Transparent,
                        animationSpec = fxColor,
                        label = "pill_bg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (on) cs.onSecondaryContainer else cs.onSurfaceVariant,
                        animationSpec = fxColor,
                        label = "pill_fg"
                    )
                    val src = remember(tab) { MutableInteractionSource() }
                    val ind = ripple()

                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .selectable(
                                selected = on,
                                interactionSource = src,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(CircleShape)
                                .background(bg)
                                .indication(src, ind)
                        )
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompositionLocalProvider(LocalContentColor provides fg) {
                                DockTabIcon(tab = tab, selected = on, actionBadgeCount = actionBadgeCount)
                            }
                            AnimatedVisibility(
                                visible = on,
                                enter = expandHorizontally(spExpand) + fadeIn(),
                                exit = shrinkHorizontally(spExpand) + fadeOut()
                            ) {
                                Text(
                                    text = tab.label,
                                    modifier = Modifier.padding(start = 8.dp),
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = fg,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DockTabIcon(
    tab: EchsTab,
    selected: Boolean,
    actionBadgeCount: Int
) {
    val symbol = when (tab) {
        EchsTab.CLAIMS -> AppSymbols.Shield
        EchsTab.SETTINGS -> AppSymbols.Settings
    }
    val pop = remember { Animatable(1f) }
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(selected) {
        if (selected) {
            pop.snapTo(0.7f)
            pop.animateTo(1f, spec)
        }
    }

    val iconView = @Composable {
        SymbolIcon(
            symbol = symbol,
            contentDescription = tab.label,
            selected = selected,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                }
        )
    }

    if (tab == EchsTab.CLAIMS && actionBadgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    modifier = Modifier.offset(x = 2.dp, y = (-2).dp),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ) {
                    Text("$actionBadgeCount")
                }
            }
        ) {
            iconView()
        }
    } else {
        iconView()
    }
}

package com.echs.tracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Segmented vertical list with 2dp vertical gaps, 24dp outer corners, 4dp inner corners,
 * and Orion-style spatial spring corner morphing when selected.
 */
@Composable
fun SegmentedColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = content
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TonalIconCircle(
    symbol: DualSymbolIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    val animatedBg by animateColorAsState(
        targetValue = containerColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "tonal_circle_bg"
    )
    val animatedFg by animateColorAsState(
        targetValue = contentColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "tonal_circle_fg"
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(animatedBg),
        contentAlignment = Alignment.Center
    ) {
        SymbolIcon(
            symbol = symbol,
            contentDescription = contentDescription,
            selected = selected,
            tint = animatedFg,
            modifier = Modifier.size(22.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SegmentedListItem(
    index: Int,
    count: Int,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: DualSymbolIcon? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    leadingContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    leadingContentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    selected: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val topRadius by animateDpAsState(
        targetValue = if (index == 0 || selected) 24.dp else 4.dp,
        animationSpec = spatialSpec,
        label = "seg_top"
    )
    val bottomRadius by animateDpAsState(
        targetValue = if (index == count - 1 || selected) 24.dp else 4.dp,
        animationSpec = spatialSpec,
        label = "seg_bottom"
    )
    val shape = RoundedCornerShape(topRadius, topRadius, bottomRadius, bottomRadius)

    val animatedSurface by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer else containerColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "segmented_surface"
    )

    val clickableModifier = if (onClick != null) {
        modifier.springClick(shape = shape, onClick = onClick)
    } else {
        modifier.clip(shape)
    }

    Surface(
        modifier = clickableModifier.fillMaxWidth(),
        shape = shape,
        color = animatedSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(Modifier.width(14.dp))
            } else if (leadingIcon != null) {
                TonalIconCircle(
                    symbol = leadingIcon,
                    contentDescription = null,
                    selected = selected,
                    containerColor = if (selected) MaterialTheme.colorScheme.primary else leadingContainerColor,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else leadingContentColor
                )
                Spacer(Modifier.width(14.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = if (selected) {
                        MaterialTheme.typography.titleMediumEmphasized
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailingContent != null) {
                Spacer(Modifier.width(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }
    }
}

@Composable
fun SegmentedSwitchItem(
    index: Int,
    count: Int,
    title: String,
    subtitle: String,
    leadingIcon: DualSymbolIcon,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    leadingContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    leadingContentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    SegmentedListItem(
        index = index,
        count = count,
        title = title,
        subtitle = subtitle,
        leadingIcon = leadingIcon,
        leadingContainerColor = leadingContainerColor,
        leadingContentColor = leadingContentColor,
        selected = false,
        onClick = if (enabled) { { onCheckedChange(!checked) } } else null,
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled
            )
        }
    )
}

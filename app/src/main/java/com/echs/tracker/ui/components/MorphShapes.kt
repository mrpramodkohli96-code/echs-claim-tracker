package com.echs.tracker.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import kotlinx.coroutines.delay

/**
 * Live morph between two normalized MaterialShapes polygons.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MorphShape(
    private val morph: Morph,
    private val progress: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = morph.toPath(progress = progress.coerceIn(0f, 1f), path = Path())
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}

/**
 * Orion-style MorphBlob: morphs to polygons[index] with slowSpatialSpec and a quarter-turn rotation.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MorphBlob(
    polygons: List<RoundedPolygon>,
    index: Int,
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    var from by remember { mutableIntStateOf(index) }
    var to by remember { mutableIntStateOf(index) }
    val prog = remember { Animatable(1f) }
    val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()

    LaunchedEffect(index) {
        if (index != to) {
            from = to
            to = index
            prog.snapTo(0f)
            prog.animateTo(1f, spatialSpec)
        }
    }

    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = effectsSpec,
        label = "morph_blob_color"
    )
    val morph = remember(from, to, polygons) {
        Morph(polygons[from % polygons.size], polygons[to % polygons.size])
    }
    val shape = remember(morph, prog.value) { MorphShape(morph, prog.value) }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    rotationZ = (to + prog.value - 1f) * 90f
                }
                .background(animatedColor, shape)
        )
        content()
    }
}

/**
 * Auto-cycling MorphBlob for hero banners & showcase elements.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CyclingMorphBlob(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    polygons: List<RoundedPolygon> = listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Sunny,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.SoftBurst,
        MaterialShapes.Cookie12Sided
    ),
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    cycleMillis: Long = 2800L,
    content: @Composable BoxScope.() -> Unit = {}
) {
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(polygons.size, cycleMillis) {
        if (polygons.size > 1) {
            while (true) {
                delay(cycleMillis)
                step = (step + 1) % polygons.size
            }
        }
    }
    MorphBlob(
        polygons = polygons,
        index = step,
        size = size,
        color = containerColor,
        modifier = modifier,
        content = content
    )
}

/**
 * Orion-style app icon with animated download/staging CircularWavyProgressIndicator ring
 * and cut-out bottom-end status badge.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MorphAppAvatar(
    appName: String,
    icon: Drawable?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    highlighted: Boolean = false,
    progress: Float? = null,
    badgeSymbol: DualSymbolIcon? = null,
    badgeContainerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    badgeContentColor: Color = MaterialTheme.colorScheme.onTertiaryContainer,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    val cs = MaterialTheme.colorScheme
    val isActiveProgress = progress != null
    val inset by animateDpAsState(
        targetValue = if (isActiveProgress) size * 0.18f else 0.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "avatar_inset"
    )
    val cornerPercent by animateIntAsState(
        targetValue = if (isActiveProgress) 50 else 26,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "avatar_corner"
    )
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie7Sided) }
    val morphProgress by animateFloatAsState(
        targetValue = if (highlighted && !isActiveProgress) 0.85f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "avatar_poly"
    )
    val avatarShape = if (isActiveProgress || !highlighted) {
        RoundedCornerShape(cornerPercent)
    } else {
        remember(morph, morphProgress) { MorphShape(morph, morphProgress) }
    }
    val bg by animateColorAsState(
        targetValue = containerColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "avatar_bg"
    )
    val bitmap = remember(icon) {
        runCatching { icon?.toBitmap(width = 144, height = 144)?.asImageBitmap() }.getOrNull()
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size - inset * 2)
                .clip(avatarShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = appName,
                    modifier = Modifier.fillMaxSize(0.84f),
                    contentScale = ContentScale.Fit
                )
            } else {
                SymbolIcon(
                    symbol = AppSymbols.Android,
                    contentDescription = appName,
                    selected = highlighted,
                    tint = contentColor,
                    modifier = Modifier.size((size - inset * 2) * 0.52f)
                )
            }
        }

        if (progress != null) {
            if (progress.isNaN() || progress <= 0f) {
                CircularWavyProgressIndicator(modifier = Modifier.fillMaxSize())
            } else {
                val animProg by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                    label = "avatar_wavy_prog"
                )
                CircularWavyProgressIndicator(
                    progress = { animProg },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else if (badgeSymbol != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = size * 0.06f, y = size * 0.06f)
                    .size((size * 0.36f).coerceIn(16.dp, 24.dp))
                    .clip(CircleShape)
                    .background(cs.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(badgeContainerColor),
                contentAlignment = Alignment.Center
            ) {
                SymbolIcon(
                    symbol = badgeSymbol,
                    contentDescription = null,
                    selected = true,
                    tint = badgeContentColor,
                    modifier = Modifier.fillMaxSize(0.72f)
                )
            }
        }
    }
}

package com.echs.tracker.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import com.echs.tracker.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.echs.tracker.ui.theme.isLight
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.hypot

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Pastel container + legible icon tone of any accent (matches Orion Store's tonal()).
 */
@Composable
fun tonalPair(c: Color): Pair<Color, Color> {
    val hsl = FloatArray(3).also { ColorUtils.colorToHSL(c.toArgb(), it) }
    val light = MaterialTheme.colorScheme.isLight
    return Color.hsl(hsl[0], (hsl[1] * 0.7f).coerceAtMost(0.75f), if (light) 0.88f else 0.24f) to
        Color.hsl(hsl[0], hsl[1].coerceAtMost(0.8f), if (light) 0.28f else 0.84f)
}

/**
 * Squash-on-press with Orion's expressive fast spatial spring, plus ripple clipped to [shape].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.springClick(
    shape: Shape = RoundedCornerShape(20.dp),
    onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    onClick: () -> Unit
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "spring_press"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(),
            onLongClick = onLongClick,
            onClick = onClick
        )
}

/**
 * Orion-style staggered rise-and-fade entrance for the first screenful, once per item.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.reveal(index: Int = 0): Modifier {
    if (index > 8) return this
    var done by rememberSaveable { mutableStateOf(false) }
    if (done) return this
    val progress = remember { Animatable(0f) }
    val spec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(Unit) {
        delay(index.coerceIn(0, 8) * 45L)
        progress.animateTo(1f, spec)
        done = true
    }
    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 28.dp.toPx()
    }
}

/**
 * Slowly rotating decorative MaterialShapes polygon watermark used behind bento & hero headers.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RotatingPolygonWatermark(
    polygon: RoundedPolygon,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    periodMs: Int = 28_000
) {
    val angle by rememberInfiniteTransition(label = "poly_spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing)),
        label = "poly_angle"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = angle }
            .background(color, polygon.toShape())
    )
}

/**
 * Orion-style M3 Expressive ToggleButton filter choice: tonal at rest, filled & squarer when checked.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OrionChoicePill(
    selected: Boolean,
    label: String,
    icon: DualSymbolIcon? = null,
    onClick: () -> Unit
) {
    val ic: (@Composable () -> Unit)? = icon?.let { sym ->
        {
            SymbolIcon(
                symbol = sym,
                contentDescription = null,
                selected = selected,
                modifier = Modifier.size(ToggleButtonDefaults.IconSize)
            )
        }
    }
    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        shapes = ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.size),
        icon = ic
    ) {
        Text(
            text = label,
            maxLines = 1,
            style = if (selected) {
                MaterialTheme.typography.labelLargeEmphasized
            } else {
                MaterialTheme.typography.labelLarge
            }
        )
    }
}

enum class PackageStateKind {
    INSTALL,
    UPDATE,
    INSTALLED,
    READY,
    PROGRESS
}

/**
 * Orion-style trailing StateBlob: Cookie6Sided / Sunny / Clover4Leaf / Gem that morphs to Circle + 45° on press.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StateBlob(
    kind: PackageStateKind,
    interactionSource: MutableInteractionSource,
    progress: Float? = null,
    onClick: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val (poly, bg, fg, sym) = when (kind) {
        PackageStateKind.READY -> Quadruple(MaterialShapes.Gem, cs.primary, cs.onPrimary, AppSymbols.ApkInstall)
        PackageStateKind.UPDATE -> Quadruple(MaterialShapes.Sunny, cs.tertiaryContainer, cs.onTertiaryContainer, AppSymbols.SystemUpdate)
        PackageStateKind.INSTALLED -> Quadruple(MaterialShapes.Clover4Leaf, cs.secondaryContainer, cs.onSecondaryContainer, AppSymbols.CheckCircle)
        PackageStateKind.INSTALL, PackageStateKind.PROGRESS -> Quadruple(MaterialShapes.Cookie6Sided, cs.surfaceContainerHighest, cs.onSurfaceVariant, AppSymbols.Download)
    }
    val pressed by interactionSource.collectIsPressedAsState()
    val morphK by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "state_blob_morph"
    )
    val morph = remember(poly) { Morph(poly, MaterialShapes.Circle) }

    Box(
        modifier = Modifier
            .size(44.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (kind == PackageStateKind.PROGRESS) {
            if (progress == null || progress.isNaN() || progress <= 0f) {
                CircularWavyProgressIndicator(modifier = Modifier.fillMaxSize())
            } else {
                val p by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                    label = "state_blob_prog"
                )
                CircularWavyProgressIndicator(progress = { p }, modifier = Modifier.fillMaxSize())
            }
            SymbolIcon(
                symbol = AppSymbols.Download,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { rotationZ = morphK * 45f }
                    .background(bg, MorphShape(morph, morphK))
            )
            SymbolIcon(
                symbol = sym,
                contentDescription = null,
                selected = kind == PackageStateKind.READY || kind == PackageStateKind.UPDATE,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * Orion-style top header row: 52dp CircleShape search pill with Cookie9Sided logo badge,
 * trailing shield status icon, update/queue badge icon, and settings/pick shortcut.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OrionTopHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    canInstall: Boolean,
    badgeCount: Int,
    onLogoClick: () -> Unit,
    onShieldClick: () -> Unit,
    onActionClick: () -> Unit,
    onSettingsClick: () -> Unit,
    actionSymbol: DualSymbolIcon = AppSymbols.Bolt,
    actionDescription: String = "Quick Track"
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(start = 16.dp, end = 10.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Orion Search Pill
        Row(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(CircleShape)
                .background(cs.surfaceContainerHigh)
                .padding(start = 6.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(Color.White.copy(alpha = 0.96f))
                    .clickable(onClick = onLogoClick),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.echs_logo),
                    contentDescription = "ECHS Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                    cursorBrush = SolidColor(cs.primary)
                )
            }

            AnimatedContent(targetState = query.isNotEmpty(), label = "pill_trail") { hasText ->
                if (hasText) {
                    IconButton(onClick = { onQueryChange("") }) {
                        SymbolIcon(symbol = AppSymbols.Close, contentDescription = "Clear")
                    }
                } else {
                    IconButton(onClick = onShieldClick) {
                        SymbolIcon(
                            symbol = if (canInstall) AppSymbols.VerifiedUser else AppSymbols.Warning,
                            contentDescription = "Installer permission",
                            selected = canInstall,
                            tint = if (canInstall) cs.primary else cs.error
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(4.dp))

        FilledTonalIconButton(
            onClick = onActionClick,
            shapes = IconButtonDefaults.shapes()
        ) {
            SymbolIcon(symbol = actionSymbol, contentDescription = actionDescription)
        }

        IconButton(onClick = onSettingsClick) {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(
                            modifier = Modifier.offset(x = (-2).dp, y = 4.dp),
                            containerColor = cs.tertiaryContainer,
                            contentColor = cs.onTertiaryContainer
                        ) {
                            Text("$badgeCount")
                        }
                    }
                }
            ) {
                SymbolIcon(symbol = AppSymbols.Settings, contentDescription = "Settings")
            }
        }
    }
}

@Composable
fun Eyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = color,
        letterSpacing = 1.2.sp
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onMore: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        action?.invoke()
        onMore?.let {
            FilledTonalIconButton(
                onClick = it,
                shapes = IconButtonDefaults.shapes()
            ) {
                SymbolIcon(symbol = AppSymbols.ChevronRight, contentDescription = "See all")
            }
        }
    }
}

/**
 * Orion-style expressive floating pill snackbar with Cookie9Sided MorphBlob badge.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OrionSnackbarCard(data: SnackbarData) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = cs.primaryContainer,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MorphBlob(
                polygons = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Sunny),
                index = 0,
                size = 40.dp,
                color = cs.primary
            ) {
                SymbolIcon(
                    symbol = AppSymbols.Info,
                    contentDescription = null,
                    selected = true,
                    tint = cs.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = data.visuals.message,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onPrimaryContainer,
                maxLines = 4
            )
            data.visuals.actionLabel?.let { label ->
                FilledTonalButton(
                    onClick = { data.performAction() },
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Text(label, maxLines = 1)
                }
            }
            IconButton(onClick = { data.dismiss() }) {
                SymbolIcon(
                    symbol = AppSymbols.Close,
                    contentDescription = "Dismiss",
                    tint = cs.onPrimaryContainer
                )
            }
        }
    }
}

private suspend fun captureViewBitmap(view: View): ImageBitmap? {
    val w = view.width
    val h = view.height
    if (w <= 0 || h <= 0) return null
    val bmp = runCatching { Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888) }.getOrNull() ?: return null
    if (Build.VERSION.SDK_INT >= 26) {
        val window = view.context.findActivity()?.window
        if (window != null) {
            val loc = IntArray(2).also(view::getLocationInWindow)
            val rect = android.graphics.Rect(loc[0], loc[1], loc[0] + w, loc[1] + h)
            val ok = suspendCancellableCoroutine { cont ->
                val handler = Handler(Looper.getMainLooper())
                runCatching {
                    PixelCopy.request(
                        window,
                        rect,
                        bmp,
                        { result ->
                            if (cont.isActive) cont.resumeWith(Result.success(result == PixelCopy.SUCCESS))
                        },
                        handler
                    )
                }.onFailure {
                    if (cont.isActive) cont.resumeWith(Result.success(false))
                }
            }
            if (ok) return bmp.asImageBitmap()
            bmp.recycle()
            return null
        }
    }
    return runCatching {
        view.draw(android.graphics.Canvas(bmp))
        bmp.asImageBitmap()
    }.getOrElse {
        bmp.recycle()
        null
    }
}

/**
 * Circular reveal animation for live theme & palette switching (Orion Store ThemeRevealHost).
 */
class ThemeReveal(
    private val view: View,
    private val scope: CoroutineScope,
    private val spec: AnimationSpec<Float>
) {
    internal var snap by mutableStateOf<ImageBitmap?>(null)
    internal var origin by mutableStateOf(Offset.Zero)
    internal val progress = Animatable(0f)

    fun run(at: Offset, change: () -> Unit) {
        if (snap != null || view.width <= 0 || view.height <= 0) {
            change()
            return
        }
        scope.launch {
            snap = runCatching { withTimeoutOrNull(120) { captureViewBitmap(view) } }.getOrNull()
            origin = at
            change()
            progress.snapTo(0f)
            if (snap != null) {
                progress.animateTo(1f, spec)
            }
            snap = null
        }
    }
}

val LocalThemeReveal = staticCompositionLocalOf<ThemeReveal?> { null }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ThemeRevealHost(content: @Composable () -> Unit) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val reveal = remember(view) { ThemeReveal(view, scope, spec) }

    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalThemeReveal provides reveal, content = content)
        reveal.snap?.let { img ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = reveal.progress.value * hypot(size.width, size.height) * 1.05f
                val hole = Path().apply {
                    addOval(Rect(reveal.origin, radius))
                }
                clipPath(hole, ClipOp.Difference) {
                    drawImage(img)
                }
            }
        }
    }
}

fun Modifier.trackCenter(into: MutableState<Offset>): Modifier =
    onGloballyPositioned { into.value = it.boundsInRoot().center }

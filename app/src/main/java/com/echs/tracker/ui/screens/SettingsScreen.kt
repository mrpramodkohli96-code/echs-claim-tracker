package com.echs.tracker.ui.screens

import android.content.Intent
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.echs.tracker.BuildConfig
import com.echs.tracker.R
import com.echs.tracker.ui.components.AppSheet
import com.echs.tracker.ui.components.AppSymbols
import com.echs.tracker.ui.components.CategoryHeader
import com.echs.tracker.ui.components.DualSymbolIcon
import com.echs.tracker.ui.components.ExpressivePrimaryButton
import com.echs.tracker.ui.components.LocalThemeReveal
import com.echs.tracker.ui.components.RotatingPolygonWatermark
import com.echs.tracker.ui.components.SegmentedColumn
import com.echs.tracker.ui.components.SegmentedListItem
import com.echs.tracker.ui.components.SegmentedSwitchItem
import com.echs.tracker.ui.components.SymbolIcon
import com.echs.tracker.ui.components.TonalBadge
import com.echs.tracker.ui.components.TonalIconCircle
import com.echs.tracker.ui.components.reveal
import com.echs.tracker.ui.components.springClick
import com.echs.tracker.ui.components.tonalPair
import com.echs.tracker.ui.components.trackCenter
import com.echs.tracker.ui.theme.CuratedPalettes
import com.echs.tracker.ui.theme.McuColorSchemeFactory
import com.echs.tracker.ui.theme.SurfaceMode
import com.echs.tracker.ui.theme.ThemeConfig
import com.echs.tracker.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    contentPadding: PaddingValues
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val themeConfig by viewModel.themeConfig.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val claims by viewModel.claims.collectAsState()
    val dynamicSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val reveal = LocalThemeReveal.current

    var serviceNo by remember { mutableStateOf(profile.serviceNumber) }
    LaunchedEffect(profile.serviceNumber) {
        serviceNo = profile.serviceNumber
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "title") {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialShapes.Cookie9Sided.toShape())
                        .background(Color.White.copy(alpha = 0.96f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.echs_logo),
                        contentDescription = "ECHS Emblem",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLargeEmphasized
                    )
                    Text(
                        text = "ECHS v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · Created by Pramod Kumar Kohli (Ronnie)",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }

        // Default Service Number Card
        item(key = "service_number") {
            Column(modifier = Modifier.reveal(0)) {
                CategoryHeader(title = "Default Service Number")
                Spacer(Modifier.height(4.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Used automatically whenever you save or track a Claim ID on echsbpa.utiitsl.com.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = serviceNo,
                            onValueChange = { serviceNo = it.uppercase().take(18) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Service Number") }
                        )
                        ExpressivePrimaryButton(
                            text = "Save Service Number",
                            icon = AppSymbols.CheckCircle,
                            onClick = { viewModel.saveServiceNumber(serviceNo) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Quick 2x2 Theme & Multicolour Bento
        item(key = "quick_bento") {
            val tileCenter = remember { mutableStateOf(Offset.Zero) }
            val dynCenter = remember { mutableStateOf(Offset.Zero) }
            val multiCenter = remember { mutableStateOf(Offset.Zero) }
            val palCenter = remember { mutableStateOf(Offset.Zero) }
            val nextMode = when (themeConfig.surfaceMode) {
                SurfaceMode.LIGHT -> SurfaceMode.DUSK
                SurfaceMode.DUSK -> SurfaceMode.DARK
                SurfaceMode.DARK -> SurfaceMode.OLED
                SurfaceMode.OLED -> SurfaceMode.LIGHT
            }
            Column(modifier = Modifier.reveal(1)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickBentoTile(
                        modifier = Modifier
                            .weight(1f)
                            .trackCenter(tileCenter),
                        symbol = when (themeConfig.surfaceMode) {
                            SurfaceMode.LIGHT -> AppSymbols.LightMode
                            SurfaceMode.DUSK -> AppSymbols.Bedtime
                            SurfaceMode.DARK -> AppSymbols.DarkMode
                            SurfaceMode.OLED -> AppSymbols.Contrast
                        },
                        title = "Theme Mode",
                        stateLabel = themeConfig.surfaceMode.label,
                        active = themeConfig.surfaceMode != SurfaceMode.LIGHT,
                        onClick = {
                            if (reveal != null) {
                                reveal.run(tileCenter.value) { viewModel.setSurfaceMode(nextMode) }
                            } else {
                                viewModel.setSurfaceMode(nextMode)
                            }
                        }
                    )
                    QuickBentoTile(
                        modifier = Modifier
                            .weight(1f)
                            .trackCenter(multiCenter),
                        symbol = AppSymbols.AutoAwesome,
                        title = "Multicolour",
                        stateLabel = if (themeConfig.useMulticolorCards) "Vivid On" else "Mono",
                        active = themeConfig.useMulticolorCards,
                        onClick = {
                            if (reveal != null) {
                                reveal.run(multiCenter.value) {
                                    viewModel.setUseMulticolorCards(!themeConfig.useMulticolorCards)
                                }
                            } else {
                                viewModel.setUseMulticolorCards(!themeConfig.useMulticolorCards)
                            }
                        }
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickBentoTile(
                        modifier = Modifier
                            .weight(1f)
                            .trackCenter(dynCenter),
                        symbol = AppSymbols.Palette,
                        title = "Material You",
                        stateLabel = if (!dynamicSupported) "API 31+" else if (themeConfig.useDynamicColor) "On" else "Off",
                        active = themeConfig.useDynamicColor,
                        onClick = {
                            if (dynamicSupported) {
                                if (reveal != null) {
                                    reveal.run(dynCenter.value) { viewModel.setDynamicColor(!themeConfig.useDynamicColor) }
                                } else {
                                    viewModel.setDynamicColor(!themeConfig.useDynamicColor)
                                }
                            }
                        }
                    )
                    QuickBentoTile(
                        modifier = Modifier
                            .weight(1f)
                            .trackCenter(palCenter),
                        symbol = AppSymbols.Tune,
                        title = "Next Palette",
                        stateLabel = CuratedPalettes.findById(themeConfig.paletteId).name,
                        active = !themeConfig.useDynamicColor,
                        onClick = {
                            if (reveal != null) {
                                reveal.run(palCenter.value) { viewModel.cycleNextPalette() }
                            } else {
                                viewModel.cycleNextPalette()
                            }
                        }
                    )
                }
            }
        }

        // Orion Phone-Mockup Theme Picker
        item(key = "theme_picker") {
            Column(modifier = Modifier.reveal(2)) {
                CategoryHeader(title = "Theme")
                Spacer(Modifier.height(4.dp))
                OrionPhoneMockupThemePicker(
                    config = themeConfig,
                    onSelectMode = { mode, origin ->
                        if (reveal != null) {
                            reveal.run(origin) { viewModel.setSurfaceMode(mode) }
                        } else {
                            viewModel.setSurfaceMode(mode)
                        }
                    }
                )
            }
        }

        // Orion Split-Swatch Palette Picker
        item(key = "palette_picker") {
            Column(modifier = Modifier.reveal(3)) {
                CategoryHeader(
                    title = "Palette",
                    trailing = {
                        if (themeConfig.useDynamicColor) {
                            TonalBadge(
                                text = "Material You",
                                containerColor = cs.primaryContainer,
                                contentColor = cs.onPrimaryContainer
                            )
                        }
                    }
                )
                Spacer(Modifier.height(4.dp))
                OrionSplitPalettePicker(
                    config = themeConfig,
                    onSelectPalette = { paletteId, origin ->
                        if (reveal != null && (themeConfig.useDynamicColor || themeConfig.paletteId != paletteId)) {
                            reveal.run(origin) { viewModel.setSeedPalette(paletteId) }
                        } else {
                            viewModel.setSeedPalette(paletteId)
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                SegmentedColumn {
                    SegmentedSwitchItem(
                        index = 0,
                        count = 2,
                        title = "Multicolour Status Cards",
                        subtitle = "Color-coded Paid green, Pending amber, NMI red & category badges",
                        leadingIcon = AppSymbols.Palette,
                        checked = themeConfig.useMulticolorCards,
                        onCheckedChange = { viewModel.setUseMulticolorCards(it) },
                        leadingContainerColor = cs.tertiaryContainer,
                        leadingContentColor = cs.onTertiaryContainer
                    )
                    SegmentedSwitchItem(
                        index = 1,
                        count = 2,
                        title = "Material You",
                        subtitle = if (dynamicSupported) {
                            "Dynamic wallpaper colors (Android 12+) without restart"
                        } else {
                            "Requires Android 12 or newer"
                        },
                        leadingIcon = AppSymbols.AutoAwesome,
                        checked = themeConfig.useDynamicColor,
                        onCheckedChange = { viewModel.setDynamicColor(it) },
                        enabled = dynamicSupported,
                        leadingContainerColor = cs.primaryContainer,
                        leadingContentColor = cs.onPrimaryContainer
                    )
                }
            }
        }

        // Orion Visual Dock Picker
        item(key = "dock_picker") {
            Column(modifier = Modifier.reveal(4)) {
                CategoryHeader(title = "Navigation Dock")
                Spacer(Modifier.height(4.dp))
                OrionDockStylePicker(
                    useShortNavBar = themeConfig.useShortNavBar,
                    onSelect = { viewModel.setUseShortNavBar(it) }
                )
            }
        }

        // Export & Data
        item(key = "claim_data") {
            Column(modifier = Modifier.reveal(5)) {
                CategoryHeader(title = "Saved Claims & Motion")
                Spacer(Modifier.height(4.dp))
                SegmentedColumn {
                    SegmentedListItem(
                        index = 0,
                        count = 3,
                        title = "Export Saved Claims",
                        subtitle = "Share claims & status history as JSON",
                        leadingIcon = AppSymbols.Share,
                        containerColor = cs.surfaceContainer,
                        onClick = {
                            val json = viewModel.exportClaimsJson()
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "ECHS Claims Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(share, "Export ECHS Claims"))
                            }
                        }
                    )
                    SegmentedListItem(
                        index = 1,
                        count = 3,
                        title = "Expressive Motion Lab",
                        subtitle = "MorphBlob & wavy progress showcase",
                        leadingIcon = AppSymbols.AutoAwesome,
                        containerColor = cs.surfaceContainer,
                        onClick = { viewModel.sheetController.show(AppSheet.MotionDesignLab) }
                    )
                    SegmentedListItem(
                        index = 2,
                        count = 3,
                        title = "Clear All Saved Claims",
                        subtitle = "Remove all locally stored Claim IDs",
                        leadingIcon = AppSymbols.Delete,
                        leadingContainerColor = cs.errorContainer,
                        leadingContentColor = cs.onErrorContainer,
                        containerColor = cs.surfaceContainer,
                        onClick = { viewModel.clearAllClaims() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionPhoneMockupThemePicker(
    config: ThemeConfig,
    onSelectMode: (SurfaceMode, Offset) -> Unit
) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cs.surfaceContainer)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SurfaceMode.entries.forEach { mode ->
            val preview = remember(mode, config.paletteId, config.useDynamicColor) {
                McuColorSchemeFactory.buildColorScheme(
                    ctx,
                    config.copy(surfaceMode = mode)
                )
            }
            val on = config.surfaceMode == mode
            val at = remember { mutableStateOf(Offset.Zero) }
            val r by animateDpAsState(
                targetValue = if (on) 22.dp else 14.dp,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "phone_r"
            )
            val ring by animateDpAsState(
                targetValue = if (on) 3.dp else 0.dp,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "phone_ring"
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.62f)
                        .trackCenter(at)
                        .springClick(RoundedCornerShape(r)) { onSelectMode(mode, at.value) }
                        .border(ring, cs.primary, RoundedCornerShape(r))
                        .background(preview.surface)
                        .padding(8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(preview.surfaceContainerHigh)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(preview.primaryContainer)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(preview.tertiaryContainer)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(preview.onSurface.copy(alpha = 0.5f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(preview.onSurface.copy(alpha = 0.3f))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(CircleShape)
                            .background(preview.primary)
                    )

                    if (on) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(cs.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            SymbolIcon(
                                symbol = AppSymbols.CheckCircle,
                                contentDescription = null,
                                selected = true,
                                tint = cs.onPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Text(
                    text = mode.label,
                    modifier = Modifier.padding(top = 8.dp),
                    style = if (on) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                    color = if (on) cs.primary else cs.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionSplitPalettePicker(
    config: ThemeConfig,
    onSelectPalette: (String, Offset) -> Unit
) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cs.surfaceContainer)
            .horizontalScroll(rememberScrollState())
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CuratedPalettes.all.forEach { palette ->
            val preview = remember(palette.id, config.surfaceMode) {
                McuColorSchemeFactory.buildColorScheme(
                    ctx,
                    ThemeConfig(surfaceMode = config.surfaceMode, paletteId = palette.id, useDynamicColor = false)
                )
            }
            val on = !config.useDynamicColor && config.paletteId == palette.id
            val at = remember { mutableStateOf(Offset.Zero) }

            Column(
                modifier = Modifier.width(64.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .trackCenter(at)
                        .springClick(
                            shape = if (on) MaterialShapes.Cookie9Sided.toShape() else CircleShape
                        ) {
                            onSelectPalette(palette.id, at.value)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(preview.primary)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(preview.secondaryContainer)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(preview.tertiary)
                            )
                        }
                    }
                    if (on) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(preview.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            SymbolIcon(
                                symbol = AppSymbols.CheckCircle,
                                contentDescription = null,
                                selected = true,
                                tint = preview.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Text(
                    text = palette.name,
                    modifier = Modifier.padding(top = 8.dp),
                    style = if (on) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                    color = if (on) cs.primary else cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionDockStylePicker(
    useShortNavBar: Boolean,
    onSelect: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cs.surfaceContainer)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf(false to "Orion Pill", true to "Short Bar").forEach { (isShort, label) ->
            val on = useShortNavBar == isShort
            val r by animateDpAsState(
                targetValue = if (on) 28.dp else 16.dp,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "dock_pick_r"
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .springClick(RoundedCornerShape(r)) { onSelect(isShort) }
                    .background(if (on) cs.secondaryContainer else cs.surfaceContainerHigh)
                    .padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (!isShort) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(cs.surfaceContainerHighest)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp, 16.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(cs.outlineVariant)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(cs.surfaceContainerHighest),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp, 12.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(cs.outlineVariant)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = on, onClick = null)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = label,
                        style = if (on) MaterialTheme.typography.titleSmallEmphasized else MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuickBentoTile(
    symbol: DualSymbolIcon,
    title: String,
    stateLabel: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (active) cs.primaryContainer else cs.surfaceContainerHigh,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "quick_tile_bg"
    )
    val fg = if (active) cs.onPrimaryContainer else cs.onSurface

    Surface(
        modifier = modifier.springClick(RoundedCornerShape(24.dp), onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TonalIconCircle(
                symbol = symbol,
                contentDescription = null,
                selected = active,
                containerColor = if (active) cs.primary else cs.surfaceContainerHighest,
                contentColor = if (active) cs.onPrimary else cs.onSurfaceVariant
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = if (active) {
                        MaterialTheme.typography.titleSmallEmphasized
                    } else {
                        MaterialTheme.typography.titleSmall
                    },
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = fg.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }
        }
    }
}

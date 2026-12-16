package com.echs.tracker.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.dynamiccolor.Variant
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.materialkolor.scheme.SchemeTonalSpot

/**
 * Generates Orion-Store-inspired Material 3 ColorSchemes across Light, Dusk, Dark, and OLED.
 * Uses Orion's curated MCU spec-2025 schemes for built-in palettes and Material Color Utilities
 * Tonal Spot generation for additional seed palettes & Material You dynamic color.
 */
object McuColorSchemeFactory {

    fun buildColorScheme(
        context: Context,
        config: ThemeConfig
    ): ColorScheme {
        val isDark = config.surfaceMode != SurfaceMode.LIGHT

        if (config.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dynamicBase = if (isDark) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
            return adaptDynamicSurfaceMode(dynamicBase, config.surfaceMode)
        }

        val curatedPreset = presetSchemeFor(config.paletteId, config.surfaceMode)
        if (curatedPreset != null) return curatedPreset

        return buildMcuSeedScheme(CuratedPalettes.findById(config.paletteId), config.surfaceMode)
    }

    private fun adaptDynamicSurfaceMode(base: ColorScheme, mode: SurfaceMode): ColorScheme {
        return when (mode) {
            SurfaceMode.LIGHT, SurfaceMode.DARK -> base
            SurfaceMode.DUSK -> {
                fun lift(c: Color, k: Float) = lerp(c, base.onSurface, k)
                base.copy(
                    background = lift(base.surface, 0.07f),
                    surface = lift(base.surface, 0.07f),
                    surfaceDim = lift(base.surface, 0.07f),
                    surfaceContainerLowest = lift(base.surfaceContainerLowest, 0.05f),
                    surfaceContainerLow = lift(base.surfaceContainerLow, 0.08f),
                    surfaceContainer = lift(base.surfaceContainer, 0.08f),
                    surfaceContainerHigh = lift(base.surfaceContainerHigh, 0.09f),
                    surfaceContainerHighest = lift(base.surfaceContainerHighest, 0.10f),
                    surfaceVariant = lift(base.surfaceVariant, 0.10f),
                    surfaceBright = lift(base.surfaceBright, 0.10f)
                )
            }
            SurfaceMode.OLED -> base.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceDim = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = lerp(Color.Black, base.surfaceContainerLow, 0.5f),
                surfaceContainer = Color(0xFF151519),
                surfaceContainerHigh = Color(0xFF1B1B20),
                surfaceContainerHighest = Color(0xFF242328)
            )
        }
    }

    private fun buildMcuSeedScheme(palette: SeedPalette, mode: SurfaceMode): ColorScheme {
        val isDark = mode != SurfaceMode.LIGHT
        val primaryHct = Hct.fromInt(palette.primarySeed.toArgb())
        val tonalBase = SchemeTonalSpot(
            sourceColorHct = primaryHct,
            isDark = isDark,
            contrastLevel = 0.0,
            specVersion = ColorSpec.SpecVersion.SPEC_2025
        )
        val tertiaryPalette = palette.tertiaryAccent?.let { accent ->
            TonalPalette.fromHct(Hct.fromInt(accent.toArgb()))
        } ?: tonalBase.tertiaryPalette

        val scheme = DynamicScheme(
            sourceColorHct = primaryHct,
            variant = Variant.TONAL_SPOT,
            isDark = isDark,
            contrastLevel = 0.0,
            platform = DynamicScheme.Platform.PHONE,
            specVersion = ColorSpec.SpecVersion.SPEC_2025,
            primaryPalette = tonalBase.primaryPalette,
            secondaryPalette = tonalBase.secondaryPalette,
            tertiaryPalette = tertiaryPalette,
            neutralPalette = tonalBase.neutralPalette,
            neutralVariantPalette = tonalBase.neutralVariantPalette,
            errorPalette = tonalBase.errorPalette
        )

        val base = ColorScheme(
            primary = Color(scheme.primary),
            onPrimary = Color(scheme.onPrimary),
            primaryContainer = Color(scheme.primaryContainer),
            onPrimaryContainer = Color(scheme.onPrimaryContainer),
            inversePrimary = Color(scheme.inversePrimary),
            secondary = Color(scheme.secondary),
            onSecondary = Color(scheme.onSecondary),
            secondaryContainer = Color(scheme.secondaryContainer),
            onSecondaryContainer = Color(scheme.onSecondaryContainer),
            tertiary = Color(scheme.tertiary),
            onTertiary = Color(scheme.onTertiary),
            tertiaryContainer = Color(scheme.tertiaryContainer),
            onTertiaryContainer = Color(scheme.onTertiaryContainer),
            background = Color(scheme.background),
            onBackground = Color(scheme.onBackground),
            surface = Color(scheme.surface),
            onSurface = Color(scheme.onSurface),
            surfaceVariant = Color(scheme.surfaceVariant),
            onSurfaceVariant = Color(scheme.onSurfaceVariant),
            surfaceTint = Color(scheme.surfaceTint),
            inverseSurface = Color(scheme.inverseSurface),
            inverseOnSurface = Color(scheme.inverseOnSurface),
            error = Color(scheme.error),
            onError = Color(scheme.onError),
            errorContainer = Color(scheme.errorContainer),
            onErrorContainer = Color(scheme.onErrorContainer),
            outline = Color(scheme.outline),
            outlineVariant = Color(scheme.outlineVariant),
            scrim = Color(scheme.scrim),
            surfaceBright = Color(scheme.surfaceBright),
            surfaceDim = Color(scheme.surfaceDim),
            surfaceContainer = Color(scheme.surfaceContainer),
            surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
            surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
            surfaceContainerLow = Color(scheme.surfaceContainerLow),
            surfaceContainerLowest = Color(scheme.surfaceContainerLowest),
            primaryFixed = Color(scheme.primaryFixed),
            primaryFixedDim = Color(scheme.primaryFixedDim),
            onPrimaryFixed = Color(scheme.onPrimaryFixed),
            onPrimaryFixedVariant = Color(scheme.onPrimaryFixedVariant),
            secondaryFixed = Color(scheme.secondaryFixed),
            secondaryFixedDim = Color(scheme.secondaryFixedDim),
            onSecondaryFixed = Color(scheme.onSecondaryFixed),
            onSecondaryFixedVariant = Color(scheme.onSecondaryFixedVariant),
            tertiaryFixed = Color(scheme.tertiaryFixed),
            tertiaryFixedDim = Color(scheme.tertiaryFixedDim),
            onTertiaryFixed = Color(scheme.onTertiaryFixed),
            onTertiaryFixedVariant = Color(scheme.onTertiaryFixedVariant)
        )
        return adaptDynamicSurfaceMode(base, mode)
    }

    private fun presetSchemeFor(id: String, mode: SurfaceMode): ColorScheme? {
        return when (id) {
            "orion" -> when (mode) {
                SurfaceMode.LIGHT -> OrionLight
                SurfaceMode.DARK -> OrionDark
                SurfaceMode.DUSK -> OrionDark.copy(
                    background = Color(0xFF1E1E2E),
                    surface = Color(0xFF1E1E2E),
                    surfaceDim = Color(0xFF1E1E2E),
                    surfaceBright = Color(0xFF4A4A5B),
                    surfaceContainerLowest = Color(0xFF161625),
                    surfaceContainerLow = Color(0xFF242434),
                    surfaceContainer = Color(0xFF2A2B3B),
                    surfaceContainerHigh = Color(0xFF333344),
                    surfaceContainerHighest = Color(0xFF3C3C4D),
                    surfaceVariant = Color(0xFF3C3C4D),
                    onSurfaceVariant = Color(0xFFBAB9D5),
                    outlineVariant = Color(0xFF4E4E66)
                )
                SurfaceMode.OLED -> OrionDark.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0E0E12),
                    surfaceContainer = Color(0xFF151519),
                    surfaceContainerHigh = Color(0xFF1B1B20),
                    surfaceContainerHighest = Color(0xFF242328),
                    surfaceVariant = Color(0xFF242328),
                    surfaceBright = Color(0xFF303035)
                )
            }
            "ocean" -> when (mode) {
                SurfaceMode.LIGHT -> OceanLight
                SurfaceMode.DARK -> OceanDark
                SurfaceMode.DUSK -> OceanDark.copy(
                    background = Color(0xFF13212B),
                    surface = Color(0xFF13212B),
                    surfaceDim = Color(0xFF13212B),
                    surfaceBright = Color(0xFF3F4D58),
                    surfaceContainerLowest = Color(0xFF0B1923),
                    surfaceContainerLow = Color(0xFF192731),
                    surfaceContainer = Color(0xFF202E38),
                    surfaceContainerHigh = Color(0xFF293641),
                    surfaceContainerHighest = Color(0xFF313F4A),
                    surfaceVariant = Color(0xFF313F4A),
                    onSurfaceVariant = Color(0xFFA9BED0),
                    outlineVariant = Color(0xFF3E5262)
                )
                SurfaceMode.OLED -> OceanDark.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0B0F11),
                    surfaceContainer = Color(0xFF131619),
                    surfaceContainerHigh = Color(0xFF191C1F),
                    surfaceContainerHighest = Color(0xFF212427),
                    surfaceVariant = Color(0xFF212427),
                    surfaceBright = Color(0xFF2E3134)
                )
            }
            "forest" -> when (mode) {
                SurfaceMode.LIGHT -> ForestLight
                SurfaceMode.DARK -> ForestDark
                SurfaceMode.DUSK -> ForestDark.copy(
                    background = Color(0xFF152316),
                    surface = Color(0xFF152316),
                    surfaceDim = Color(0xFF152316),
                    surfaceBright = Color(0xFF404F40),
                    surfaceContainerLowest = Color(0xFF0D1B0F),
                    surfaceContainerLow = Color(0xFF1B291C),
                    surfaceContainer = Color(0xFF212F22),
                    surfaceContainerHigh = Color(0xFF2A382A),
                    surfaceContainerHighest = Color(0xFF334133),
                    surfaceVariant = Color(0xFF334133),
                    onSurfaceVariant = Color(0xFFAAC2A9),
                    outlineVariant = Color(0xFF415541)
                )
                SurfaceMode.OLED -> ForestDark.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0C0F0B),
                    surfaceContainer = Color(0xFF131713),
                    surfaceContainerHigh = Color(0xFF191D18),
                    surfaceContainerHighest = Color(0xFF212520),
                    surfaceVariant = Color(0xFF212520),
                    surfaceBright = Color(0xFF2E312D)
                )
            }
            "sunset" -> when (mode) {
                SurfaceMode.LIGHT -> SunsetLight
                SurfaceMode.DARK -> SunsetDark
                SurfaceMode.DUSK -> SunsetDark.copy(
                    background = Color(0xFF2E1B10),
                    surface = Color(0xFF2E1B10),
                    surfaceDim = Color(0xFF2E1B10),
                    surfaceBright = Color(0xFF5F4639),
                    surfaceContainerLowest = Color(0xFF251309),
                    surfaceContainerLow = Color(0xFF352116),
                    surfaceContainer = Color(0xFF3C271C),
                    surfaceContainerHigh = Color(0xFF463024),
                    surfaceContainerHighest = Color(0xFF50382C),
                    surfaceVariant = Color(0xFF50382C),
                    onSurfaceVariant = Color(0xFFDEB29D),
                    outlineVariant = Color(0xFF694938)
                )
                SurfaceMode.OLED -> SunsetDark.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF130D0A),
                    surfaceContainer = Color(0xFF1B1411),
                    surfaceContainerHigh = Color(0xFF211A16),
                    surfaceContainerHighest = Color(0xFF2A221E),
                    surfaceVariant = Color(0xFF2A221E),
                    surfaceBright = Color(0xFF372F2B)
                )
            }
            "rose" -> when (mode) {
                SurfaceMode.LIGHT -> RoseLight
                SurfaceMode.DARK -> RoseDark
                SurfaceMode.DUSK -> RoseDark.copy(
                    background = Color(0xFF2D1A21),
                    surface = Color(0xFF2D1A21),
                    surfaceDim = Color(0xFF2D1A21),
                    surfaceBright = Color(0xFF5C454D),
                    surfaceContainerLowest = Color(0xFF241219),
                    surfaceContainerLow = Color(0xFF342027),
                    surfaceContainer = Color(0xFF3B262E),
                    surfaceContainerHigh = Color(0xFF442F36),
                    surfaceContainerHighest = Color(0xFF4E373F),
                    surfaceVariant = Color(0xFF4E373F),
                    onSurfaceVariant = Color(0xFFD9B1BE),
                    outlineVariant = Color(0xFF664753)
                )
                SurfaceMode.OLED -> RoseDark.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF130D0F),
                    surfaceContainer = Color(0xFF1A1416),
                    surfaceContainerHigh = Color(0xFF211A1C),
                    surfaceContainerHighest = Color(0xFF292224),
                    surfaceVariant = Color(0xFF292224),
                    surfaceBright = Color(0xFF362E31)
                )
            }
            "mono" -> when (mode) {
                SurfaceMode.LIGHT -> MonoLight
                SurfaceMode.DARK -> MonoDark
                SurfaceMode.DUSK -> MonoDark.copy(
                    background = Color(0xFF1D2024),
                    surface = Color(0xFF1D2024),
                    surfaceDim = Color(0xFF1D2024),
                    surfaceBright = Color(0xFF494B51),
                    surfaceContainerLowest = Color(0xFF15181C),
                    surfaceContainerLow = Color(0xFF23262B),
                    surfaceContainer = Color(0xFF292C31),
                    surfaceContainerHigh = Color(0xFF32353A),
                    surfaceContainerHighest = Color(0xFF3B3E43),
                    surfaceVariant = Color(0xFF3B3E43),
                    onSurfaceVariant = Color(0xFFBABBC1),
                    outlineVariant = Color(0xFF4E5055)
                )
                SurfaceMode.OLED -> MonoDark.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0C0E12),
                    surfaceContainer = Color(0xFF141619),
                    surfaceContainerHigh = Color(0xFF1A1C1F),
                    surfaceContainerHighest = Color(0xFF222427),
                    surfaceVariant = Color(0xFF222427),
                    surfaceBright = Color(0xFF2E3034)
                )
            }
            else -> null
        }
    }
}

private val OrionLight = lightColorScheme(
    primary = Color(0xFF4C4ECD), onPrimary = Color(0xFFFBF7FF), primaryContainer = Color(0xFF7478F8), onPrimaryContainer = Color(0xFF000000),
    inversePrimary = Color(0xFF8083FF), secondary = Color(0xFF5C5D78), onSecondary = Color(0xFFFBF7FF), secondaryContainer = Color(0xFFE1E0FF),
    onSecondaryContainer = Color(0xFF4F4F6A), tertiary = Color(0xFF456900), onTertiary = Color(0xFFEFFFD1), tertiaryContainer = Color(0xFFCCFE82),
    onTertiaryContainer = Color(0xFF406200), background = Color(0xFFFCF8FE), onBackground = Color(0xFF32323B), surface = Color(0xFFFCF8FE),
    onSurface = Color(0xFF32323B), surfaceVariant = Color(0xFFE4E1ED), onSurfaceVariant = Color(0xFF5F5E68), surfaceTint = Color(0xFF4C4ECD),
    inverseSurface = Color(0xFF0E0E12), inverseOnSurface = Color(0xFF9E9CA2), error = Color(0xFFA8364B), onError = Color(0xFFFFF7F7),
    errorContainer = Color(0xFFF97386), onErrorContainer = Color(0xFF6E0523), outline = Color(0xFF7B7984), outlineVariant = Color(0xFFB3B0BC),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFFFCF8FE), surfaceContainer = Color(0xFFF0ECF6), surfaceContainerHigh = Color(0xFFEAE7F1),
    surfaceContainerHighest = Color(0xFFE4E1ED), surfaceContainerLow = Color(0xFFF6F2FB), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceDim = Color(0xFFDBD8E4),
    primaryFixed = Color(0xFF7478F8), primaryFixedDim = Color(0xFF676BEA), onPrimaryFixed = Color(0xFF000000), onPrimaryFixedVariant = Color(0xFF02003D),
    secondaryFixed = Color(0xFFE1E0FF), secondaryFixedDim = Color(0xFFD3D1F2), onSecondaryFixed = Color(0xFF3D3D57), onSecondaryFixedVariant = Color(0xFF595974),
    tertiaryFixed = Color(0xFFCCFE82), tertiaryFixedDim = Color(0xFFBFEF76), onTertiaryFixed = Color(0xFF324E00), onTertiaryFixedVariant = Color(0xFF486D00),
)

private val OrionDark = darkColorScheme(
    primary = Color(0xFFC0C1FF), onPrimary = Color(0xFF2A29AD), primaryContainer = Color(0xFF3F40C0), onPrimaryContainer = Color(0xFFE2E0FF),
    inversePrimary = Color(0xFF4C4ECD), secondary = Color(0xFFC5C4E3), onSecondary = Color(0xFF3D3E58), secondaryContainer = Color(0xFF393953),
    onSecondaryContainer = Color(0xFFBDBCDC), tertiary = Color(0xFFF1FFD4), onTertiary = Color(0xFF456900), tertiaryContainer = Color(0xFFCAFB80),
    onTertiaryContainer = Color(0xFF3F6000), background = Color(0xFF0E0E12), onBackground = Color(0xFFE7E4F0), surface = Color(0xFF0E0E12),
    onSurface = Color(0xFFE7E4F0), surfaceVariant = Color(0xFF25252E), onSurfaceVariant = Color(0xFFACAAB5), surfaceTint = Color(0xFFC0C1FF),
    inverseSurface = Color(0xFFFCF8FE), inverseOnSurface = Color(0xFF55545A), error = Color(0xFFF97386), onError = Color(0xFF490013),
    errorContainer = Color(0xFF871C34), onErrorContainer = Color(0xFFFF97A3), outline = Color(0xFF76747F), outlineVariant = Color(0xFF484750),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFF2C2B34), surfaceContainer = Color(0xFF191920), surfaceContainerHigh = Color(0xFF1F1F26),
    surfaceContainerHighest = Color(0xFF25252E), surfaceContainerLow = Color(0xFF131318), surfaceContainerLowest = Color(0xFF000000), surfaceDim = Color(0xFF0E0E12),
    primaryFixed = Color(0xFF7478F8), primaryFixedDim = Color(0xFF676BEA), onPrimaryFixed = Color(0xFF000000), onPrimaryFixedVariant = Color(0xFF02003D),
    secondaryFixed = Color(0xFFE1E0FF), secondaryFixedDim = Color(0xFFD3D1F2), onSecondaryFixed = Color(0xFF3D3D57), onSecondaryFixedVariant = Color(0xFF595974),
    tertiaryFixed = Color(0xFFCCFE82), tertiaryFixedDim = Color(0xFFBFEF76), onTertiaryFixed = Color(0xFF324E00), onTertiaryFixedVariant = Color(0xFF486D00),
)

private val OceanLight = lightColorScheme(
    primary = Color(0xFF006592), onPrimary = Color(0xFFF5F9FF), primaryContainer = Color(0xFF31B8FF), onPrimaryContainer = Color(0xFF00324A),
    inversePrimary = Color(0xFF31B8FF), secondary = Color(0xFF4A6274), onSecondary = Color(0xFFF5F9FF), secondaryContainer = Color(0xFFCDE6FB),
    onSecondaryContainer = Color(0xFF3D5466), tertiary = Color(0xFF9C414F), onTertiary = Color(0xFFFFF7F7), tertiaryContainer = Color(0xFFFD8D9A),
    onTertiaryContainer = Color(0xFF5D1021), background = Color(0xFFF8F9FD), onBackground = Color(0xFF2C3339), surface = Color(0xFFF8F9FD),
    onSurface = Color(0xFF2C3339), surfaceVariant = Color(0xFFDDE3EB), onSurfaceVariant = Color(0xFF596066), surfaceTint = Color(0xFF006592),
    inverseSurface = Color(0xFF0B0F11), inverseOnSurface = Color(0xFF9B9DA1), error = Color(0xFFA83836), onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFA746F), onErrorContainer = Color(0xFF6E0A12), outline = Color(0xFF757B82), outlineVariant = Color(0xFFACB3BA),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFFF8F9FD), surfaceContainer = Color(0xFFEAEEF4), surfaceContainerHigh = Color(0xFFE3E9EF),
    surfaceContainerHighest = Color(0xFFDDE3EB), surfaceContainerLow = Color(0xFFF0F4F9), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceDim = Color(0xFFD4DBE2),
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF89CEFF), onPrimary = Color(0xFF004564), primaryContainer = Color(0xFF00A8EE), onPrimaryContainer = Color(0xFF002335),
    inversePrimary = Color(0xFF006591), secondary = Color(0xFFB1CADE), onSecondary = Color(0xFF2B4354), secondaryContainer = Color(0xFF263E4F),
    onSecondaryContainer = Color(0xFFAAC2D7), tertiary = Color(0xFFFFA2AB), onTertiary = Color(0xFF6A1B2A), tertiaryContainer = Color(0xFFFD8D9A),
    onTertiaryContainer = Color(0xFF5D1021), background = Color(0xFF0B0F11), onBackground = Color(0xFFDFE6EE), surface = Color(0xFF0B0F11),
    onSurface = Color(0xFFDFE6EE), surfaceVariant = Color(0xFF20272C), onSurfaceVariant = Color(0xFFA5ACB3), surfaceTint = Color(0xFF89CEFF),
    inverseSurface = Color(0xFFF8F9FD), inverseOnSurface = Color(0xFF525559), error = Color(0xFFFA746F), onError = Color(0xFF490006),
    errorContainer = Color(0xFF871F21), onErrorContainer = Color(0xFFFF9993), outline = Color(0xFF6F767D), outlineVariant = Color(0xFF42494F),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFF262D33), surfaceContainer = Color(0xFF151A1E), surfaceContainerHigh = Color(0xFF1B2025),
    surfaceContainerHighest = Color(0xFF20272C), surfaceContainerLow = Color(0xFF0F1418), surfaceContainerLowest = Color(0xFF000000), surfaceDim = Color(0xFF0B0F11),
)

private val ForestLight = lightColorScheme(
    primary = Color(0xFF196D33), onPrimary = Color(0xFFE9FFE6), primaryContainer = Color(0xFFA2F6AB), onPrimaryContainer = Color(0xFF005F27),
    inversePrimary = Color(0xFFAAFEB3), secondary = Color(0xFF4D654E), onSecondary = Color(0xFFE9FFE6), secondaryContainer = Color(0xFFCEEACD),
    onSecondaryContainer = Color(0xFF405741), tertiary = Color(0xFF865400), onTertiary = Color(0xFFFFF7F3), tertiaryContainer = Color(0xFFFFAD3B),
    onTertiaryContainer = Color(0xFF543300), background = Color(0xFFF8FAF3), onBackground = Color(0xFF2D342C), surface = Color(0xFFF8FAF3),
    onSurface = Color(0xFF2D342C), surfaceVariant = Color(0xFFDDE5D9), onSurfaceVariant = Color(0xFF596158), surfaceTint = Color(0xFF196D33),
    inverseSurface = Color(0xFF0C0F0B), inverseOnSurface = Color(0xFF9B9E98), error = Color(0xFFA73B21), onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFD795A), onErrorContainer = Color(0xFF6E1400), outline = Color(0xFF757D73), outlineVariant = Color(0xFFACB4A9),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFFF8FAF3), surfaceContainer = Color(0xFFEAF0E6), surfaceContainerHigh = Color(0xFFE4EAE0),
    surfaceContainerHighest = Color(0xFFDDE5D9), surfaceContainerLow = Color(0xFFF1F5EC), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceDim = Color(0xFFD4DCD1),
)

private val ForestDark = darkColorScheme(
    primary = Color(0xFF87D991), onPrimary = Color(0xFF004B1D), primaryContainer = Color(0xFF016027), onPrimaryContainer = Color(0xFFA3F6AC),
    inversePrimary = Color(0xFF196D33), secondary = Color(0xFFB3CEB1), onSecondary = Color(0xFF2F4631), secondaryContainer = Color(0xFF2A412C),
    onSecondaryContainer = Color(0xFFACC6AA), tertiary = Color(0xFFFFC073), onTertiary = Color(0xFF613C00), tertiaryContainer = Color(0xFFFFAD3B),
    onTertiaryContainer = Color(0xFF543300), background = Color(0xFF0C0F0B), onBackground = Color(0xFFE0E8DC), surface = Color(0xFF0C0F0B),
    onSurface = Color(0xFFE0E8DC), surfaceVariant = Color(0xFF202820), onSurfaceVariant = Color(0xFFA5ADA2), surfaceTint = Color(0xFF87D991),
    inverseSurface = Color(0xFFF8FAF3), inverseOnSurface = Color(0xFF525651), error = Color(0xFFF97758), onError = Color(0xFF450900),
    errorContainer = Color(0xFF85230A), onErrorContainer = Color(0xFFFF9B82), outline = Color(0xFF70786E), outlineVariant = Color(0xFF424A41),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFF272E26), surfaceContainer = Color(0xFF151B15), surfaceContainerHigh = Color(0xFF1B211B),
    surfaceContainerHighest = Color(0xFF202820), surfaceContainerLow = Color(0xFF101510), surfaceContainerLowest = Color(0xFF000000), surfaceDim = Color(0xFF0C0F0B),
)

private val SunsetLight = lightColorScheme(
    primary = Color(0xFF9E4400), onPrimary = Color(0xFFFFF7F5), primaryContainer = Color(0xFFF77F37), onPrimaryContainer = Color(0xFF3F1700),
    inversePrimary = Color(0xFFF77F37), secondary = Color(0xFF7C5743), onSecondary = Color(0xFFFFF7F5), secondaryContainer = Color(0xFFFFDBCA),
    onSecondaryContainer = Color(0xFF6D4937), tertiary = Color(0xFF6950A4), onTertiary = Color(0xFFFDF7FF), tertiaryContainer = Color(0xFFBA9FFA),
    onTertiaryContainer = Color(0xFF371B70), background = Color(0xFFFFF8F6), onBackground = Color(0xFF3D2F29), surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF3D2F29), surfaceVariant = Color(0xFFF5DED3), onSurfaceVariant = Color(0xFF6D5C54), surfaceTint = Color(0xFF9E4400),
    inverseSurface = Color(0xFF130D0A), inverseOnSurface = Color(0xFFA79A95), error = Color(0xFFA73B21), onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFD795A), onErrorContainer = Color(0xFF6E1400), outline = Color(0xFF89776E), outlineVariant = Color(0xFFC3AEA4),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFFFFF8F6), surfaceContainer = Color(0xFFFEEAE1), surfaceContainerHigh = Color(0xFFF9E4DB),
    surfaceContainerHighest = Color(0xFFF5DED3), surfaceContainerLow = Color(0xFFFFF1EB), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceDim = Color(0xFFECD5CB),
)

private val SunsetDark = darkColorScheme(
    primary = Color(0xFFFFB690), onPrimary = Color(0xFF6E2D00), primaryContainer = Color(0xFFB54E00), onPrimaryContainer = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFF9E4400), secondary = Color(0xFFEDBCA4), onSecondary = Color(0xFF593827), secondaryContainer = Color(0xFF543422),
    onSecondaryContainer = Color(0xFFE5B59D), tertiary = Color(0xFFC6AFFF), onTertiary = Color(0xFF41277B), tertiaryContainer = Color(0xFFBA9FFA),
    onTertiaryContainer = Color(0xFF371B70), background = Color(0xFF130D0A), onBackground = Color(0xFFF8E1D6), surface = Color(0xFF130D0A),
    onSurface = Color(0xFFF8E1D6), surfaceVariant = Color(0xFF30231C), onSurfaceVariant = Color(0xFFBCA79D), surfaceTint = Color(0xFFFFB690),
    inverseSurface = Color(0xFFFFF8F6), inverseOnSurface = Color(0xFF5D534E), error = Color(0xFFF97758), onError = Color(0xFF450900),
    errorContainer = Color(0xFF85230A), onErrorContainer = Color(0xFFFF9B82), outline = Color(0xFF847269), outlineVariant = Color(0xFF54453D),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFF372922), surfaceContainer = Color(0xFF211712), surfaceContainerHigh = Color(0xFF281D18),
    surfaceContainerHighest = Color(0xFF30231C), surfaceContainerLow = Color(0xFF1A120D), surfaceContainerLowest = Color(0xFF000000), surfaceDim = Color(0xFF130D0A),
)

private val RoseLight = lightColorScheme(
    primary = Color(0xFFA3356A), onPrimary = Color(0xFFFFF7F7), primaryContainer = Color(0xFFFB7BB3), onPrimaryContainer = Color(0xFF54002F),
    inversePrimary = Color(0xFFFB7BB3), secondary = Color(0xFF795562), onSecondary = Color(0xFFFFF7F7), secondaryContainer = Color(0xFFFFD9E4),
    onSecondaryContainer = Color(0xFF6A4855), tertiary = Color(0xFF006B60), onTertiary = Color(0xFFE2FFF8), tertiaryContainer = Color(0xFF8DFFEC),
    onTertiaryContainer = Color(0xFF006258), background = Color(0xFFFFF8F8), onBackground = Color(0xFF3C2F33), surface = Color(0xFFFFF8F8),
    onSurface = Color(0xFF3C2F33), surfaceVariant = Color(0xFFF2DDE3), onSurfaceVariant = Color(0xFF6B5B60), surfaceTint = Color(0xFFA3356A),
    inverseSurface = Color(0xFF130D0F), inverseOnSurface = Color(0xFFA69A9D), error = Color(0xFFA8364B), onError = Color(0xFFFFF7F7),
    errorContainer = Color(0xFFF97386), onErrorContainer = Color(0xFF6E0523), outline = Color(0xFF87767B), outlineVariant = Color(0xFFC0ADB2),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFFFFF8F8), surfaceContainer = Color(0xFFFCE9EE), surfaceContainerHigh = Color(0xFFF7E3E8),
    surfaceContainerHighest = Color(0xFFF2DDE3), surfaceContainerLow = Color(0xFFFFF0F3), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceDim = Color(0xFFEAD5DA),
)

private val RoseDark = darkColorScheme(
    primary = Color(0xFFFFB0CD), onPrimary = Color(0xFF7B124A), primaryContainer = Color(0xFF93285D), onPrimaryContainer = Color(0xFFFFDAE5),
    inversePrimary = Color(0xFFA3356A), secondary = Color(0xFFE8BBC9), onSecondary = Color(0xFF573743), secondaryContainer = Color(0xFF52323E),
    onSecondaryContainer = Color(0xFFE0B3C2), tertiary = Color(0xFFE5FFF9), onTertiary = Color(0xFF006B60), tertiaryContainer = Color(0xFF8DFFEC),
    onTertiaryContainer = Color(0xFF006258), background = Color(0xFF130D0F), onBackground = Color(0xFFF5E0E6), surface = Color(0xFF130D0F),
    onSurface = Color(0xFFF5E0E6), surfaceVariant = Color(0xFF2F2227), onSurfaceVariant = Color(0xFFB9A6AB), surfaceTint = Color(0xFFFFB0CD),
    inverseSurface = Color(0xFFFFF8F8), inverseOnSurface = Color(0xFF5C5355), error = Color(0xFFF97386), onError = Color(0xFF490013),
    errorContainer = Color(0xFF871C34), onErrorContainer = Color(0xFFFF97A3), outline = Color(0xFF827176), outlineVariant = Color(0xFF524449),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFF35292D), surfaceContainer = Color(0xFF20171A), surfaceContainerHigh = Color(0xFF271D20),
    surfaceContainerHighest = Color(0xFF2F2227), surfaceContainerLow = Color(0xFF191114), surfaceContainerLowest = Color(0xFF000000), surfaceDim = Color(0xFF130D0F),
)

private val MonoLight = lightColorScheme(
    primary = Color(0xFF5D5F64), onPrimary = Color(0xFFF8F9FF), primaryContainer = Color(0xFFE1E2E8), onPrimaryContainer = Color(0xFF4F5257),
    inversePrimary = Color(0xFFF2F3FA), secondary = Color(0xFF5D5F64), onSecondary = Color(0xFFF8F9FF), secondaryContainer = Color(0xFFE1E2E8),
    onSecondaryContainer = Color(0xFF4F5257), tertiary = Color(0xFF5D5F64), onTertiary = Color(0xFFF8F9FF), tertiaryContainer = Color(0xFFF2F3FA),
    onTertiaryContainer = Color(0xFF595C61), background = Color(0xFFF9F9FE), onBackground = Color(0xFF2E333A), surface = Color(0xFFF9F9FE),
    onSurface = Color(0xFF2E333A), surfaceVariant = Color(0xFFDFE2EC), onSurfaceVariant = Color(0xFF5B5F67), surfaceTint = Color(0xFF5D5F64),
    inverseSurface = Color(0xFF0C0E12), inverseOnSurface = Color(0xFF9C9DA1), error = Color(0xFFA83836), onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFA746F), onErrorContainer = Color(0xFF6E0A12), outline = Color(0xFF767B83), outlineVariant = Color(0xFFAEB2BB),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFFF9F9FE), surfaceContainer = Color(0xFFEBEEF5), surfaceContainerHigh = Color(0xFFE5E8F0),
    surfaceContainerHighest = Color(0xFFDFE2EC), surfaceContainerLow = Color(0xFFF2F3FA), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceDim = Color(0xFFD6DAE4),
)

private val MonoDark = darkColorScheme(
    primary = Color(0xFFC5C6CC), onPrimary = Color(0xFF3E4045), primaryContainer = Color(0xFF505258), onPrimaryContainer = Color(0xFFE2E3E9),
    inversePrimary = Color(0xFF5D5F64), secondary = Color(0xFFC5C6CC), onSecondary = Color(0xFF3E4045), secondaryContainer = Color(0xFF393B40),
    onSecondaryContainer = Color(0xFFBDBFC5), tertiary = Color(0xFFF8F9FF), onTertiary = Color(0xFF5D5F64), tertiaryContainer = Color(0xFFEAEBF1),
    onTertiaryContainer = Color(0xFF54575C), background = Color(0xFF0C0E12), onBackground = Color(0xFFE2E5EF), surface = Color(0xFF0C0E12),
    onSurface = Color(0xFFE2E5EF), surfaceVariant = Color(0xFF21262D), onSurfaceVariant = Color(0xFFA7ABB4), surfaceTint = Color(0xFFC5C6CC),
    inverseSurface = Color(0xFFF9F9FE), inverseOnSurface = Color(0xFF535559), error = Color(0xFFFA746F), onError = Color(0xFF490006),
    errorContainer = Color(0xFF871F21), onErrorContainer = Color(0xFFFF9993), outline = Color(0xFF71767E), outlineVariant = Color(0xFF444850),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFF282C34), surfaceContainer = Color(0xFF161A1F), surfaceContainerHigh = Color(0xFF1C2026),
    surfaceContainerHighest = Color(0xFF21262D), surfaceContainerLow = Color(0xFF111418), surfaceContainerLowest = Color(0xFF000000), surfaceDim = Color(0xFF0C0E12),
)

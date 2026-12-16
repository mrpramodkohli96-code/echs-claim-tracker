package com.echs.tracker.ui.theme

import androidx.compose.ui.graphics.Color

enum class SurfaceMode(val label: String, val description: String) {
    LIGHT("Light", "Crisp daylight tonal surfaces"),
    DUSK("Dusk", "Soft twilight slate dark"),
    DARK("Dark", "Deep Orion dark surface"),
    OLED("OLED", "Pure #000000 black background")
}

data class SeedPalette(
    val id: String,
    val name: String,
    val subtitle: String,
    val primarySeed: Color,
    val tertiaryAccent: Color? = null
)

object CuratedPalettes {
    val DefaultPaletteId = "saffron_navy"

    val all: List<SeedPalette> = listOf(
        SeedPalette(
            id = "saffron_navy",
            name = "ECHS Tricolor",
            subtitle = "Saffron Amber + Emerald & Navy",
            primarySeed = Color(0xFFFF8C24),
            tertiaryAccent = Color(0xFF10B981)
        ),
        SeedPalette(
            id = "orion",
            name = "Orion",
            subtitle = "Signature Brand Indigo + Acid Lime",
            primarySeed = Color(0xFF4C4ECD),
            tertiaryAccent = Color(0xFFCCFE82)
        ),
        SeedPalette(
            id = "ocean",
            name = "Ocean",
            subtitle = "Electric Sky + Coral Rose",
            primarySeed = Color(0xFF006592),
            tertiaryAccent = Color(0xFFFD8D9A)
        ),
        SeedPalette(
            id = "forest",
            name = "Forest",
            subtitle = "Emerald Jade + Solar Amber",
            primarySeed = Color(0xFF196D33),
            tertiaryAccent = Color(0xFFFFAD3B)
        ),
        SeedPalette(
            id = "sunset",
            name = "Sunset",
            subtitle = "Burnt Tangerine + Soft Violet",
            primarySeed = Color(0xFF9E4400),
            tertiaryAccent = Color(0xFFBA9FFA)
        ),
        SeedPalette(
            id = "rose",
            name = "Rose",
            subtitle = "Vibrant Magenta + Mint Teal",
            primarySeed = Color(0xFFA3356A),
            tertiaryAccent = Color(0xFF8DFFEC)
        ),
        SeedPalette(
            id = "cyber_neon",
            name = "Neon",
            subtitle = "Electric Violet + Cyan Glow",
            primarySeed = Color(0xFF7C3AED),
            tertiaryAccent = Color(0xFF22D3EE)
        ),
        SeedPalette(
            id = "teal_gold",
            name = "Teal Gold",
            subtitle = "Deep Lagoon + Honey Gold",
            primarySeed = Color(0xFF0F766E),
            tertiaryAccent = Color(0xFFFBBF24)
        ),
        SeedPalette(
            id = "cherry_lime",
            name = "Cherry",
            subtitle = "Crimson Red + Lime Volt",
            primarySeed = Color(0xFFE11D48),
            tertiaryAccent = Color(0xFFA3E635)
        ),
        SeedPalette(
            id = "cobalt_peach",
            name = "Cobalt",
            subtitle = "Royal Blue + Warm Peach",
            primarySeed = Color(0xFF2563EB),
            tertiaryAccent = Color(0xFFFB923C)
        ),
        SeedPalette(
            id = "plum_mint",
            name = "Plum",
            subtitle = "Imperial Purple + Fresh Mint",
            primarySeed = Color(0xFF9333EA),
            tertiaryAccent = Color(0xFF34D399)
        ),
        SeedPalette(
            id = "aurora",
            name = "Aurora",
            subtitle = "Glacier Cyan + Berry Pink",
            primarySeed = Color(0xFF0891B2),
            tertiaryAccent = Color(0xFFF472B6)
        ),
        SeedPalette(
            id = "ember",
            name = "Ember",
            subtitle = "Crimson Ruby + Gold",
            primarySeed = Color(0xFFDC2626),
            tertiaryAccent = Color(0xFFFACC15)
        ),
        SeedPalette(
            id = "mono",
            name = "Mono",
            subtitle = "Neutral Technical Graphite",
            primarySeed = Color(0xFF5D5F64),
            tertiaryAccent = Color(0xFFEAEBF1)
        )
    )

    fun findById(id: String): SeedPalette =
        all.firstOrNull { it.id == id } ?: all.first()
}

data class ThemeConfig(
    val surfaceMode: SurfaceMode = SurfaceMode.DARK,
    val paletteId: String = CuratedPalettes.DefaultPaletteId,
    val useDynamicColor: Boolean = false,
    val useShortNavBar: Boolean = false,
    val useMulticolorCards: Boolean = true
)

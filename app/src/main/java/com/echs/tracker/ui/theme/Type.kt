package com.echs.tracker.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Material 3 Expressive typography matching Orion Store's emphasized tokens.
 * Bold weights are strictly reserved for headlines, emphasized titles, selected states, and primary buttons.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun forgeTypography(): Typography = Typography().run {
    copy(
        displaySmallEmphasized = displaySmallEmphasized.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp
        ),
        headlineLargeEmphasized = headlineLargeEmphasized.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp
        ),
        headlineMediumEmphasized = headlineMediumEmphasized.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp
        ),
        headlineSmallEmphasized = headlineSmallEmphasized.copy(
            fontWeight = FontWeight.Bold
        ),
        titleLargeEmphasized = titleLargeEmphasized.copy(
            fontWeight = FontWeight.Bold
        ),
        titleMediumEmphasized = titleMediumEmphasized.copy(
            fontWeight = FontWeight.Bold
        ),
        titleSmallEmphasized = titleSmallEmphasized.copy(
            fontWeight = FontWeight.Bold
        ),
        labelLargeEmphasized = labelLargeEmphasized.copy(
            fontWeight = FontWeight.Bold
        ),
        labelMediumEmphasized = labelMediumEmphasized.copy(
            fontWeight = FontWeight.Bold
        )
    )
}

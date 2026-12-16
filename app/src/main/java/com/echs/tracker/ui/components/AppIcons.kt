package com.echs.tracker.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.composables.icons.materialsymbols.rounded.R as OutlinedR
import com.composables.icons.materialsymbols.roundedfilled.R as FilledR

data class DualSymbolIcon(
    @param:DrawableRes val outlinedRes: Int,
    @param:DrawableRes val filledRes: Int
)

/**
 * Material Symbols Rounded icon registry with outlined <-> filled state switching.
 */
object AppSymbols {
    val ApkInstall = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_apk_install_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_apk_install_rounded_filled
    )
    val SystemUpdate = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_system_update_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_system_update_rounded_filled
    )
    val Settings = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_settings_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_settings_rounded_filled
    )
    val Apps = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_apps_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_apps_rounded_filled
    )
    val ApkDocument = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_apk_document_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_apk_document_rounded_filled
    )
    val FolderOpen = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_folder_open_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_folder_open_rounded_filled
    )
    val Download = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_download_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_download_rounded_filled
    )
    val Upload = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_upload_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_upload_rounded_filled
    )
    val VerifiedUser = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_verified_user_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_verified_user_rounded_filled
    )
    val Verified = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_verified_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_verified_rounded_filled
    )
    val Shield = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_shield_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_shield_rounded_filled
    )
    val Palette = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_palette_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_palette_rounded_filled
    )
    val LightMode = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_light_mode_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_light_mode_rounded_filled
    )
    val Bedtime = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_bedtime_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_bedtime_rounded_filled
    )
    val DarkMode = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_dark_mode_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_dark_mode_rounded_filled
    )
    val Contrast = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_contrast_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_contrast_rounded_filled
    )
    val Search = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_search_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_search_rounded_filled
    )
    val Close = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_close_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_close_rounded_filled
    )
    val CheckCircle = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_check_circle_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_check_circle_rounded_filled
    )
    val Refresh = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_refresh_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_refresh_rounded_filled
    )
    val Delete = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_delete_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_delete_rounded_filled
    )
    val Info = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_info_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_info_rounded_filled
    )
    val Warning = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_warning_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_warning_rounded_filled
    )
    val Error = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_error_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_error_rounded_filled
    )
    val OpenInNew = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_open_in_new_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_open_in_new_rounded_filled
    )
    val Share = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_share_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_share_rounded_filled
    )
    val Android = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_android_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_android_rounded_filled
    )
    val Memory = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_memory_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_memory_rounded_filled
    )
    val Storage = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_storage_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_storage_rounded_filled
    )
    val History = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_history_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_history_rounded_filled
    )
    val Bolt = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_bolt_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_bolt_rounded_filled
    )
    val AutoAwesome = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_auto_awesome_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_auto_awesome_rounded_filled
    )
    val Key = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_key_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_key_rounded_filled
    )
    val Lock = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_lock_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_lock_rounded_filled
    )
    val Tune = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_tune_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_tune_rounded_filled
    )
    val ChevronRight = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_chevron_right_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_chevron_right_rounded_filled
    )
    val Update = DualSymbolIcon(
        outlinedRes = OutlinedR.drawable.materialsymbols_ic_update_rounded,
        filledRes = FilledR.drawable.materialsymbols_ic_update_rounded_filled
    )
}

@Composable
fun SymbolIcon(
    symbol: DualSymbolIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    tint: Color = LocalContentColor.current
) {
    Icon(
        painter = painterResource(id = if (selected) symbol.filledRes else symbol.outlinedRes),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}

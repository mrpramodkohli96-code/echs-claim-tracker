package com.echs.tracker.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.echs.tracker.R
import com.echs.tracker.model.EchsClaim
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AppSheet {
    data object AddClaim : AppSheet
    data class ProcessUpdateClaim(val claim: EchsClaim) : AppSheet
    data class QuickStagePicker(val claim: EchsClaim, val initialStage: com.echs.tracker.model.ClaimStage = claim.stage) : AppSheet
    data class CaptchaTrack(val claimId: String, val serviceNo: String) : AppSheet
    data class ClaimDetails(val claim: EchsClaim) : AppSheet
    data object MotionDesignLab : AppSheet
}

@Stable
class SheetController {
    private val _currentSheet = MutableStateFlow<AppSheet?>(null)
    val currentSheet: StateFlow<AppSheet?> = _currentSheet.asStateFlow()

    fun show(sheet: AppSheet) {
        _currentSheet.value = sheet
    }

    fun clear() {
        _currentSheet.value = null
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OrionSheetTitle(
    title: String,
    symbol: DualSymbolIcon? = null,
    subtitle: String? = null,
    useEchsLogo: Boolean = false,
    onClose: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (useEchsLogo) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(Color.White.copy(alpha = 0.96f), MaterialShapes.Cookie6Sided.toShape()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.echs_logo),
                    contentDescription = "ECHS Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
        } else {
            symbol?.let {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(cs.primaryContainer, MaterialShapes.Cookie6Sided.toShape()),
                    contentAlignment = Alignment.Center
                ) {
                    SymbolIcon(
                        symbol = it,
                        contentDescription = null,
                        selected = true,
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmallEmphasized
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
        onClose?.let {
            IconButton(onClick = it) {
                SymbolIcon(symbol = AppSymbols.Close, contentDescription = "Close")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CentralizedSheetHost(
    controller: SheetController,
    renderContent: @Composable (sheet: AppSheet, dismissWithSpring: () -> Unit) -> Unit
) {
    val activeSheet by controller.currentSheet.collectAsState()
    val scope = rememberCoroutineScope()

    activeSheet?.let { sheet ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val dismissWithSpring: () -> Unit = {
            scope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                controller.clear()
            }
        }

        ModalBottomSheet(
            onDismissRequest = { controller.clear() },
            sheetState = sheetState,
            sheetMaxWidth = 640.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
        ) {
            renderContent(sheet, dismissWithSpring)
        }
    }
}

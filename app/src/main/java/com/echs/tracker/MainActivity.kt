package com.echs.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.echs.tracker.ui.components.CentralizedSheetHost
import com.echs.tracker.ui.components.OrionBottomDock
import com.echs.tracker.ui.components.OrionSnackbarCard
import com.echs.tracker.ui.components.ThemeRevealHost
import com.echs.tracker.ui.screens.ClaimProcessScreen
import com.echs.tracker.ui.screens.ClaimsScreen
import com.echs.tracker.ui.screens.SettingsScreen
import com.echs.tracker.ui.screens.SheetContentRouter
import com.echs.tracker.ui.theme.EchsTheme
import com.echs.tracker.ui.viewmodel.EchsTab
import com.echs.tracker.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val themeConfig by viewModel.themeConfig.collectAsState()

            EchsTheme(config = themeConfig) {
                ThemeRevealHost {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        EchsRoot(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EchsRoot(viewModel: MainViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()
    val themeConfig by viewModel.themeConfig.collectAsState()
    val claims by viewModel.claims.collectAsState()
    val selectedProcessClaimId by viewModel.selectedProcessClaimId.collectAsState()
    val selectedProcessClaim = remember(claims, selectedProcessClaimId) {
        selectedProcessClaimId?.let { id -> claims.firstOrNull { it.id == id } }
    }
    val actionBadgeCount = remember(claims) { claims.count { it.stage.needsAction } }
    val snackbarHostState = remember { SnackbarHostState() }

    var dockShown by remember { mutableStateOf(true) }
    LaunchedEffect(activeTab) { dockShown = true }

    val hideOnScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f) dockShown = false
                else if (available.y > 8f) dockShown = true
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 86.dp
    val contentPadding = PaddingValues(top = topInset, bottom = bottomInset)
    val savedStateHolder = rememberSaveableStateHolder()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(hideOnScroll)
    ) {
        AnimatedContent(
            targetState = selectedProcessClaim,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "claim_detail_nav"
        ) { processClaim ->
            if (processClaim != null) {
                ClaimProcessScreen(
                    claim = processClaim,
                    viewModel = viewModel,
                    onBack = { viewModel.closeProcessDetail() }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    savedStateHolder.SaveableStateProvider(activeTab.name) {
                        when (activeTab) {
                            EchsTab.CLAIMS -> ClaimsScreen(
                                viewModel = viewModel,
                                contentPadding = contentPadding
                            )
                            EchsTab.SETTINGS -> SettingsScreen(
                                viewModel = viewModel,
                                contentPadding = contentPadding
                            )
                        }
                    }

                    OrionBottomDock(
                        activeTab = activeTab,
                        onSelectTab = { viewModel.selectTab(it) },
                        actionBadgeCount = actionBadgeCount,
                        shown = dockShown,
                        surfaceMode = themeConfig.surfaceMode,
                        useShortNavBar = themeConfig.useShortNavBar,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 84.dp)
        ) { data ->
            OrionSnackbarCard(data)
        }
    }

    CentralizedSheetHost(controller = viewModel.sheetController) { sheet, dismissWithSpring ->
        SheetContentRouter(
            sheet = sheet,
            viewModel = viewModel,
            dismissWithSpring = dismissWithSpring
        )
    }
}

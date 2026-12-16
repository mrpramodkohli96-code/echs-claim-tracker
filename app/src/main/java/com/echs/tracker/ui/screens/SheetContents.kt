package com.echs.tracker.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.echs.tracker.model.ClaimCategory
import com.echs.tracker.model.ClaimStage
import com.echs.tracker.model.EchsClaim
import com.echs.tracker.ui.components.AppSheet
import com.echs.tracker.ui.components.AppSymbols
import com.echs.tracker.ui.components.CategoryHeader
import com.echs.tracker.ui.components.ExpressivePrimaryButton
import com.echs.tracker.ui.components.ExpressiveTonalButton
import com.echs.tracker.ui.components.Eyebrow
import com.echs.tracker.ui.components.InsightChip
import com.echs.tracker.ui.components.MorphBlob
import com.echs.tracker.ui.components.OrionChoicePill
import com.echs.tracker.ui.components.OrionCtaButton
import com.echs.tracker.ui.components.OrionSheetTitle
import com.echs.tracker.ui.components.SegmentedColumn
import com.echs.tracker.ui.components.SegmentedListItem
import com.echs.tracker.ui.components.SymbolIcon
import com.echs.tracker.ui.components.TonalBadge
import com.echs.tracker.ui.components.tonalPair
import com.echs.tracker.ui.viewmodel.CaptchaTrackUiState
import com.echs.tracker.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SheetContentRouter(
    sheet: AppSheet,
    viewModel: MainViewModel,
    dismissWithSpring: () -> Unit
) {
    when (sheet) {
        AppSheet.AddClaim -> AddClaimSheetContent(
            viewModel = viewModel,
            onDismiss = dismissWithSpring
        )
        is AppSheet.ProcessUpdateClaim -> ProcessUpdateClaimSheetContent(
            claim = sheet.claim,
            viewModel = viewModel,
            onDismiss = dismissWithSpring
        )
        is AppSheet.QuickStagePicker -> QuickStagePickerSheetContent(
            claim = sheet.claim,
            initialStage = sheet.initialStage,
            viewModel = viewModel,
            onDismiss = dismissWithSpring
        )
        is AppSheet.CaptchaTrack -> CaptchaTrackSheetContent(
            claimId = sheet.claimId,
            serviceNo = sheet.serviceNo,
            viewModel = viewModel,
            onDismiss = {
                viewModel.clearCaptchaState()
                dismissWithSpring()
            }
        )
        is AppSheet.ClaimDetails -> ClaimDetailsSheetContent(
            claim = sheet.claim,
            viewModel = viewModel,
            onDismiss = dismissWithSpring
        )
        AppSheet.MotionDesignLab -> MotionDesignLabSheetContent(
            onDismiss = dismissWithSpring
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddClaimSheetContent(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    var claimId by remember { mutableStateOf("") }
    var patientName by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Self") }
    var category by remember { mutableStateOf(ClaimCategory.MEDICINE) }
    var claimedAmount by remember { mutableStateOf("") }
    var submittedDate by remember {
        mutableStateOf(SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date()))
    }

    val relations = remember { listOf("Self", "Spouse", "Father", "Mother", "Son", "Daughter") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OrionSheetTitle(
            title = "Add ECHS Claim ID",
            useEchsLogo = true,
            subtitle = "Service No ${profile.serviceNumber} · Only Claim ID is required",
            onClose = onDismiss
        )

        OutlinedTextField(
            value = claimId,
            onValueChange = { claimId = it.filter { c -> c.isLetterOrDigit() || c == '-' }.take(24) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text("Claim ID *") }
        )

        OutlinedTextField(
            value = patientName,
            onValueChange = { patientName = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Patient Name (optional, e.g. Nandan Ram)") }
        )

        CategoryHeader(title = "Relation")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            relations.forEach { rel ->
                OrionChoicePill(
                    selected = relation == rel,
                    label = rel,
                    onClick = { relation = rel }
                )
            }
        }

        CategoryHeader(title = "Claim Category")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ClaimCategory.entries.forEach { cat ->
                OrionChoicePill(
                    selected = category == cat,
                    label = cat.label,
                    onClick = { category = cat }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = claimedAmount,
                onValueChange = { claimedAmount = it.filter(Char::isDigit) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Claimed ₹ (opt)") }
            )
            OutlinedTextField(
                value = submittedDate,
                onValueChange = { submittedDate = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Submitted Date") }
            )
        }

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OrionCtaButton(
                text = "Save Only",
                tonal = true,
                enabled = claimId.isNotBlank(),
                onClick = {
                    viewModel.addClaim(
                        claimId = claimId,
                        patientName = patientName,
                        relation = relation,
                        category = category,
                        claimedAmount = claimedAmount,
                        submittedDate = submittedDate,
                        trackNow = false
                    )
                    onDismiss()
                },
                modifier = Modifier.weight(0.85f)
            )
            OrionCtaButton(
                text = "Save & Track Live",
                icon = AppSymbols.Search,
                enabled = claimId.isNotBlank(),
                onClick = {
                    onDismiss()
                    viewModel.addClaim(
                        claimId = claimId,
                        patientName = patientName,
                        relation = relation,
                        category = category,
                        claimedAmount = claimedAmount,
                        submittedDate = submittedDate,
                        trackNow = true
                    )
                },
                modifier = Modifier.weight(1.15f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun QuickStagePickerSheetContent(
    claim: EchsClaim,
    initialStage: ClaimStage,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var selectedStage by remember { mutableStateOf(initialStage) }
    var note by remember {
        mutableStateOf(
            if (initialStage != claim.stage) initialStage.label else claim.liveStatusText
        )
    }
    var approvedAmt by remember { mutableStateOf(claim.approvedAmountDisplay) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OrionSheetTitle(
            title = "Update Stage · #${claim.claimId}",
            useEchsLogo = true,
            subtitle = "Select current ECHS claim stage & note",
            onClose = onDismiss
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClaimStage.entries.forEach { st ->
                OrionChoicePill(
                    selected = selectedStage == st,
                    label = st.shortLabel,
                    onClick = {
                        selectedStage = st
                        note = st.label
                    }
                )
            }
        }

        OutlinedTextField(
            value = approvedAmt,
            onValueChange = { approvedAmt = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Approved / Paid ₹ (optional)") }
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            label = { Text("Status / Remark Note") }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OrionCtaButton(
                text = "Cancel",
                tonal = true,
                onClick = onDismiss,
                modifier = Modifier.weight(0.75f)
            )
            OrionCtaButton(
                text = "Save Stage",
                icon = AppSymbols.CheckCircle,
                onClick = {
                    viewModel.updateClaimManual(
                        claimId = claim.id,
                        patientName = claim.patientName,
                        relation = claim.relation,
                        category = claim.category,
                        stage = selectedStage,
                        statusNote = note,
                        claimedAmount = claim.claimedAmountDisplay,
                        approvedAmount = approvedAmt,
                        submittedDate = claim.submittedDate,
                        settledDate = claim.settledDate
                    )
                    onDismiss()
                },
                modifier = Modifier.weight(1.25f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ProcessUpdateClaimSheetContent(
    claim: EchsClaim,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var patientName by remember { mutableStateOf(claim.patientName) }
    var relation by remember { mutableStateOf(claim.relation) }
    var category by remember { mutableStateOf(claim.category) }
    var stage by remember { mutableStateOf(claim.stage) }
    var statusNote by remember { mutableStateOf(claim.liveStatusText) }
    var claimedAmt by remember { mutableStateOf(claim.claimedAmountDisplay) }
    var approvedAmt by remember { mutableStateOf(claim.approvedAmountDisplay) }
    var submittedDate by remember { mutableStateOf(claim.submittedDate) }
    var settledDate by remember { mutableStateOf(claim.settledDate) }

    val relations = remember { listOf("Self", "Spouse", "Father", "Mother", "Son", "Daughter") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OrionSheetTitle(
            title = "Process & Update",
            useEchsLogo = true,
            subtitle = "Claim ID #${claim.claimId} · Service ${claim.serviceNumber}",
            onClose = onDismiss
        )

        OutlinedTextField(
            value = patientName,
            onValueChange = { patientName = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Patient Name") }
        )

        CategoryHeader(title = "Relation")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            relations.forEach { rel ->
                OrionChoicePill(
                    selected = relation == rel,
                    label = rel,
                    onClick = { relation = rel }
                )
            }
        }

        CategoryHeader(title = "Category")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ClaimCategory.entries.forEach { cat ->
                OrionChoicePill(
                    selected = category == cat,
                    label = cat.label,
                    onClick = { category = cat }
                )
            }
        }

        CategoryHeader(title = "Processing Stage (5-Step Bar)")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ClaimStage.entries.forEach { st ->
                OrionChoicePill(
                    selected = stage == st,
                    label = st.shortLabel,
                    onClick = {
                        stage = st
                        if (statusNote.isBlank() || ClaimStage.entries.any { it.label == statusNote }) {
                            statusNote = st.label
                        }
                    }
                )
            }
        }

        OutlinedTextField(
            value = statusNote,
            onValueChange = { statusNote = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Status Headline") }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = claimedAmt,
                onValueChange = { claimedAmt = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Claimed ₹") }
            )
            OutlinedTextField(
                value = approvedAmt,
                onValueChange = { approvedAmt = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Approved ₹") }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = submittedDate,
                onValueChange = { submittedDate = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Submitted Date") }
            )
            OutlinedTextField(
                value = settledDate,
                onValueChange = { settledDate = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Settled Date (opt)") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OrionCtaButton(
                text = "Delete",
                tonal = true,
                onClick = {
                    viewModel.deleteClaim(claim)
                    onDismiss()
                },
                modifier = Modifier.weight(0.7f)
            )
            OrionCtaButton(
                text = "Save Process",
                icon = AppSymbols.CheckCircle,
                onClick = {
                    viewModel.updateClaimManual(
                        claimId = claim.id,
                        patientName = patientName,
                        relation = relation,
                        category = category,
                        stage = stage,
                        statusNote = statusNote,
                        claimedAmount = claimedAmt,
                        approvedAmount = approvedAmt,
                        submittedDate = submittedDate,
                        settledDate = settledDate
                    )
                    onDismiss()
                },
                modifier = Modifier.weight(1.3f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CaptchaTrackSheetContent(
    claimId: String,
    serviceNo: String,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val trackState by viewModel.captchaTrackState.collectAsState()
    val allClaims by viewModel.claims.collectAsState()
    var captchaText by remember(claimId) { mutableStateOf("") }

    LaunchedEffect(trackState) {
        if (trackState is CaptchaTrackUiState.AwaitingUserCaptcha) {
            captchaText = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OrionSheetTitle(
            title = "Track Claim #$claimId",
            symbol = AppSymbols.Shield,
            subtitle = "Service No $serviceNo · Automated UTIITSL lookup",
            useEchsLogo = true,
            onClose = onDismiss
        )

        when (val st = trackState) {
            CaptchaTrackUiState.Idle,
            is CaptchaTrackUiState.LoadingCaptcha -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cs.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LoadingIndicator(modifier = Modifier.size(44.dp))
                        Text(
                            text = "Connecting to echsbpa.utiitsl.com…",
                            style = MaterialTheme.typography.titleSmallEmphasized
                        )
                        LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            is CaptchaTrackUiState.AwaitingUserCaptcha -> {
                if (!st.errorBanner.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = cs.errorContainer,
                        contentColor = cs.onErrorContainer
                    ) {
                        Text(
                            text = st.errorBanner,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cs.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Eyebrow(text = "STEP 1 · TYPE OFFICIAL UTIITSL CAPTCHA")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(72.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White
                            ) {
                                Image(
                                    bitmap = st.session.captchaBitmap.asImageBitmap(),
                                    contentDescription = "UTIITSL CAPTCHA",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp)
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { viewModel.refreshCaptcha() },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(48.dp)
                            ) {
                                SymbolIcon(symbol = AppSymbols.Refresh, contentDescription = "Refresh CAPTCHA")
                            }
                        }

                        OutlinedTextField(
                            value = captchaText,
                            onValueChange = { captchaText = it.take(12) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Enter CAPTCHA characters") },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (captchaText.isNotBlank()) {
                                        viewModel.submitUserCaptcha(captchaText)
                                    }
                                }
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OrionCtaButton(
                        text = "Cancel",
                        tonal = true,
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.75f)
                    )
                    OrionCtaButton(
                        text = "Track Now",
                        icon = AppSymbols.Search,
                        enabled = captchaText.isNotBlank(),
                        onClick = { viewModel.submitUserCaptcha(captchaText) },
                        modifier = Modifier.weight(1.25f)
                    )
                }
            }

            is CaptchaTrackUiState.Submitting -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cs.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LoadingIndicator(
                            modifier = Modifier.size(44.dp),
                            color = cs.onPrimaryContainer
                        )
                        Text(
                            text = "Fetching status for Claim #${st.claimId}…",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = cs.onPrimaryContainer
                        )
                        LinearWavyProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = cs.onPrimaryContainer
                        )
                    }
                }
            }

            is CaptchaTrackUiState.Completed -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = if (st.result.mappedStage.needsAction) cs.errorContainer else cs.tertiaryContainer
                ) {
                    val cardFg = if (st.result.mappedStage.needsAction) cs.onErrorContainer else cs.onTertiaryContainer
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Eyebrow(text = "LIVE UTIITSL STATUS", color = cardFg.copy(alpha = 0.8f))
                        Text(
                            text = st.result.stageLabel,
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = cardFg
                        )
                        val progress = ((st.result.mappedStage.stepIndex + 1) / 5f).coerceIn(0.15f, 1f)
                        LinearWavyProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = cardFg
                        )
                    }
                }

                if (st.result.fields.isNotEmpty()) {
                    SegmentedColumn {
                        val rows = st.result.fields.entries.toList().take(12)
                        rows.forEachIndexed { idx, (k, v) ->
                            SegmentedListItem(
                                index = idx,
                                count = rows.size,
                                title = v,
                                subtitle = k,
                                leadingIcon = AppSymbols.Info
                            )
                        }
                    }
                } else if (st.result.summaryLines.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = cs.surfaceContainerHigh
                    ) {
                        Text(
                            text = st.result.summaryLines.joinToString("\n"),
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                val currentIdx = allClaims.indexOfFirst { it.claimId.equals(st.claim.claimId, ignoreCase = true) }
                val nextClaim = if (allClaims.size > 1 && currentIdx >= 0) {
                    allClaims[(currentIdx + 1) % allClaims.size]
                } else {
                    null
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (nextClaim != null && nextClaim.claimId != st.claim.claimId) {
                        ExpressiveTonalButton(
                            text = "Track #${nextClaim.claimId}",
                            icon = AppSymbols.Refresh,
                            onClick = { viewModel.startLiveTrack(nextClaim) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ExpressivePrimaryButton(
                        text = "Done",
                        icon = AppSymbols.CheckCircle,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            is CaptchaTrackUiState.Failed -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cs.errorContainer,
                    contentColor = cs.onErrorContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lookup Could Not Complete",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                        Text(
                            text = st.message,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OrionCtaButton(
                        text = "Close",
                        tonal = true,
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.8f)
                    )
                    OrionCtaButton(
                        text = "Retry CAPTCHA",
                        icon = AppSymbols.Refresh,
                        onClick = { viewModel.loadCaptchaFor(st.claimId, st.serviceNo) },
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ClaimDetailsSheetContent(
    claim: EchsClaim,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val (bg, fg) = tonalPair(Color(claim.category.accentHex))
    val prog = ((claim.stage.stepIndex + 1) / 5f).coerceIn(0.15f, 1f)
    val dateFmt = remember { SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(bg, MaterialShapes.Cookie9Sided.toShape()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = claim.claimId.takeLast(3),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    fontWeight = FontWeight.Bold,
                    color = fg
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Eyebrow(text = "CLAIM ID #${claim.claimId} · SERVICE ${claim.serviceNumber}", color = fg)
                Text(
                    text = claim.patientName.ifBlank { "Claim #${claim.claimId}" },
                    style = MaterialTheme.typography.titleLargeEmphasized
                )
                Text(
                    text = "${claim.relation} · ${claim.category.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                SymbolIcon(symbol = AppSymbols.Close, contentDescription = "Close")
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InsightChip(symbol = AppSymbols.Shield, text = claim.stage.shortLabel, warn = claim.stage.needsAction)
            if (claim.claimedAmountDisplay.isNotBlank()) {
                InsightChip(symbol = AppSymbols.Storage, text = "Claimed ${claim.claimedAmountDisplay}")
            }
            if (claim.approvedAmountDisplay.isNotBlank()) {
                InsightChip(symbol = AppSymbols.CheckCircle, text = "Approved ${claim.approvedAmountDisplay}")
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = if (claim.stage.needsAction) cs.errorContainer else cs.primaryContainer
        ) {
            val cardFg = if (claim.stage.needsAction) cs.onErrorContainer else cs.onPrimaryContainer
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = claim.liveStatusText,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = cardFg,
                        modifier = Modifier.weight(1f)
                    )
                    TonalBadge(
                        text = "${(prog * 100).toInt()}%",
                        containerColor = cardFg.copy(alpha = 0.16f),
                        contentColor = cardFg,
                        emphasized = true
                    )
                }
                LinearWavyProgressIndicator(
                    progress = { prog },
                    modifier = Modifier.fillMaxWidth(),
                    color = cardFg,
                    trackColor = cardFg.copy(alpha = 0.22f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveTonalButton(
                text = "Process & Update",
                icon = AppSymbols.Tune,
                onClick = { viewModel.sheetController.show(AppSheet.ProcessUpdateClaim(claim)) },
                modifier = Modifier.weight(1f)
            )
            ExpressivePrimaryButton(
                text = "Track Live",
                icon = AppSymbols.Search,
                onClick = { viewModel.startLiveTrack(claim) },
                modifier = Modifier.weight(1f)
            )
        }

        if (claim.liveDetailsSummary.isNotBlank()) {
            CategoryHeader(title = "Parsed UTIITSL Details")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = cs.surfaceContainerHigh
            ) {
                Text(
                    text = claim.liveDetailsSummary,
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurface
                )
            }
        }

        if (claim.history.isNotEmpty()) {
            CategoryHeader(title = "Tracking History")
            SegmentedColumn {
                val entries = claim.history.take(8)
                entries.forEachIndexed { idx, ev ->
                    SegmentedListItem(
                        index = idx,
                        count = entries.size,
                        title = ev.stage.label,
                        subtitle = "${dateFmt.format(Date(ev.timestampMs))} · ${ev.note}",
                        leadingIcon = if (ev.stage.needsAction) AppSymbols.Warning else AppSymbols.CheckCircle
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveTonalButton(
                text = "Copy ID",
                icon = AppSymbols.Key,
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("ECHS Claim ID", claim.claimId))
                    viewModel.showToast("Copied Claim ID ${claim.claimId}")
                },
                modifier = Modifier.weight(1f)
            )
            ExpressiveTonalButton(
                text = "Share",
                icon = AppSymbols.Share,
                onClick = {
                    val summary = "ECHS Claim #${claim.claimId}\n" +
                        "Service No: ${claim.serviceNumber}\n" +
                        "Status: ${claim.liveStatusText}\n" +
                        claim.liveDetailsSummary
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, summary.trim())
                    }
                    runCatching { context.startActivity(Intent.createChooser(intent, "Share Claim Status")) }
                },
                modifier = Modifier.weight(1f)
            )
            ExpressiveTonalButton(
                text = "Delete",
                icon = AppSymbols.Delete,
                onClick = {
                    viewModel.deleteClaim(claim)
                    onDismiss()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun MotionDesignLabSheetContent(
    onDismiss: () -> Unit
) {
    val sliderState = rememberSliderState(value = 0.65f)
    var shapeStep by remember { mutableIntStateOf(0) }
    val heroShapes = remember {
        listOf(
            MaterialShapes.Cookie9Sided,
            MaterialShapes.Sunny,
            MaterialShapes.Clover4Leaf,
            MaterialShapes.SoftBurst,
            MaterialShapes.Cookie12Sided
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OrionSheetTitle(
            title = "Expressive Motion Lab",
            symbol = AppSymbols.AutoAwesome,
            subtitle = "Orion quarter-turn MorphBlob, M3E springs & wavy indicators",
            onClose = onDismiss
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MorphBlob(
                        polygons = heroShapes,
                        index = shapeStep,
                        size = 72.dp,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        SymbolIcon(
                            symbol = AppSymbols.AutoAwesome,
                            contentDescription = null,
                            selected = true,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    LoadingIndicator(modifier = Modifier.size(48.dp))
                    CircularWavyProgressIndicator(
                        progress = { sliderState.value },
                        modifier = Modifier.size(48.dp)
                    )
                }

                LinearWavyProgressIndicator(
                    progress = { sliderState.value },
                    modifier = Modifier.fillMaxWidth()
                )

                Slider(
                    state = sliderState,
                    onValueChange = { sliderState.value = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OrionCtaButton(
                        text = "Morph Shape",
                        icon = AppSymbols.Bolt,
                        onClick = { shapeStep++ },
                        modifier = Modifier.weight(1f)
                    )
                    OrionCtaButton(
                        text = "Close",
                        onClick = onDismiss,
                        tonal = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

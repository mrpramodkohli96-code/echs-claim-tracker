package com.echs.tracker.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echs.tracker.BuildConfig
import com.echs.tracker.R
import com.echs.tracker.model.ClaimCategory
import com.echs.tracker.model.ClaimFilter
import com.echs.tracker.model.ClaimStage
import com.echs.tracker.model.EchsClaim
import com.echs.tracker.ui.components.AppSheet
import com.echs.tracker.ui.components.AppSymbols
import com.echs.tracker.ui.components.ExpressivePrimaryButton
import com.echs.tracker.ui.components.ExpressiveTonalButton
import com.echs.tracker.ui.components.Eyebrow
import com.echs.tracker.ui.components.LocalThemeReveal
import com.echs.tracker.ui.components.MorphBlob
import com.echs.tracker.ui.components.OrionChoicePill
import com.echs.tracker.ui.components.OrionTopHeader
import com.echs.tracker.ui.components.RotatingPolygonWatermark
import com.echs.tracker.ui.components.SectionTitle
import com.echs.tracker.ui.components.SymbolIcon
import com.echs.tracker.ui.components.reveal
import com.echs.tracker.ui.components.springClick
import com.echs.tracker.ui.components.tonalPair
import com.echs.tracker.ui.components.trackCenter
import com.echs.tracker.ui.theme.isLight
import com.echs.tracker.ui.viewmodel.EchsTab
import com.echs.tracker.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ClaimsScreen(
    viewModel: MainViewModel,
    contentPadding: PaddingValues
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val claims by viewModel.claims.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val themeConfig by viewModel.themeConfig.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeFilter by viewModel.claimFilter.collectAsState()
    val claimIdInput by viewModel.claimIdInput.collectAsState()
    var noteInput by remember { mutableStateOf("") }

    val reveal = LocalThemeReveal.current
    val paletteBtnCenter = remember { mutableStateOf(Offset.Zero) }
    val actionNeededCount = remember(claims) { claims.count { it.stage.needsAction } }

    val filteredClaims = remember(claims, searchQuery, activeFilter) {
        claims.filter { claim ->
            val matchQuery = searchQuery.isBlank() ||
                claim.claimId.contains(searchQuery, ignoreCase = true) ||
                claim.patientName.contains(searchQuery, ignoreCase = true) ||
                claim.liveStatusText.contains(searchQuery, ignoreCase = true) ||
                claim.relation.contains(searchQuery, ignoreCase = true) ||
                claim.hospitalName.contains(searchQuery, ignoreCase = true)
            val matchFilter = when (activeFilter) {
                ClaimFilter.ALL -> true
                ClaimFilter.ACTIVE -> !claim.stage.isTerminal
                ClaimFilter.ACTION_NEEDED -> claim.stage.needsAction
                ClaimFilter.PAID -> claim.stage == ClaimStage.PAYMENT_PROCESSED || claim.stage == ClaimStage.CFA_APPROVED
            }
            matchQuery && matchFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        Box(modifier = Modifier.trackCenter(paletteBtnCenter)) {
            OrionTopHeader(
                query = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                placeholder = "Filter saved Claim IDs…",
                canInstall = true,
                badgeCount = actionNeededCount,
                onLogoClick = { viewModel.sheetController.show(AppSheet.AddClaim) },
                onShieldClick = { viewModel.selectTab(EchsTab.SETTINGS) },
                onActionClick = {
                    if (reveal != null) {
                        reveal.run(paletteBtnCenter.value) { viewModel.cycleNextPalette() }
                    } else {
                        viewModel.cycleNextPalette()
                    }
                },
                onSettingsClick = { viewModel.selectTab(EchsTab.SETTINGS) },
                actionSymbol = AppSymbols.Palette,
                actionDescription = "Switch Multicolour Palette"
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 6.dp,
                bottom = contentPadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Original Orion Hero Claim Entry Card
            item(key = "claim_entry_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .reveal(0),
                    shape = RoundedCornerShape(28.dp),
                    color = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        RotatingPolygonWatermark(
                            polygon = MaterialShapes.Sunny,
                            color = cs.onPrimaryContainer.copy(alpha = 0.08f),
                            size = 185.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 4.dp)
                        )

                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MorphBlob(
                                    polygons = listOf(
                                        MaterialShapes.Cookie9Sided,
                                        MaterialShapes.Sunny,
                                        MaterialShapes.Clover4Leaf
                                    ),
                                    index = claims.size % 3,
                                    size = 56.dp,
                                    color = Color.White.copy(alpha = 0.95f)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.echs_logo),
                                        contentDescription = "ECHS Emblem",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Eyebrow(
                                        text = "SERVICE NO: ${profile.serviceNumber}",
                                        color = cs.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = "Track ECHS Claim ID",
                                        style = MaterialTheme.typography.headlineSmallEmphasized
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = claimIdInput,
                                onValueChange = { viewModel.updateClaimIdInput(it) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = cs.surface.copy(alpha = 0.94f),
                                    unfocusedContainerColor = cs.surface.copy(alpha = 0.86f),
                                    focusedBorderColor = cs.primary,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                label = { Text("Claim ID *") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (claimIdInput.isNotBlank()) {
                                            viewModel.addClaim(
                                                claimId = claimIdInput,
                                                patientName = noteInput,
                                                relation = "Self",
                                                category = ClaimCategory.MEDICINE,
                                                claimedAmount = "",
                                                submittedDate = "",
                                                trackNow = true
                                            )
                                            viewModel.updateClaimIdInput("")
                                            noteInput = ""
                                        }
                                    }
                                )
                            )

                            OutlinedTextField(
                                value = noteInput,
                                onValueChange = { noteInput = it.take(40) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = cs.surface.copy(alpha = 0.9f),
                                    unfocusedContainerColor = cs.surface.copy(alpha = 0.8f),
                                    focusedBorderColor = cs.primary,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                label = { Text("Patient / Note (optional)") }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExpressivePrimaryButton(
                                    text = "Save & Track",
                                    icon = AppSymbols.Search,
                                    enabled = claimIdInput.isNotBlank(),
                                    onClick = {
                                        viewModel.addClaim(
                                            claimId = claimIdInput,
                                            patientName = noteInput,
                                            relation = "Self",
                                            category = ClaimCategory.MEDICINE,
                                            claimedAmount = "",
                                            submittedDate = "",
                                            trackNow = true
                                        )
                                        viewModel.updateClaimIdInput("")
                                        noteInput = ""
                                    },
                                    modifier = Modifier.weight(1.2f)
                                )
                                ExpressiveTonalButton(
                                    text = "Save ID",
                                    icon = AppSymbols.CheckCircle,
                                    enabled = claimIdInput.isNotBlank(),
                                    onClick = {
                                        viewModel.addClaim(
                                            claimId = claimIdInput,
                                            patientName = noteInput,
                                            relation = "Self",
                                            category = ClaimCategory.MEDICINE,
                                            claimedAmount = "",
                                            submittedDate = "",
                                            trackNow = false
                                        )
                                        viewModel.updateClaimIdInput("")
                                        noteInput = ""
                                    },
                                    modifier = Modifier.weight(0.8f)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "saved_header") {
                SectionTitle(
                    title = "Saved Claims (${filteredClaims.size})",
                    subtitle = "Tap Track Live on any Claim ID — enter CAPTCHA and status updates automatically"
                )
            }

            if (claims.isNotEmpty()) {
                item(key = "filter_strip") {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClaimFilter.entries.forEach { filter ->
                            val count = remember(claims, filter) {
                                when (filter) {
                                    ClaimFilter.ALL -> claims.size
                                    ClaimFilter.ACTIVE -> claims.count { !it.stage.isTerminal }
                                    ClaimFilter.ACTION_NEEDED -> claims.count { it.stage.needsAction }
                                    ClaimFilter.PAID -> claims.count {
                                        it.stage == ClaimStage.PAYMENT_PROCESSED || it.stage == ClaimStage.CFA_APPROVED
                                    }
                                }
                            }
                            OrionChoicePill(
                                selected = activeFilter == filter,
                                label = "${filter.label} · $count",
                                icon = if (filter == ClaimFilter.ACTION_NEEDED) AppSymbols.Warning else null,
                                onClick = { viewModel.updateClaimFilter(filter) }
                            )
                        }
                    }
                }
            }

            if (filteredClaims.isEmpty()) {
                item(key = "empty_claims") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .background(cs.surfaceContainerHigh, MaterialShapes.Cookie9Sided.toShape()),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.echs_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(52.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (claims.isEmpty()) "No Claim IDs saved yet" else "No matching Claim IDs",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                        Text(
                            text = "Enter your Claim ID above (Service No ${profile.serviceNumber}) and tap Save & Track.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(filteredClaims, key = { _, c -> c.id }) { idx, claim ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ClaimTrackCard(
                            claim = claim,
                            index = idx,
                            multicolorEnabled = themeConfig.useMulticolorCards,
                            onCopyId = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("ECHS Claim ID", claim.claimId))
                                viewModel.showToast("Copied Claim ID: ${claim.claimId}")
                            },
                            onProcessUpdate = {
                                viewModel.openProcessDetail(claim)
                            },
                            onTrackLive = { viewModel.startLiveTrack(claim) },
                            onOpenDetails = {
                                viewModel.openProcessDetail(claim)
                            }
                        )
                    }
                }
            }

            item(key = "app_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ECHS v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                    Text(
                        text = "Created by Pramod Kumar Kohli (Ronnie)",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ClaimTrackCard(
    claim: EchsClaim,
    index: Int,
    multicolorEnabled: Boolean,
    onCopyId: () -> Unit,
    onProcessUpdate: () -> Unit,
    onTrackLive: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isLight = cs.isLight
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    val emerald = if (isLight) Color(0xFF059669) else Color(0xFF22C55E)
    val amber = if (isLight) Color(0xFFD97706) else Color(0xFFFB923C)
    val coral = cs.error
    val cobalt = if (isLight) Color(0xFF2563EB) else Color(0xFF60A5FA)

    val statusDotColor = when {
        !multicolorEnabled -> cs.primary
        claim.stage == ClaimStage.PAYMENT_PROCESSED -> emerald
        claim.stage == ClaimStage.CFA_APPROVED -> cobalt
        claim.stage.needsAction -> coral
        else -> amber
    }

    val segmentActiveColor = when {
        !multicolorEnabled -> cs.primary
        claim.stage == ClaimStage.PAYMENT_PROCESSED -> emerald
        claim.stage == ClaimStage.CFA_APPROVED -> cobalt
        claim.stage.needsAction -> coral
        else -> amber
    }

    val (catBg, catFg) = if (multicolorEnabled) {
        tonalPair(Color(claim.category.accentHex))
    } else {
        cs.secondaryContainer to cs.onSecondaryContainer
    }

    val rowShape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .reveal(index)
            .springClick(shape = rowShape, onClick = onOpenDetails)
            .animateContentSize(),
        shape = rowShape,
        color = cs.surfaceContainer,
        border = if (multicolorEnabled) BorderStroke(1.dp, statusDotColor.copy(alpha = 0.24f)) else null
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row: Cookie9Sided badge + Name/ID + Glowing Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(catBg, MaterialShapes.Cookie9Sided.toShape()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = claim.claimId.takeLast(3),
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        fontWeight = FontWeight.Bold,
                        color = catFg
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = claim.patientName.ifBlank { "Claim #${claim.claimId}" },
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = listOfNotNull(
                        claim.relation.takeIf { it.isNotBlank() },
                        claim.category.label,
                        claim.submittedDate.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = statusDotColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusDotColor.copy(alpha = 0.42f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = claim.stage.shortLabel,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = statusDotColor
                        )
                    }
                }
            }

            // Status headline + 5-segment progress bar
            Text(
                text = buildString {
                    append(claim.liveStatusText)
                    if (claim.settledDate.isNotBlank() && !claim.liveStatusText.contains(claim.settledDate)) {
                        append(" (${claim.settledDate})")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (multicolorEnabled) {
                    if (claim.stage.needsAction) coral else amber
                } else {
                    cs.primary
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val filledCount = claim.stage.filledSegments
                for (seg in 0 until 5) {
                    val active = seg < filledCount
                    val segColor by animateColorAsState(
                        targetValue = if (active) segmentActiveColor else cs.surfaceContainerHighest,
                        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        label = "seg_$seg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(segColor)
                    )
                }
            }

            // Claim ID + Copy button | Claimed / Approved ₹
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Claim ID: ${claim.claimId}",
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = onCopyId,
                        modifier = Modifier.size(30.dp)
                    ) {
                        SymbolIcon(
                            symbol = AppSymbols.ApkDocument,
                            contentDescription = "Copy Claim ID",
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (claim.claimedAmountDisplay.isNotBlank()) {
                        Text(
                            text = claim.claimedAmountDisplay,
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    if (claim.approvedAmountDisplay.isNotBlank()) {
                        Text(
                            text = "Approved ${claim.approvedAmountDisplay}",
                            style = MaterialTheme.typography.labelSmall,
                            color = emerald,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            Text(
                text = if (claim.lastCheckedMs > 0L) {
                    "Service ${claim.serviceNumber} · Checked ${dateFmt.format(Date(claim.lastCheckedMs))}"
                } else {
                    "Service ${claim.serviceNumber} · Tap Track Live to check UTIITSL status"
                },
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Bottom action buttons: Process & Update | Track Live
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onProcessUpdate,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = ButtonDefaults.SmallContentPadding,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Process & Update", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    onClick = onTrackLive,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = ButtonDefaults.SmallContentPadding,
                    modifier = Modifier.weight(1f)
                ) {
                    SymbolIcon(
                        symbol = AppSymbols.Search,
                        contentDescription = null,
                        selected = true,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Track Live", maxLines = 1)
                }
            }
        }
    }
}

package com.echs.tracker.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echs.tracker.data.EchsPortalClient
import com.echs.tracker.model.ClaimStage
import com.echs.tracker.model.EchsClaim
import com.echs.tracker.ui.components.AppSheet
import com.echs.tracker.ui.components.AppSymbols
import com.echs.tracker.ui.components.SymbolIcon
import com.echs.tracker.ui.components.reveal
import com.echs.tracker.ui.components.springClick
import com.echs.tracker.ui.theme.isLight
import com.echs.tracker.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ProcessStepSpec(
    val number: Int,
    val stage: ClaimStage,
    val title: String,
    val description: String
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ClaimProcessScreen(
    claim: EchsClaim,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val cs = MaterialTheme.colorScheme
    val isLight = cs.isLight
    val emerald = if (isLight) Color(0xFF059669) else Color(0xFF22C55E)
    val amber = if (isLight) Color(0xFFD97706) else Color(0xFFFB923C)
    val coral = cs.error
    val cobalt = if (isLight) Color(0xFF2563EB) else Color(0xFF60A5FA)

    val statusColor = when {
        claim.stage == ClaimStage.PAYMENT_PROCESSED -> emerald
        claim.stage == ClaimStage.CFA_APPROVED -> cobalt
        claim.stage.needsAction -> coral
        else -> amber
    }

    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    val processSteps = remember {
        listOf(
            ProcessStepSpec(
                number = 1,
                stage = ClaimStage.SUBMITTED,
                title = "Submitted at Polyclinic",
                description = "Prescriptions, Non-Availability Certificate (NAC) & pharmacy bills submitted."
            ),
            ProcessStepSpec(
                number = 2,
                stage = ClaimStage.POLYCLINIC_VERIFIED,
                title = "Pending OIC Polyclinic",
                description = "Parent ECHS Polyclinic verifies documents and forwards claim online."
            ),
            ProcessStepSpec(
                number = 3,
                stage = ClaimStage.BPA_SCRUTINY,
                title = "Under UTIITSL BPA Scrutiny",
                description = "UTIITSL Bill Processing Agency audits bills and ECHS admissible rates."
            ),
            ProcessStepSpec(
                number = 4,
                stage = ClaimStage.NMI_QUERY,
                title = "Query / Clarification Raised",
                description = "Action needed: Polyclinic or BPA requested clarification or missing papers."
            ),
            ProcessStepSpec(
                number = 5,
                stage = ClaimStage.CFA_APPROVED,
                title = "Approved for Payment",
                description = "Admissible reimbursement sanctioned and sent to Accounts / PFMS."
            ),
            ProcessStepSpec(
                number = 6,
                stage = ClaimStage.PAYMENT_PROCESSED,
                title = "Settled / Paid to Bank",
                description = "Reimbursement amount credited directly to the linked bank account."
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.surface)
            .statusBarsPadding()
    ) {
        // Top App Bar: <- Claim <ID>  | Edit | Delete
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                SymbolIcon(
                    symbol = AppSymbols.ChevronRight,
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = 180f }
                )
            }
            Text(
                text = "Claim ${claim.claimId}",
                style = MaterialTheme.typography.titleLargeEmphasized,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = { viewModel.sheetController.show(AppSheet.ProcessUpdateClaim(claim)) }) {
                SymbolIcon(symbol = AppSymbols.Tune, contentDescription = "Edit Claim")
            }
            IconButton(
                onClick = {
                    viewModel.deleteClaim(claim)
                    onBack()
                }
            ) {
                SymbolIcon(symbol = AppSymbols.Delete, contentDescription = "Delete Claim")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Overview & Actions
            item(key = "overview_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .reveal(0),
                    shape = RoundedCornerShape(22.dp),
                    color = cs.surfaceContainer,
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = claim.patientName.ifBlank { "Claim #${claim.claimId}" },
                                    style = MaterialTheme.typography.titleLargeEmphasized,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${claim.relation} · Service No: ${claim.serviceNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = statusColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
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
                                            .background(statusColor)
                                    )
                                    Text(
                                        text = claim.stage.shortLabel,
                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                        color = statusColor
                                    )
                                }
                            }
                        }

                        // Portal Status Inner Box
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainerHigh
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Portal Status: ${EchsPortalClient.decodeHtmlEntities(claim.liveStatusText)}",
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = cs.onSurface
                                )
                                if (claim.hospitalName.isNotBlank() && claim.hospitalName != "UTIITSL BPA Tracked") {
                                    Text(
                                        text = "Hospital: ${claim.hospitalName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                if (claim.settledDate.isNotBlank()) {
                                    Text(
                                        text = "Last Processed On: ${claim.settledDate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Claimed vs Approved ₹ Row (spaced 2-col layout so figures never collide)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Claimed Amount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = EchsPortalClient.decodeHtmlEntities(claim.claimedAmountDisplay.ifBlank { "—" }),
                                    style = MaterialTheme.typography.titleLargeEmphasized,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Approved / Paid",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = EchsPortalClient.decodeHtmlEntities(claim.approvedAmountDisplay.ifBlank { "—" }),
                                    style = MaterialTheme.typography.titleLargeEmphasized,
                                    fontWeight = FontWeight.Bold,
                                    color = emerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            val subInfo = listOfNotNull(
                                claim.category.label,
                                claim.submittedDate.takeIf { it.isNotBlank() }?.let { "Submitted $it" }
                            ).joinToString(" · ")
                            if (subInfo.isNotBlank()) {
                                Text(
                                    text = subInfo,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Polyclinic / Hospital: ${
                                    claim.polyclinicName.ifBlank {
                                        claim.hospitalName.takeUnless { it.isBlank() || it == "UTIITSL BPA Tracked" }
                                            ?: "ECHS Polyclinic"
                                    }
                                }",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = if (claim.lastCheckedMs > 0L) {
                                    "Last portal check: ${dateFmt.format(Date(claim.lastCheckedMs))}"
                                } else {
                                    "Not checked live yet — tap Track Live"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = amber
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.sheetController.show(AppSheet.QuickStagePicker(claim)) },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.6f))
                            ) {
                                SymbolIcon(
                                    symbol = AppSymbols.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Update Stage", maxLines = 1)
                            }
                            Button(
                                onClick = { viewModel.startLiveTrack(claim) },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = amber,
                                    contentColor = Color(0xFF1A1105)
                                )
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

            // Card 2: Captured Portal Snapshot
            item(key = "portal_snapshot") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .reveal(1),
                    shape = RoundedCornerShape(22.dp),
                    color = cs.surfaceContainer,
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Captured Portal Snapshot",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                        Text(
                            text = claim.liveDetailsSummary.ifBlank {
                                "Status: ${claim.liveStatusText} · Service No: ${claim.serviceNumber} · Claim ID: ${claim.claimId}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }

            // Card 3: ECHS Claim Process Stages (6-Step Checklist)
            item(key = "process_stages") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .reveal(2),
                    shape = RoundedCornerShape(22.dp),
                    color = cs.surfaceContainer,
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "ECHS Claim Process Stages",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )

                        processSteps.forEach { step ->
                            val isQueryStep = step.stage == ClaimStage.NMI_QUERY
                            val isQueryActive = isQueryStep && (
                                claim.stage == ClaimStage.NMI_QUERY ||
                                    claim.history.any { it.stage == ClaimStage.NMI_QUERY }
                                )
                            val isCompleted = if (isQueryStep) {
                                false
                            } else {
                                claim.stage != ClaimStage.REJECTED &&
                                    claim.stage.stepIndex >= step.stage.stepIndex
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .springClick(shape = RoundedCornerShape(14.dp)) {
                                        viewModel.sheetController.show(AppSheet.QuickStagePicker(claim, step.stage))
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                when {
                                    isQueryActive -> {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(coral),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            SymbolIcon(
                                                symbol = AppSymbols.Warning,
                                                contentDescription = null,
                                                selected = true,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    isCompleted -> {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(emerald),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(modifier = Modifier.size(14.dp)) {
                                                val path = Path().apply {
                                                    moveTo(size.width * 0.16f, size.height * 0.52f)
                                                    lineTo(size.width * 0.42f, size.height * 0.78f)
                                                    lineTo(size.width * 0.86f, size.height * 0.24f)
                                                }
                                                drawPath(
                                                    path = path,
                                                    color = Color.White,
                                                    style = Stroke(
                                                        width = 2.4.dp.toPx(),
                                                        cap = StrokeCap.Round,
                                                        join = StrokeJoin.Round
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(cs.surfaceContainerHighest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${step.number}",
                                                style = MaterialTheme.typography.labelMediumEmphasized,
                                                color = cs.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleSmallEmphasized,
                                        color = if (isCompleted || isQueryActive) cs.onSurface else cs.onSurfaceVariant
                                    )
                                    Text(
                                        text = step.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: Update History
            if (claim.history.isNotEmpty()) {
                item(key = "history_header") {
                    Text(
                        text = "Update History",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )
                }

                items(count = claim.history.size, key = { idx -> "hist_${claim.history[idx].id}" }) { idx ->
                    val ev = claim.history[idx]
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = cs.surfaceContainer,
                        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = ev.stage.label,
                                    style = MaterialTheme.typography.titleSmallEmphasized
                                )
                                Text(
                                    text = ev.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Text(
                                text = dateFmt.format(Date(ev.timestampMs)),
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

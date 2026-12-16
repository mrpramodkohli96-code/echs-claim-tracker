package com.echs.tracker.model

enum class ClaimStage(
    val label: String,
    val shortLabel: String,
    val stepIndex: Int,
    val filledSegments: Int,
    val isTerminal: Boolean,
    val needsAction: Boolean
) {
    SUBMITTED("Submitted · Queued for Polyclinic", "Submitted", 0, 1, false, false),
    POLYCLINIC_VERIFIED("Polyclinic Verified · Forwarded to BPA", "Polyclinic", 1, 2, false, false),
    BPA_SCRUTINY("UTIITSL BPA Scrutiny In Progress", "BPA Review", 2, 3, false, false),
    NMI_QUERY("Need More Info (NMI) · Action Required", "NMI Query", 2, 3, false, true),
    CFA_APPROVED("CFA Approved · Payment Processing", "Approved", 3, 4, false, false),
    PAYMENT_PROCESSED("Claim Settled · Process Complete", "Paid", 4, 5, true, false),
    REJECTED("Rejected / Returned", "Rejected", 4, 5, true, true)
}

enum class ClaimCategory(val label: String, val accentHex: Long) {
    MEDICINE("Medicine", 0xFFF59E0BL),
    HOSPITALIZATION("Hospitalization", 0xFF3B82F6L),
    DIAGNOSTIC("Diagnostics", 0xFFA855F7L),
    REIMBURSEMENT("Medical Claim", 0xFF10B981L)
}

data class ClaimTimelineEvent(
    val id: String,
    val stage: ClaimStage,
    val note: String,
    val timestampMs: Long
)

data class EchsClaim(
    val id: String,
    val claimId: String,
    val serviceNumber: String,
    val label: String = "",
    val patientName: String = "",
    val relation: String = "Self",
    val polyclinicName: String = "",
    val hospitalName: String = "",
    val category: ClaimCategory = ClaimCategory.MEDICINE,
    val stage: ClaimStage = ClaimStage.SUBMITTED,
    val liveStatusText: String = "Queued · Tap Track Live to fetch status",
    val liveDetailsSummary: String = "",
    val submittedDate: String = "",
    val settledDate: String = "",
    val claimedAmountDisplay: String = "",
    val approvedAmountDisplay: String = "",
    val lastCheckedMs: Long = 0L,
    val history: List<ClaimTimelineEvent> = emptyList()
)

data class BeneficiaryProfile(
    val serviceNumber: String = DEFAULT_SERVICE_NUMBER
) {
    companion object {
        const val DEFAULT_SERVICE_NUMBER = "2477015"
    }
}

enum class ClaimFilter(val label: String) {
    ALL("All"),
    ACTIVE("In Progress"),
    ACTION_NEEDED("Query / NMI"),
    PAID("Paid / Settled")
}

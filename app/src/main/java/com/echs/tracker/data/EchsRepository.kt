package com.echs.tracker.data

import android.content.Context
import androidx.core.content.edit
import com.echs.tracker.model.BeneficiaryProfile
import com.echs.tracker.model.ClaimCategory
import com.echs.tracker.model.ClaimStage
import com.echs.tracker.model.ClaimTimelineEvent
import com.echs.tracker.model.EchsClaim
import com.echs.tracker.ui.theme.CuratedPalettes
import com.echs.tracker.ui.theme.SurfaceMode
import com.echs.tracker.ui.theme.ThemeConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class EchsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("echs_tracker_prefs", Context.MODE_PRIVATE)

    private val _themeConfig = MutableStateFlow(loadThemeConfig())
    val themeConfig: StateFlow<ThemeConfig> = _themeConfig.asStateFlow()

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<BeneficiaryProfile> = _profile.asStateFlow()

    private val _claims = MutableStateFlow(loadClaims())
    val claims: StateFlow<List<EchsClaim>> = _claims.asStateFlow()

    fun setSurfaceMode(mode: SurfaceMode) {
        prefs.edit { putString(KEY_SURFACE_MODE, mode.name) }
        _themeConfig.update { it.copy(surfaceMode = mode) }
    }

    fun setPalette(paletteId: String) {
        prefs.edit { putString(KEY_PALETTE_ID, paletteId) }
        _themeConfig.update { it.copy(paletteId = paletteId) }
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_DYNAMIC_COLOR, enabled) }
        _themeConfig.update { it.copy(useDynamicColor = enabled) }
    }

    fun setUseShortNavBar(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SHORT_NAV, enabled) }
        _themeConfig.update { it.copy(useShortNavBar = enabled) }
    }

    fun setUseMulticolorCards(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_MULTICOLOR_CARDS, enabled) }
        _themeConfig.update { it.copy(useMulticolorCards = enabled) }
    }

    fun saveServiceNumber(serviceNo: String) {
        val clean = serviceNo.trim().uppercase().ifBlank { BeneficiaryProfile.DEFAULT_SERVICE_NUMBER }
        prefs.edit { putString(KEY_PROF_SERVICE, clean) }
        _profile.value = BeneficiaryProfile(serviceNumber = clean)
    }

    fun addOrGetClaim(
        claimId: String,
        serviceNumber: String,
        patientName: String = "",
        relation: String = "Self",
        category: ClaimCategory = ClaimCategory.MEDICINE,
        claimedAmount: String = "",
        submittedDate: String = ""
    ): EchsClaim {
        val cleanId = claimId.trim()
        val cleanService = serviceNumber.trim().uppercase().ifBlank { BeneficiaryProfile.DEFAULT_SERVICE_NUMBER }
        val existing = _claims.value.firstOrNull { it.claimId.equals(cleanId, ignoreCase = true) }
        val today = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())
        if (existing != null) {
            return existing
        }
        val now = System.currentTimeMillis()
        val formattedAmt = normalizeAmountInput(claimedAmount)
        val item = EchsClaim(
            id = UUID.randomUUID().toString(),
            claimId = cleanId,
            serviceNumber = cleanService,
            label = patientName.trim(),
            patientName = patientName.trim(),
            relation = relation.ifBlank { "Self" },
            category = category,
            stage = ClaimStage.SUBMITTED,
            liveStatusText = "Saved · Tap Track Live to check UTIITSL status",
            submittedDate = submittedDate.trim().ifBlank { today },
            claimedAmountDisplay = formattedAmt,
            history = listOf(
                ClaimTimelineEvent(
                    id = UUID.randomUUID().toString(),
                    stage = ClaimStage.SUBMITTED,
                    note = "Saved Claim #$cleanId for Service No $cleanService",
                    timestampMs = now
                )
            )
        )
        upsertClaim(item)
        return item
    }

    fun updateClaimManual(
        claimId: String,
        patientName: String,
        relation: String,
        category: ClaimCategory,
        stage: ClaimStage,
        statusNote: String,
        claimedAmount: String,
        approvedAmount: String,
        submittedDate: String,
        settledDate: String
    ): EchsClaim? {
        val existing = _claims.value.firstOrNull { it.id == claimId || it.claimId == claimId } ?: return null
        val now = System.currentTimeMillis()
        val noteClean = statusNote.trim().ifBlank { stage.label }
        val updated = existing.copy(
            patientName = patientName.trim(),
            label = patientName.trim(),
            relation = relation.ifBlank { "Self" },
            category = category,
            stage = stage,
            liveStatusText = noteClean,
            claimedAmountDisplay = normalizeAmountInput(claimedAmount),
            approvedAmountDisplay = normalizeAmountInput(approvedAmount),
            submittedDate = submittedDate.trim(),
            settledDate = settledDate.trim(),
            lastCheckedMs = if (existing.lastCheckedMs == 0L) now else existing.lastCheckedMs,
            history = if (existing.stage != stage || noteClean != existing.liveStatusText) {
                listOf(
                    ClaimTimelineEvent(
                        id = UUID.randomUUID().toString(),
                        stage = stage,
                        note = noteClean,
                        timestampMs = now
                    )
                ) + existing.history.take(19)
            } else {
                existing.history
            }
        )
        upsertClaim(updated)
        return updated
    }

    fun applyLiveLookupResult(claimId: String, result: LiveClaimLookupResult): EchsClaim {
        val now = System.currentTimeMillis()
        val current = _claims.value.toMutableList()
        val idx = current.indexOfFirst { it.claimId.equals(claimId.trim(), ignoreCase = true) }
        val existing = if (idx >= 0) current[idx] else addOrGetClaim(claimId, result.serviceNo)

        val detailsBlock = if (result.fields.isNotEmpty()) {
            result.fields.entries.joinToString("\n") { "${it.key}: ${it.value}" }
        } else {
            result.summaryLines.joinToString("\n")
        }

        val statusHeadline = buildString {
            append(result.stageLabel)
            result.remarks?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
        }

        val updated = existing.copy(
            claimId = result.claimId.ifBlank { existing.claimId },
            serviceNumber = result.serviceNo.ifBlank { existing.serviceNumber },
            patientName = result.patientName?.takeIf { it.isNotBlank() } ?: existing.patientName,
            polyclinicName = result.polyclinic?.takeIf { it.isNotBlank() } ?: existing.polyclinicName,
            hospitalName = result.hospital?.takeIf { it.isNotBlank() && it != "UTIITSL BPA Tracked" }
                ?: existing.hospitalName.takeUnless { it == "UTIITSL BPA Tracked" }.orEmpty(),
            category = result.categoryHint ?: existing.category,
            stage = result.mappedStage,
            liveStatusText = statusHeadline,
            liveDetailsSummary = detailsBlock,
            submittedDate = result.submittedDate?.takeIf { it.isNotBlank() } ?: existing.submittedDate,
            settledDate = result.processedDate?.takeIf { it.isNotBlank() } ?: existing.settledDate,
            claimedAmountDisplay = result.claimedAmount?.let(::normalizeAmountInput)?.ifBlank { existing.claimedAmountDisplay }
                ?: existing.claimedAmountDisplay,
            approvedAmountDisplay = result.approvedAmount?.let(::normalizeAmountInput)?.ifBlank { existing.approvedAmountDisplay }
                ?: existing.approvedAmountDisplay,
            lastCheckedMs = now,
            history = listOf(
                ClaimTimelineEvent(
                    id = UUID.randomUUID().toString(),
                    stage = result.mappedStage,
                    note = statusHeadline,
                    timestampMs = now
                )
            ) + existing.history.take(19)
        )
        upsertClaim(updated)
        return updated
    }

    fun upsertClaim(claim: EchsClaim) {
        val current = _claims.value.toMutableList()
        val idx = current.indexOfFirst {
            it.id == claim.id || it.claimId.equals(claim.claimId, ignoreCase = true)
        }
        if (idx >= 0) {
            current[idx] = claim
        } else {
            current.add(0, claim)
        }
        persistClaims(current)
    }

    fun deleteClaim(id: String) {
        persistClaims(_claims.value.filterNot { it.id == id })
    }

    fun clearAllClaims() {
        persistClaims(emptyList())
    }

    fun exportClaimsJson(): String = serializeClaims(_claims.value).toString(2)

    internal fun normalizeAmountInput(raw: String): String {
        val decoded = EchsPortalClient.decodeHtmlEntities(raw).trim()
        if (decoded.isBlank()) return ""
        val numericPart = decoded
            .replace("₹", "")
            .replace("Rs.", "", ignoreCase = true)
            .replace("Rs", "", ignoreCase = true)
            .replace(",", "")
            .trim()
        val match = Regex("""(\d+)(?:\.(\d+))?""").find(numericPart) ?: return decoded
        val whole = match.groupValues[1].toLongOrNull() ?: return decoded
        val frac = match.groupValues[2].trimEnd('0')
        val wholeFormatted = formatInr(whole)
        return if (frac.isNotEmpty()) "$wholeFormatted.$frac" else wholeFormatted
    }

    private fun persistClaims(list: List<EchsClaim>) {
        prefs.edit { putString(KEY_CLAIMS_JSON, serializeClaims(list).toString()) }
        _claims.value = list
    }

    private fun loadThemeConfig(): ThemeConfig {
        val mode = prefs.getString(KEY_SURFACE_MODE, SurfaceMode.DARK.name)
            ?.let { runCatching { SurfaceMode.valueOf(it) }.getOrNull() }
            ?: SurfaceMode.DARK
        val palette = prefs.getString(KEY_PALETTE_ID, CuratedPalettes.DefaultPaletteId)
            ?: CuratedPalettes.DefaultPaletteId
        val dynamic = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        val shortNav = prefs.getBoolean(KEY_SHORT_NAV, false)
        val multicolor = prefs.getBoolean(KEY_MULTICOLOR_CARDS, true)
        return ThemeConfig(mode, palette, dynamic, shortNav, multicolor)
    }

    private fun loadProfile(): BeneficiaryProfile {
        val stored = prefs.getString(KEY_PROF_SERVICE, "")?.trim().orEmpty()
        val serviceNo = stored.ifBlank { BeneficiaryProfile.DEFAULT_SERVICE_NUMBER }
        if (stored.isBlank()) {
            prefs.edit { putString(KEY_PROF_SERVICE, serviceNo) }
        }
        return BeneficiaryProfile(serviceNumber = serviceNo)
    }

    private fun loadClaims(): List<EchsClaim> {
        val raw = prefs.getString(KEY_CLAIMS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val parsed = parseClaim(arr.getJSONObject(i))
                    if (!parsed.id.startsWith("sample-")) {
                        add(parsed)
                    }
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun serializeClaims(list: List<EchsClaim>): JSONArray = JSONArray().apply {
        list.forEach { c ->
            put(
                JSONObject().apply {
                    put("id", c.id)
                    put("claimId", c.claimId)
                    put("serviceNumber", c.serviceNumber)
                    put("label", c.label)
                    put("patientName", c.patientName)
                    put("relation", c.relation)
                    put("polyclinicName", c.polyclinicName)
                    put("hospitalName", c.hospitalName)
                    put("category", c.category.name)
                    put("stage", c.stage.name)
                    put("liveStatusText", c.liveStatusText)
                    put("liveDetailsSummary", c.liveDetailsSummary)
                    put("submittedDate", c.submittedDate)
                    put("settledDate", c.settledDate)
                    put("claimedAmountDisplay", c.claimedAmountDisplay)
                    put("approvedAmountDisplay", c.approvedAmountDisplay)
                    put("lastCheckedMs", c.lastCheckedMs)
                    put(
                        "history",
                        JSONArray().apply {
                            c.history.forEach { ev ->
                                put(
                                    JSONObject().apply {
                                        put("id", ev.id)
                                        put("stage", ev.stage.name)
                                        put("note", ev.note)
                                        put("timestampMs", ev.timestampMs)
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
    }

    private fun parseClaim(obj: JSONObject): EchsClaim {
        val histArr = obj.optJSONArray("history") ?: JSONArray()
        val events = buildList {
            for (i in 0 until histArr.length()) {
                val h = histArr.getJSONObject(i)
                add(
                    ClaimTimelineEvent(
                        id = h.optString("id", UUID.randomUUID().toString()),
                        stage = runCatching { ClaimStage.valueOf(h.optString("stage")) }.getOrDefault(ClaimStage.SUBMITTED),
                        note = h.optString("note", ""),
                        timestampMs = h.optLong("timestampMs", System.currentTimeMillis())
                    )
                )
            }
        }
        val rawSummary = EchsPortalClient.decodeHtmlEntities(obj.optString("liveDetailsSummary", ""))
        val cleanedSummary = rawSummary.lines()
            .filterNot { Regex("""^\d+:\s*Nil$""", RegexOption.IGNORE_CASE).matches(it.trim()) }
            .joinToString("\n")
        val rawClaimed = obj.optString("claimedAmountDisplay", "")
        val rawApproved = obj.optString("approvedAmountDisplay", "")
        val parsedHospital = obj.optString("hospitalName", "").let {
            if (it == "UTIITSL BPA Tracked") "" else it
        }
        val parsedSettled = obj.optString("settledDate", "").ifBlank {
            Regex("""Last Processed On:\s*([^\n]+)""", RegexOption.IGNORE_CASE)
                .find(cleanedSummary)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        }
        return EchsClaim(
            id = obj.optString("id", UUID.randomUUID().toString()),
            claimId = obj.optString("claimId", ""),
            serviceNumber = obj.optString("serviceNumber", BeneficiaryProfile.DEFAULT_SERVICE_NUMBER),
            label = obj.optString("label", ""),
            patientName = obj.optString("patientName", ""),
            relation = obj.optString("relation", "Self"),
            polyclinicName = obj.optString("polyclinicName", ""),
            hospitalName = parsedHospital,
            category = runCatching { ClaimCategory.valueOf(obj.optString("category")) }.getOrDefault(ClaimCategory.MEDICINE),
            stage = runCatching { ClaimStage.valueOf(obj.optString("stage")) }.getOrDefault(ClaimStage.SUBMITTED),
            liveStatusText = EchsPortalClient.decodeHtmlEntities(obj.optString("liveStatusText", "Tap Track Live to fetch status")),
            liveDetailsSummary = cleanedSummary,
            submittedDate = obj.optString("submittedDate", ""),
            settledDate = parsedSettled,
            claimedAmountDisplay = if (rawClaimed.isBlank()) "" else normalizeAmountInput(rawClaimed),
            approvedAmountDisplay = if (rawApproved.isBlank()) "" else normalizeAmountInput(rawApproved),
            lastCheckedMs = obj.optLong("lastCheckedMs", 0L),
            history = events
        )
    }

    companion object {
        private const val KEY_SURFACE_MODE = "surface_mode"
        private const val KEY_PALETTE_ID = "palette_id"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_SHORT_NAV = "short_nav"
        private const val KEY_MULTICOLOR_CARDS = "multicolor_cards"
        private const val KEY_PROF_SERVICE = "prof_service"
        private const val KEY_CLAIMS_JSON = "claims_json"

        fun formatInr(amount: Long): String {
            val negative = amount < 0
            val digits = kotlin.math.abs(amount).toString()
            val formatted = if (digits.length <= 3) {
                digits
            } else {
                val lastThree = digits.takeLast(3)
                val head = digits.dropLast(3)
                val pairs = head.reversed().chunked(2).joinToString(",").reversed()
                "$pairs,$lastThree"
            }
            return if (negative) "-₹$formatted" else "₹$formatted"
        }
    }
}

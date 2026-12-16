package com.echs.tracker.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.echs.tracker.model.ClaimCategory
import com.echs.tracker.model.ClaimStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CaptchaSession(
    val formActionUrl: String,
    val cookies: Map<String, String>,
    val captchaBitmap: Bitmap
)

data class LiveClaimLookupResult(
    val claimId: String,
    val serviceNo: String,
    val stageLabel: String,
    val mappedStage: ClaimStage,
    val patientName: String?,
    val polyclinic: String?,
    val hospital: String?,
    val claimedAmount: String?,
    val approvedAmount: String?,
    val remarks: String?,
    val processedDate: String?,
    val submittedDate: String?,
    val categoryHint: ClaimCategory?,
    val fields: Map<String, String>,
    val summaryLines: List<String>
)

class EchsPortalClient {

    suspend fun startSessionAndLoadCaptcha(): Result<CaptchaSession> = withContext(Dispatchers.IO) {
        runCatching {
            val cookieJar = linkedMapOf<String, String>()
            val guestHtml = httpGetText(GUEST_LOGIN_URL, cookieJar)
            val actionPath = extractFormAction(guestHtml) ?: "/ECHS/guest.do"
            val actionUrl = if (actionPath.startsWith("http")) {
                actionPath
            } else if (actionPath.startsWith("/")) {
                "$BASE_ORIGIN$actionPath"
            } else {
                "$BASE_PORTAL$actionPath"
            }

            val captchaUrl = "${BASE_PORTAL}servlet/CaptchaServlet?type=c&Date=${System.currentTimeMillis()}"
            val imgBytes = httpGetBytes(captchaUrl, cookieJar, referer = GUEST_LOGIN_URL)
            val bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.size)
                ?: error("Could not decode CAPTCHA image from UTIITSL.")

            CaptchaSession(
                formActionUrl = actionUrl,
                cookies = cookieJar.toMap(),
                captchaBitmap = bmp
            )
        }
    }

    suspend fun refreshCaptcha(session: CaptchaSession): Result<CaptchaSession> = withContext(Dispatchers.IO) {
        runCatching {
            val cookieJar = session.cookies.toMutableMap()
            val captchaUrl = "${BASE_PORTAL}servlet/CaptchaServlet?type=c&Date=${System.currentTimeMillis()}"
            val imgBytes = httpGetBytes(captchaUrl, cookieJar, referer = GUEST_LOGIN_URL)
            val bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.size)
                ?: error("Failed to refresh CAPTCHA image.")
            session.copy(
                cookies = cookieJar.toMap(),
                captchaBitmap = bmp
            )
        }
    }

    suspend fun submitClaimStatusQuery(
        session: CaptchaSession,
        serviceNo: String,
        claimId: String,
        userEnteredCaptcha: String
    ): Result<LiveClaimLookupResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanService = serviceNo.trim().uppercase()
            val cleanClaim = claimId.trim()
            val cleanCaptcha = userEnteredCaptcha.trim()
            require(cleanService.isNotEmpty()) { "Service Number is required." }
            require(cleanClaim.isNotEmpty()) { "Claim ID is required." }
            require(cleanCaptcha.isNotEmpty()) { "Please enter the CAPTCHA text shown." }

            val cookieJar = session.cookies.toMutableMap()
            val body = listOf(
                "inouttime" to "",
                "actionType" to "getBeneficiaryClaim",
                "serviceNo" to cleanService,
                "criteria" to "C",
                "claimId" to cleanClaim,
                "cardType" to "N",
                "cghsID" to "",
                "txtCaptcha" to cleanCaptcha
            ).joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }

            val html = httpPostForm(
                urlStr = session.formActionUrl,
                formBody = body,
                cookieJar = cookieJar,
                referer = GUEST_LOGIN_URL
            )
            parseClaimResponseHtml(html, cleanClaim, cleanService)
        }
    }

    private fun httpGetText(urlStr: String, cookieJar: MutableMap<String, String>): String {
        return httpGetBytes(urlStr, cookieJar).toString(Charsets.UTF_8)
    }

    private fun httpGetBytes(
        urlStr: String,
        cookieJar: MutableMap<String, String>,
        referer: String? = null
    ): ByteArray {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
            referer?.let { setRequestProperty("Referer", it) }
            if (cookieJar.isNotEmpty()) {
                setRequestProperty("Cookie", formatCookies(cookieJar))
            }
        }
        return try {
            collectCookies(conn, cookieJar)
            val code = conn.responseCode
            val stream = if (code in 200..399) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val out = ByteArrayOutputStream()
            stream.use { input -> input.copyTo(out) }
            if (code >= 400) {
                error("UTIITSL portal returned HTTP $code")
            }
            out.toByteArray()
        } finally {
            conn.disconnect()
        }
    }

    private fun httpPostForm(
        urlStr: String,
        formBody: String,
        cookieJar: MutableMap<String, String>,
        referer: String
    ): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 25_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Origin", BASE_ORIGIN)
            setRequestProperty("Referer", referer)
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            if (cookieJar.isNotEmpty()) {
                setRequestProperty("Cookie", formatCookies(cookieJar))
            }
        }
        return try {
            val payload = formBody.toByteArray(Charsets.UTF_8)
            conn.setFixedLengthStreamingMode(payload.size)
            conn.outputStream.use { it.write(payload) }
            collectCookies(conn, cookieJar)
            val code = conn.responseCode
            val stream = if (code in 200..399) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (code >= 400) {
                error("UTIITSL portal returned HTTP $code")
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun collectCookies(conn: HttpURLConnection, cookieJar: MutableMap<String, String>) {
        conn.headerFields?.forEach { (key, values) ->
            if (key != null && key.equals("Set-Cookie", ignoreCase = true)) {
                values.orEmpty().forEach { raw ->
                    val pair = raw.substringBefore(';').trim()
                    val eqIdx = pair.indexOf('=')
                    if (eqIdx > 0) {
                        cookieJar[pair.substring(0, eqIdx).trim()] = pair.substring(eqIdx + 1).trim()
                    }
                }
            }
        }
    }

    private fun formatCookies(cookieJar: Map<String, String>): String =
        cookieJar.entries.joinToString("; ") { "${it.key}=${it.value}" }

    private fun extractFormAction(html: String): String? {
        val formRegex = Regex(
            """<form[^>]*name\s*=\s*["']ClaimIntimation["'][^>]*action\s*=\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        return formRegex.find(html)?.groupValues?.getOrNull(1)
            ?: Regex("""<form[^>]*action\s*=\s*["']([^"']*guest\.do[^"']*)["']""", RegexOption.IGNORE_CASE)
                .find(html)?.groupValues?.getOrNull(1)
    }

    companion object {
        private const val BASE_ORIGIN = "https://echsbpa.utiitsl.com"
        private const val BASE_PORTAL = "https://echsbpa.utiitsl.com/ECHS/"
        private const val GUEST_LOGIN_URL = "https://echsbpa.utiitsl.com/ECHS/GuestLogin.jsp"
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

        internal fun decodeHtmlEntities(text: String): String {
            var decoded = text
                .replace("&nbsp;", " ", ignoreCase = true)
                .replace("&amp;", "&", ignoreCase = true)
                .replace("&lt;", "<", ignoreCase = true)
                .replace("&gt;", ">", ignoreCase = true)
                .replace("&quot;", "\"", ignoreCase = true)
                .replace("&#39;", "'")
                .replace("&apos;", "'", ignoreCase = true)
                .replace("&rsquo;", "'", ignoreCase = true)
                .replace("&lsquo;", "'", ignoreCase = true)
                .replace("&ndash;", "–", ignoreCase = true)
                .replace("&mdash;", "—", ignoreCase = true)
                .replace('\u00A0', ' ')

            decoded = Regex("""&#(\d+);""").replace(decoded) { match ->
                val code = match.groupValues[1].toIntOrNull()
                if (code != null && code in 1..0x10FFFF) {
                    String(Character.toChars(code))
                } else {
                    match.value
                }
            }
            decoded = Regex("""&#x([0-9a-fA-F]+);""").replace(decoded) { match ->
                val code = match.groupValues[1].toIntOrNull(16)
                if (code != null && code in 1..0x10FFFF) {
                    String(Character.toChars(code))
                } else {
                    match.value
                }
            }
            return decoded
        }

        internal fun parseClaimResponseHtml(
            html: String,
            claimId: String,
            serviceNo: String
        ): LiveClaimLookupResult {
            val dialogMsg = Regex("""openDialogBox\(\s*['"][^'"]*['"]\s*,\s*['"]([^'"]+)['"]""", RegexOption.IGNORE_CASE)
                .find(html)?.groupValues?.getOrNull(1)?.let(::decodeHtmlEntities)
            val errPatterns = listOf(
                "Invalid Captcha",
                "Captcha does not match",
                "Captcha mismatched",
                "Wrong Captcha",
                "No Record Found",
                "No records found",
                "Record not found",
                "Invalid Service Number",
                "Invalid Claim"
            )
            val matchedErr = errPatterns.firstOrNull { html.contains(it, ignoreCase = true) }
            if (matchedErr != null && !html.contains("Claim Status", ignoreCase = true)) {
                error(dialogMsg ?: matchedErr)
            }
            if (html.contains("txtCaptcha", ignoreCase = true) && html.contains("CaptchaServlet", ignoreCase = true)) {
                val msgBody = Regex("""id\s*=\s*["']messagebody["'][^>]*>(.*?)</div>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                    .find(html)?.groupValues?.getOrNull(1)
                    ?.let(::stripHtml)
                    ?.takeIf { it.isNotBlank() }
                error(msgBody ?: dialogMsg ?: matchedErr ?: "Invalid/expired CAPTCHA or no record returned for Claim #$claimId.")
            }

            val fields = linkedMapOf<String, String>()
            val trRegex = Regex("""<tr[^>]*>(.*?)</tr>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            val cellRegex = Regex("""<(?:td|th)[^>]*>(.*?)</(?:td|th)>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

            // Keep positional cells first so 4-column rows with blank cells don't shift indices
            val positionalRows = mutableListOf<List<String>>()
            trRegex.findAll(html).forEach { rowMatch ->
                val rawCells = cellRegex.findAll(rowMatch.groupValues[1])
                    .map { stripHtml(it.groupValues[1]) }
                    .toList()
                if (rawCells.any { it.isNotBlank() }) {
                    positionalRows.add(rawCells)
                }
            }

            fun addFieldIfValid(rawKey: String, rawValue: String) {
                val key = rawKey.trim().trimEnd(':').trim()
                val value = rawValue.trim()
                if (key.length !in 2..64 || value.isBlank()) return
                // Reject numeric-only keys (artifacts from multi-column charge tables like "8864: Nil")
                if (key.all { it.isDigit() || it == '.' || it == ',' }) return
                if (key.contains("Claim Details", true) && value.contains("Claim ID", true)) return
                fields.putIfAbsent(key, value)
            }

            positionalRows.forEachIndexed { idx, rawCells ->
                val nonBlank = rawCells.filter { it.isNotBlank() }
                when {
                    rawCells.size == 2 -> addFieldIfValid(rawCells[0], rawCells[1])
                    rawCells.size == 4 -> {
                        addFieldIfValid(rawCells[0], rawCells[1])
                        addFieldIfValid(rawCells[2], rawCells[3])
                    }
                    nonBlank.size == 2 -> addFieldIfValid(nonBlank[0], nonBlank[1])
                    nonBlank.size >= 3 && idx + 1 < positionalRows.size -> {
                        val nextNonBlank = positionalRows[idx + 1].filter { it.isNotBlank() }
                        val headerLooksLikeTitle = nonBlank.any {
                            it.contains("Claim", true) || it.contains("Status", true) ||
                                it.contains("Patient", true) || it.contains("Amount", true) ||
                                it.contains("Charge", true)
                        }
                        if (headerLooksLikeTitle && nextNonBlank.size == nonBlank.size) {
                            nonBlank.forEachIndexed { col, header ->
                                addFieldIfValid(header, nextNonBlank[col])
                            }
                        }
                    }
                }
            }

            val summaryLines = positionalRows
                .map { it.filter { c -> c.isNotBlank() }.joinToString(" : ") }
                .filter { line ->
                    line.length in 3..260 &&
                        !line.contains("Home", true) &&
                        !line.contains("Logout", true) &&
                        !line.contains("Privacy", true)
                }
                .distinct()
                .take(18)

            fun findField(vararg keys: String): String? =
                fields.entries.firstOrNull { (k, v) ->
                    v.isNotBlank() && keys.any { key -> k.contains(key, ignoreCase = true) }
                }?.value

            val rawStatus = findField("Current claim status", "Claim Status", "Current Status", "Status", "Stage")
                ?: summaryLines.firstOrNull {
                    it.contains("Settled", true) || it.contains("Approved", true) ||
                        it.contains("Paid", true) || it.contains("NMI", true) ||
                        it.contains("Pending", true) || it.contains("Scrutiny", true) ||
                        it.contains("Rejected", true) || it.contains("Returned", true)
                }
                ?: "Checked on UTIITSL BPA"

            val claimedAmt = findField("Claimed Amount", "Bill Amount", "Claim Amount")
            val approvedAmt = findField("Approved Amount", "Paid Amount", "Settled Amount", "Payable Amount", "Payable")
            val processedOn = findField("Last Processed On", "Processed On", "Payment Date", "Settled Date")
            val submittedOn = findField("Submitted Date", "Date of Submission", "Claim Submission Date", "Submitted On")
            val medicineCharges = findField("Pharmacy / Medicine Charges", "Medicine Charges")
            val categoryHint = when {
                !medicineCharges.isNullOrBlank() && !medicineCharges.equals("Nil", true) && medicineCharges != "0" ->
                    ClaimCategory.MEDICINE
                fields.keys.any { it.contains("Diagnostic", true) } -> ClaimCategory.DIAGNOSTIC
                fields.keys.any { it.contains("Hospital", true) || it.contains("IPD", true) } -> ClaimCategory.HOSPITALIZATION
                else -> null
            }

            return LiveClaimLookupResult(
                claimId = findField("Claim ID", "Claim No") ?: claimId,
                serviceNo = findField("Service No", "Service Number") ?: serviceNo,
                stageLabel = rawStatus,
                mappedStage = inferStage(rawStatus),
                patientName = findField("Beneficiary Name", "Patient Name", "ESM Name"),
                polyclinic = findField("Polyclinic"),
                hospital = findField("Hospital Name", "Empanelled Hospital", "Hospital"),
                claimedAmount = claimedAmt,
                approvedAmount = approvedAmt,
                remarks = findField("Processors Remark", "Remark", "Reason", "NMI", "Query", "UTR"),
                processedDate = processedOn,
                submittedDate = submittedOn,
                categoryHint = categoryHint,
                fields = fields,
                summaryLines = summaryLines
            )
        }

        private fun inferStage(statusText: String): ClaimStage {
            val s = statusText.lowercase()
            return when {
                "reject" in s || "return" in s || "cancel" in s -> ClaimStage.REJECTED
                "paid" in s || "neft" in s || "disburs" in s || "settled" in s || "credited" in s -> ClaimStage.PAYMENT_PROCESSED
                "cfa" in s || "approved" in s || "sanction" in s -> ClaimStage.CFA_APPROVED
                "nmi" in s || "clarification" in s || "query" in s || "more info" in s -> ClaimStage.NMI_QUERY
                "bpa" in s || "scrutiny" in s || "utiitsl" in s || "audit" in s || "processing" in s -> ClaimStage.BPA_SCRUTINY
                "polyclinic" in s || "oic" in s || "forward" in s || "verif" in s -> ClaimStage.POLYCLINIC_VERIFIED
                else -> ClaimStage.BPA_SCRUTINY
            }
        }

        internal fun stripHtml(raw: String): String {
            val withoutScripts = raw
                .replace(Regex("""<(script|style)[^>]*>.*?</\1>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
                .replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), " ")
                .replace(Regex("""<[^>]+>"""), " ")
            return decodeHtmlEntities(withoutScripts)
                .replace(Regex("""\s+"""), " ")
                .trim()
        }
    }
}

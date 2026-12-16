package com.echs.tracker

import com.echs.tracker.data.EchsPortalClient
import com.echs.tracker.data.EchsRepository
import com.echs.tracker.model.BeneficiaryProfile
import com.echs.tracker.model.ClaimCategory
import com.echs.tracker.model.ClaimStage
import com.echs.tracker.ui.theme.CuratedPalettes
import com.echs.tracker.ui.theme.SurfaceMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EchsThemeAndModelTest {

    @Test
    fun surfaceModes_andPalettes_preservedFromOrionUi() {
        assertEquals(4, SurfaceMode.entries.size)
        assertTrue(SurfaceMode.entries.contains(SurfaceMode.OLED))
        assertTrue(CuratedPalettes.all.size >= 14)
        assertTrue(CuratedPalettes.all.first().tertiaryAccent != null)
        assertEquals(5, ClaimStage.PAYMENT_PROCESSED.filledSegments)
    }

    @Test
    fun defaultServiceNumber_is2477015() {
        assertEquals("2477015", BeneficiaryProfile.DEFAULT_SERVICE_NUMBER)
        assertEquals("2477015", BeneficiaryProfile().serviceNumber)
        assertEquals("₹1,24,500", EchsRepository.formatInr(124500L))
    }

    @Test
    fun htmlParser_decodesRupeeEntity_andIgnoresNumericJunkKeys() {
        val sampleHtml = """
            <html><body><table>
                <tr><td>Claim ID</td><td>49493203</td><td>Service No</td><td>2477015H</td></tr>
                <tr><td>Beneficiary Name</td><td>NANDAN RAM</td><td>Last Processed On</td><td>11-Dec-2026</td></tr>
                <tr><td>Claimed Amount</td><td>&#8377; 8864.00</td><td>Approved Amount</td><td>&#8377; 8864.50</td></tr>
                <tr><td>Current claim status</td><td>Claim Settled</td><td>Processors Remark/Query</td><td>Process Complete</td></tr>
                <tr><td>Pharmacy / Medicine Charges</td><td>8864</td><td>8864</td><td>Nil</td></tr>
            </table></body></html>
        """.trimIndent()

        val parsed = EchsPortalClient.parseClaimResponseHtml(sampleHtml, "49493203", "2477015")
        assertEquals("49493203", parsed.claimId)
        assertEquals("2477015H", parsed.serviceNo)
        assertEquals("NANDAN RAM", parsed.patientName)
        assertEquals("₹ 8864.00", parsed.claimedAmount)
        assertEquals("₹ 8864.50", parsed.approvedAmount)
        assertEquals("11-Dec-2026", parsed.processedDate)
        assertEquals(ClaimCategory.MEDICINE, parsed.categoryHint)
        assertEquals(ClaimStage.PAYMENT_PROCESSED, parsed.mappedStage)
        assertFalse(parsed.fields.containsKey("8864"))
    }
}

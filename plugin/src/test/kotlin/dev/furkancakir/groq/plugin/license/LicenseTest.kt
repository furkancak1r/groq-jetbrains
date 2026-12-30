package dev.furkancakir.groq.plugin.license

import com.intellij.ui.LicensingFacade
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Date

class LicenseTest {
    private val day = 24L * 60L * 60L * 1000L

    @Test
    fun `licensed product stays licensed regardless of trial age`() {
        val info = TrialPolicy.evaluate(licensed = true, firstRunMillis = 0L, nowMillis = 100 * day)
        assertEquals(LicenseStatus.LICENSED, info.status)
        assertTrue(info.isLicensed)
    }

    @Test
    fun `trial counts down and expires after 30 days`() {
        val start = 1_000_000L
        val firstDay = TrialPolicy.evaluate(licensed = false, firstRunMillis = start, nowMillis = start + day / 2)
        assertEquals(LicenseStatus.TRIAL, firstDay.status)
        assertEquals(30, firstDay.trialDaysLeft)
        assertTrue(firstDay.isTrialActive)

        val lastDay = TrialPolicy.evaluate(licensed = false, firstRunMillis = start, nowMillis = start + 29 * day)
        assertEquals(LicenseStatus.TRIAL, lastDay.status)
        assertEquals(1, lastDay.trialDaysLeft)

        val expired = TrialPolicy.evaluate(licensed = false, firstRunMillis = start, nowMillis = start + 30 * day)
        assertEquals(LicenseStatus.TRIAL_EXPIRED, expired.status)
        assertEquals(0, expired.trialDaysLeft)
        assertFalse(expired.isTrialActive)
    }

    @Test
    fun `LicensingFacade product license is recognized and expired license is not`() {
        val now = 1_000_000_000L
        val facade = LicensingFacade()
        facade.productLicenses = mapOf(
            LicenseService.PRODUCT_CODE to LicensingFacade.ProductLicenseData().apply {
                productCode = LicenseService.PRODUCT_CODE
                confirmationStamp = "stamp"
                expirationDate = Date(now + day)
            },
        )
        assertTrue(LicenseService.isLicensedFor(facade, LicenseService.PRODUCT_CODE, now))

        facade.productLicenses = mapOf(
            LicenseService.PRODUCT_CODE to LicensingFacade.ProductLicenseData().apply {
                productCode = LicenseService.PRODUCT_CODE
                confirmationStamp = "stamp"
                expirationDate = Date(now - day)
            },
        )
        facade.confirmationStamps = emptyMap()
        assertFalse(LicenseService.isLicensedFor(facade, LicenseService.PRODUCT_CODE, now))
    }

    @Test
    fun `marketplace purchase URL uses the stable xmlId redirect`() {
        assertEquals(
            "https://plugins.jetbrains.com/plugin/index?xmlId=dev.furkancakir.groq",
            LicenseService.MARKETPLACE_URL,
        )
        assertEquals("PGROQ", LicenseService.PRODUCT_CODE)
    }

    @Test
    fun `confirmation stamp licenses the product`() {
        val facade = LicensingFacade()
        facade.productLicenses = emptyMap()
        facade.confirmationStamps = mapOf(LicenseService.PRODUCT_CODE to "confirmation")
        assertTrue(LicenseService.isLicensedFor(facade, LicenseService.PRODUCT_CODE, 0L))
        assertFalse(LicenseService.isLicensedFor(facade, "OTHER_PRODUCT", 0L))
    }
}

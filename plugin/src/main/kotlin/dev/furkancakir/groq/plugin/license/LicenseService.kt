package dev.furkancakir.groq.plugin.license

import com.intellij.ide.util.PropertiesComponent
import com.intellij.ui.LicensingFacade
import java.util.Date

object LicenseService {
    const val PRODUCT_CODE = "PGROQ"
    const val MARKETPLACE_URL = "https://plugins.jetbrains.com/plugin/index?xmlId=dev.furkancakir.groq"

    private const val FIRST_RUN_KEY = "dev.furkancakir.groq.trialStart"

    fun licenseInfo(): LicenseInfo {
        val licensed = isLicensed()
        val firstRun = firstRunMillis()
        return TrialPolicy.evaluate(
            licensed = licensed,
            firstRunMillis = firstRun,
            nowMillis = System.currentTimeMillis(),
        )
    }

    fun isLicensed(): Boolean {
        val facade = try {
            LicensingFacade.getInstance()
        } catch (_: Throwable) {
            null
        } ?: return false
        return isLicensedFor(facade, PRODUCT_CODE, System.currentTimeMillis())
    }

    internal fun isLicensedFor(
        facade: LicensingFacade,
        productCode: String,
        nowMillis: Long = System.currentTimeMillis(),
    ): Boolean {
        val product = facade.productLicenses?.get(productCode)
        if (product != null) {
            val expiration = product.expirationDate
            if (expiration == null || expiration.time > nowMillis) return true
        }
        val stamp = facade.confirmationStamps?.get(productCode)
        if (!stamp.isNullOrBlank()) return true
        val expiration = facade.expirationDates?.get(productCode)
        if (expiration != null && expiration.after(Date(nowMillis))) return true
        return false
    }

    private fun firstRunMillis(): Long {
        val properties = try {
            PropertiesComponent.getInstance()
        } catch (_: Throwable) {
            null
        } ?: return System.currentTimeMillis()
        val stored = properties.getValue(FIRST_RUN_KEY)?.toLongOrNull()
        if (stored != null && stored > 0L) return stored
        val now = System.currentTimeMillis()
        properties.setValue(FIRST_RUN_KEY, now.toString())
        return now
    }
}

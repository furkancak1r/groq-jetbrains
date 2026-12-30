package dev.furkancakir.groq.plugin.license

enum class LicenseStatus {
    LICENSED,
    TRIAL,
    TRIAL_EXPIRED,
}

data class LicenseInfo(
    val status: LicenseStatus,
    val trialDaysLeft: Int,
    val message: String,
) {
    val isLicensed: Boolean get() = status == LicenseStatus.LICENSED
    val isTrialActive: Boolean get() = status == LicenseStatus.TRIAL
}

object TrialPolicy {
    const val TRIAL_DAYS = 30
    private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L

    fun evaluate(
        licensed: Boolean,
        firstRunMillis: Long,
        nowMillis: Long,
        trialDays: Int = TRIAL_DAYS,
    ): LicenseInfo {
        if (licensed) {
            return LicenseInfo(LicenseStatus.LICENSED, 0, "Licensed: GROQ Query is active.")
        }
        val elapsed = (nowMillis - firstRunMillis).coerceAtLeast(0L)
        val elapsedDays = (elapsed / MILLIS_PER_DAY).toInt()
        val daysLeft = (trialDays - elapsedDays).coerceAtLeast(0)
        return if (daysLeft > 0) {
            LicenseInfo(
                status = LicenseStatus.TRIAL,
                trialDaysLeft = daysLeft,
                message = "Trial: $daysLeft day(s) left. Buy a license to keep using GROQ Query after the trial.",
            )
        } else {
            LicenseInfo(
                status = LicenseStatus.TRIAL_EXPIRED,
                trialDaysLeft = 0,
                message = "Trial expired. Buy a license to support GROQ Query development.",
            )
        }
    }
}

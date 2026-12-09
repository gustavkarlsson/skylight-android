package se.gustavkarlsson.skylight.android.feature.background.impl.notifications

import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.time.Time
import kotlin.time.Instant

internal class OutdatedEvaluator @Inject constructor(
    private val time: Time,
) {

    fun isOutdated(time: Instant): Boolean {
        val currentTimeZone = this.time.timeZone()
        val now = this.time.now()
        val today = now.toLocalDateTime(currentTimeZone).date
        val noonToday = today.atTime(12, 0, 0).toInstant(currentTimeZone)
        val age = now - time
        return age.inWholeHours > 12 || now > noonToday && time < noonToday
    }
}

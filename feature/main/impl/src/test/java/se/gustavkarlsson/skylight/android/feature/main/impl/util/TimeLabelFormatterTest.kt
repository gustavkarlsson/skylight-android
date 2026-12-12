package se.gustavkarlsson.skylight.android.feature.main.impl.util

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.ioki.textref.TextRef
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import java.util.Locale
import kotlin.time.Instant

class TimeLabelFormatterTest {

    // 23:10 in Stockholm, 22:10 UTC
    private val time = object : Time {
        override fun now(): Instant = Instant.parse("2026-12-21T22:10:00Z")
        override fun timeZone(): TimeZone = TimeZone.of("Europe/Stockholm")
    }
    private val formatter = TimeLabelFormatter(time, locale = { Locale.UK })

    @Test
    fun nullIsRightNow() {
        assertThat(formatter.format(null)).isEqualTo(TextRef.stringRes(R.string.right_now))
    }

    @Test
    fun laterTodayUsesLocalClockTime() {
        assertThat(formatter.format(Instant.parse("2026-12-21T22:30:00Z")))
            .isEqualTo(TextRef.stringRes(R.string.time_today, "23:30"))
    }

    @Test
    fun afterLocalMidnightIsTomorrow() {
        assertThat(formatter.format(Instant.parse("2026-12-21T23:00:00Z")))
            .isEqualTo(TextRef.stringRes(R.string.time_tomorrow, "00:00"))
    }

    @Test
    fun laterDaysUseWeekday() {
        assertThat(formatter.format(Instant.parse("2026-12-23T20:00:00Z")))
            .isEqualTo(TextRef.string("Wednesday 21:00"))
    }

    @Test
    fun shortFormSaysTodayAndNowLikeTheLongOne() {
        assertThat(formatter.formatShort(null)).isEqualTo(TextRef.stringRes(R.string.right_now))
        assertThat(formatter.formatShort(Instant.parse("2026-12-21T22:30:00Z")))
            .isEqualTo(TextRef.stringRes(R.string.time_today, "23:30"))
    }

    @Test
    fun shortFormUsesShortWeekdayFromTomorrow() {
        assertThat(formatter.formatShort(Instant.parse("2026-12-21T23:00:00Z")))
            .isEqualTo(TextRef.string("Tue 00:00"))
    }

    @Test
    fun dayIsTheLocalWeekday() {
        assertThat(formatter.formatDay(Instant.parse("2026-12-21T23:00:00Z"))).isEqualTo(TextRef.string("Tue"))
    }

    @Test
    fun clockTimeHasNoDay() {
        assertThat(formatter.formatClockTime(Instant.parse("2026-12-23T20:30:00Z"))).isEqualTo(TextRef.string("21:30"))
    }

    @Test
    fun hourFollowsTheLocalesClock() {
        val time = Instant.parse("2026-12-23T20:00:00Z")

        assertThat(formatter.formatHour(time)).isEqualTo(TextRef.string("21"))
        assertThat(TimeLabelFormatter(this.time, locale = { Locale.US }).formatHour(time)).isEqualTo(TextRef.string("9 PM"))
    }
}

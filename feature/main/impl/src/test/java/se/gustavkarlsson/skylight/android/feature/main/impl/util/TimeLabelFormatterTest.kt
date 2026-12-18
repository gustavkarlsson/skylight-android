package se.gustavkarlsson.skylight.android.feature.main.impl.util

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import com.ioki.textref.TextRef
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.time.fake.FakeTime
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import java.util.Locale
import kotlin.time.Instant

class TimeLabelFormatterTest {

    // 23:10 in Stockholm, 22:10 UTC
    private val now = Instant.parse("2026-12-21T22:10:00Z")
    private val time = FakeTime(now, TimeZone.of("Europe/Stockholm"))
    private val formatter = TimeLabelFormatter(time, locale = { Locale.UK })

    @Test
    fun nullIsRightNow() {
        expect(formatter.format(null, now)).toEqual(TextRef.stringRes(R.string.right_now))
    }

    @Test
    fun laterTodayUsesLocalClockTime() {
        expect(formatter.format(Instant.parse("2026-12-21T22:30:00Z"), now))
            .toEqual(TextRef.stringRes(R.string.time_today, "23:30"))
    }

    @Test
    fun afterLocalMidnightIsTomorrow() {
        expect(formatter.format(Instant.parse("2026-12-21T23:00:00Z"), now))
            .toEqual(TextRef.stringRes(R.string.time_tomorrow, "00:00"))
    }

    @Test
    fun laterDaysUseWeekday() {
        expect(formatter.format(Instant.parse("2026-12-23T20:00:00Z"), now))
            .toEqual(TextRef.string("Wednesday 21:00"))
    }

    @Test
    fun shortFormSaysTodayAndNowLikeTheLongOne() {
        expect(formatter.formatShort(null, now)).toEqual(TextRef.stringRes(R.string.right_now))
        expect(formatter.formatShort(Instant.parse("2026-12-21T22:30:00Z"), now))
            .toEqual(TextRef.stringRes(R.string.time_today, "23:30"))
    }

    @Test
    fun shortFormUsesShortWeekdayFromTomorrow() {
        expect(formatter.formatShort(Instant.parse("2026-12-21T23:00:00Z"), now))
            .toEqual(TextRef.string("Tue 00:00"))
    }

    @Test
    fun dayIsTheLocalWeekday() {
        expect(formatter.formatDay(Instant.parse("2026-12-21T23:00:00Z"))).toEqual(TextRef.string("Tue"))
    }

    @Test
    fun clockTimeHasNoDay() {
        expect(formatter.formatClockTime(Instant.parse("2026-12-23T20:30:00Z"))).toEqual(TextRef.string("21:30"))
    }

    @Test
    fun hourFollowsTheLocalesClock() {
        val time = Instant.parse("2026-12-23T20:00:00Z")

        expect(formatter.formatHour(time)).toEqual(TextRef.string("21"))
        expect(TimeLabelFormatter(this.time, locale = { Locale.US }).formatHour(time)).toEqual(TextRef.string("9 PM"))
    }
}

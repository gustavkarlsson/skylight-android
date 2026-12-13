package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlinx.datetime.TimeZone
import org.junit.Test
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class TimeSliderTest {

    @Test
    fun startsWithNowFollowedByWholeHalfHoursUntilRangeEnd() {
        val slider = createTimeSlider(now = NOW, selectedTime = null, range = NOW..(NOW + 80.minutes))!!

        assertThat(slider.times).containsExactly(null, HALF_HOUR_1, HALF_HOUR_1 + 30.minutes, HALF_HOUR_1 + 60.minutes)
        assertThat(slider.selectedIndex).isEqualTo(0)
    }

    @Test
    fun skipsStepsBeforeRangeStart() {
        val slider = createTimeSlider(now = NOW, selectedTime = null, range = (NOW + 40.minutes)..(NOW + 80.minutes))!!

        assertThat(slider.times).containsExactly(null, HALF_HOUR_1 + 30.minutes, HALF_HOUR_1 + 60.minutes)
    }

    @Test
    fun capsLength() {
        val slider = createTimeSlider(now = NOW, selectedTime = null, range = NOW..(NOW + 10.days))!!

        assertThat(slider.times.last()).isEqualTo(Instant.parse("2026-12-24T21:00:00Z"))
    }

    @Test
    fun selectedTimeSnapsToNextStep() {
        val slider = createTimeSlider(now = NOW, selectedTime = HALF_HOUR_1 + 10.minutes, range = NOW..(NOW + 2.hours))!!

        assertThat(slider.selectedTime).isEqualTo(HALF_HOUR_1 + 30.minutes)
    }

    @Test
    fun selectedTimeBeyondEndSelectsLastStep() {
        val slider = createTimeSlider(now = NOW, selectedTime = NOW + 5.hours, range = NOW..(NOW + 2.hours))!!

        assertThat(slider.selectedTime).isEqualTo(slider.times.last())
    }

    @Test
    fun passedSelectedTimeSelectsNow() {
        val slider = createTimeSlider(now = NOW, selectedTime = NOW - 1.minutes, range = NOW..(NOW + 2.hours))!!

        assertThat(slider.selectedTime).isNull()
    }

    @Test
    fun isNullWithoutAnyStep() {
        val slider = createTimeSlider(now = NOW, selectedTime = null, range = NOW..(NOW + 10.minutes))

        assertThat(slider).isNull()
    }

    private companion object {
        val NOW = Instant.parse("2026-12-21T21:10:00Z")
        val HALF_HOUR_1 = Instant.parse("2026-12-21T21:30:00Z")
    }

    @Test
    fun daysStartAtLocalMidnight() {
        // 23:40 in Stockholm
        val now = Instant.parse("2026-12-21T22:40:00Z")
        val midnight = Instant.parse("2026-12-21T23:00:00Z")
        val times = listOf(null, midnight, midnight + 30.minutes, midnight + 24.hours)

        assertThat(findDayStarts(now, times, TimeZone.of("Europe/Stockholm"))).containsExactly(1, 3)
    }

    @Test
    fun noDayStartsWhenAllTimesAreToday() {
        val now = Instant.parse("2026-12-21T12:10:00Z")

        assertThat(findDayStarts(now, listOf(null, now + 20.minutes), TimeZone.UTC)).isEmpty()
    }
}

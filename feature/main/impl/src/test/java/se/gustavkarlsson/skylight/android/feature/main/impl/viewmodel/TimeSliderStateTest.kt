package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.ioki.textref.TextRef
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class TimeSliderStateTest {

    @Test
    fun stepsToTheNeighbours() {
        val state = state(selectedIndex = 2)

        assertThat(state.selectEarlier).isEqualTo(Event.SelectTime(TIMES[1]))
        assertThat(state.selectLater).isEqualTo(Event.SelectTime(TIMES[3]))
    }

    @Test
    fun stepsBackToNow() {
        assertThat(state(selectedIndex = 1).selectEarlier).isEqualTo(Event.SelectTime(null))
    }

    @Test
    fun hasNothingEarlierThanNow() {
        assertThat(state(selectedIndex = 0).selectEarlier).isNull()
    }

    @Test
    fun hasNothingLaterThanTheLastTime() {
        assertThat(state(selectedIndex = TIMES.lastIndex).selectLater).isNull()
    }

    @Test
    fun selectsTheBestTime() {
        assertThat(state(bestIndex = 3).selectBest).isEqualTo(Event.SelectTime(TIMES[3]))
    }

    @Test
    fun canNotSelectTheBestTimeWhenThereIsNone() {
        assertThat(state(bestIndex = null).selectBest).isNull()
    }
}

private val START = Instant.parse("2026-12-12T22:00:00Z")
private val TIMES = listOf(null, START, START + 30.minutes, START + 60.minutes)

private fun state(selectedIndex: Int = 0, bestIndex: Int? = null) = TimeSliderState(
    times = TIMES,
    selectedIndex = selectedIndex,
    label = TextRef.EMPTY,
    chances = TIMES.map { 0.5 },
    bestIndex = bestIndex,
    bestLabel = null,
    dayLabels = emptyList(),
)

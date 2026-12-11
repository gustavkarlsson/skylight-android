package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Chance
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ChanceTimelineTest {

    @Test
    fun hasTheChanceAtEachTime() {
        val timeline = timeline(0.2, null, 0.5)

        assertThat(timeline.chances).containsExactly(Chance(0.2), null, Chance(0.5))
    }

    @Test
    fun passesNullForNow() {
        val asked = mutableListOf<Instant?>()

        createChanceTimeline(TIMES.take(2)) { time ->
            asked += time
            Chance(0.5)
        }

        assertThat(asked).containsExactly(null, TIMES[1])
    }

    @Test
    fun bestIsTheHighestChance() {
        val timeline = timeline(0.2, 0.7, 0.4)

        assertThat(timeline.bestIndex).isEqualTo(1)
    }

    @Test
    fun bestIsTheEarliestOfEqualChances() {
        val timeline = timeline(0.2, 0.7, 0.7)

        assertThat(timeline.bestIndex).isEqualTo(1)
    }

    @Test
    fun bestCanBeNow() {
        val timeline = timeline(0.7, 0.2, 0.4)

        assertThat(timeline.bestIndex).isEqualTo(0)
    }

    @Test
    fun noBestWhenNoTimeHasAnyChance() {
        val timeline = timeline(0.0, null, 0.0)

        assertThat(timeline.bestIndex).isNull()
    }

    private fun timeline(vararg chances: Double?): ChanceTimeline {
        val times = TIMES.take(chances.size)
        return createChanceTimeline(times) { time -> chances[times.indexOf(time)]?.let(::Chance) }
    }

    private companion object {
        val START: Instant = Instant.parse("2026-12-21T21:00:00Z")
        val TIMES: List<Instant?> = listOf(null) + (1..9).map { START + (it * 30).minutes }
    }
}

package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ScoreTimelineTest {

    @Test
    fun hasTheScoreAtEachTime() {
        val timeline = timeline(0.2, null, 0.5)

        assertThat(timeline.scores).containsExactly(Score(0.2), null, Score(0.5))
    }

    @Test
    fun passesNullForNow() {
        val asked = mutableListOf<Instant?>()

        createScoreTimeline(TIMES.take(2)) { time ->
            asked += time
            Score(0.5)
        }

        assertThat(asked).containsExactly(null, TIMES[1])
    }

    @Test
    fun bestIsTheHighestScore() {
        val timeline = timeline(0.2, 0.7, 0.4)

        assertThat(timeline.bestIndex).isEqualTo(1)
    }

    @Test
    fun bestIsTheEarliestOfEqualScores() {
        val timeline = timeline(0.2, 0.7, 0.7)

        assertThat(timeline.bestIndex).isEqualTo(1)
    }

    @Test
    fun bestCanBeNow() {
        val timeline = timeline(0.7, 0.2, 0.4)

        assertThat(timeline.bestIndex).isEqualTo(0)
    }

    @Test
    fun noBestWhenNoTimeHasAnyScore() {
        val timeline = timeline(0.0, null, 0.0)

        assertThat(timeline.bestIndex).isNull()
    }

    private fun timeline(vararg scores: Double?): ScoreTimeline {
        val times = TIMES.take(scores.size)
        return createScoreTimeline(times) { time -> scores[times.indexOf(time)]?.let(::Score) }
    }

    private companion object {
        val START: Instant = Instant.parse("2026-12-21T21:00:00Z")
        val TIMES: List<Instant?> = listOf(null) + (1..9).map { START + (it * 30).minutes }
    }
}

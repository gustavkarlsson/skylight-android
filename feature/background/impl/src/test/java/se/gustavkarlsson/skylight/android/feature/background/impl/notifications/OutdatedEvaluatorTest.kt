package se.gustavkarlsson.skylight.android.feature.background.impl.notifications

import ch.tutteli.atrium.api.fluent.en_GB.group
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import ch.tutteli.atrium.api.verbs.expectGrouped
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.time.fake.FakeTime
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

internal class OutdatedEvaluatorTest {

    private val fakeTime = FakeTime(Instant.DISTANT_PAST, TimeZone.UTC)

    private val impl = OutdatedEvaluator(fakeTime)

    @Test
    fun testMultiple() {
        val rows = listOf(
            Triple(BEFORE_MIDNIGHT, AFTER_MIDNIGHT, false),
            Triple(BEFORE_MIDNIGHT, MIDNIGHT, false),
            Triple(MIDNIGHT, AFTER_MIDNIGHT, false),
            Triple(BEFORE_MIDNIGHT, BEFORE_NOON, false),
            Triple(AFTER_MIDNIGHT, BEFORE_NOON, false),
            Triple(BEFORE_MIDNIGHT, AFTER_NOON, true),
            Triple(AFTER_MIDNIGHT, AFTER_NOON, true),
            Triple(BEFORE_NOON, AFTER_NOON, true),
            Triple(BEFORE_NOON - 1.days, BEFORE_NOON, true),
            Triple(BEFORE_NOON - 1.days, AFTER_NOON, true),
            Triple(AFTER_NOON - 1.days, BEFORE_NOON, true),
            Triple(AFTER_NOON - 1.days, AFTER_NOON, true),
        )

        expectGrouped {
            rows.forEach { (time, now, expected) ->
                group("time=$time, now=$now") {
                    fakeTime.set(now)

                    val actual = impl.isOutdated(time)

                    expect(actual).toEqual(expected)
                }
            }
        }
    }

    companion object {
        private val MIDNIGHT = Instant.fromEpochMilliseconds(0)
        private val BEFORE_MIDNIGHT = MIDNIGHT - 1.seconds
        private val AFTER_MIDNIGHT = MIDNIGHT + 1.seconds
        private val NOON = MIDNIGHT + 12.hours
        private val AFTER_NOON = NOON + 1.seconds
        private val BEFORE_NOON = NOON - 1.seconds
    }
}

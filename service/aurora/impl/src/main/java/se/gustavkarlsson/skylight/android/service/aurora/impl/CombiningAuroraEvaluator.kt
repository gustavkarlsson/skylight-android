package se.gustavkarlsson.skylight.android.service.aurora.impl

import se.gustavkarlsson.skylight.android.service.aurora.AuroraEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.AuroraForecastReport
import se.gustavkarlsson.skylight.android.service.aurora.AuroraOutlook
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.FactorScores
import se.gustavkarlsson.skylight.android.service.aurora.ScoreTimeline
import se.gustavkarlsson.skylight.android.service.aurora.activityScore
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.darkness.outlook
import se.gustavkarlsson.skylight.android.service.darkness.score
import se.gustavkarlsson.skylight.android.service.geomaglocation.outlook
import se.gustavkarlsson.skylight.android.service.geomaglocation.score
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.outlook
import se.gustavkarlsson.skylight.android.service.kpindex.score
import se.gustavkarlsson.skylight.android.service.weather.outlook
import se.gustavkarlsson.skylight.android.service.weather.score
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

internal object CombiningAuroraEvaluator : AuroraEvaluator {

    override fun combine(report: CompleteAuroraReport): CombinedScore =
        combineScores(factorScoresOf(report))

    override fun outlook(
        current: CompleteAuroraReport,
        forecast: AuroraForecastReport?,
        selectedTime: Instant?,
        now: Instant,
    ): AuroraOutlook? {
        val futureTimes = forecast?.timeRange?.let { createFutureSteps(now, it) }.orEmpty()
        val selectedIndex = when {
            selectedTime == null || selectedTime <= now -> 0
            futureTimes.isEmpty() -> return null
            else -> {
                val index = futureTimes.indexOfFirst { it >= selectedTime }
                1 + if (index == -1) futureTimes.lastIndex else index
            }
        }
        val selectedInstant = if (selectedIndex == 0) now else futureTimes[selectedIndex - 1]
        val reportAtSelectedTime = if (selectedIndex == 0) {
            current
        } else {
            forecast?.atTime(selectedInstant) ?: return null
        }
        val factorScores = factorScoresOf(reportAtSelectedTime)
        val entries = buildList {
            add(ScoreTimeline.Entry(null, combineScores(factorScoresOf(current)).score))
            futureTimes.forEach { time ->
                add(ScoreTimeline.Entry(time, forecast?.atTime(time)?.let { combineScores(factorScoresOf(it)).score }))
            }
        }
        val bestIndex = entries.indices
            .filter { entries[it].score?.isPossible == true }
            .maxByOrNull { entries[it].score!! }
        return AuroraOutlook(
            combined = combineScores(factorScores),
            factorScores = factorScores,
            selectedTime = if (selectedIndex == 0) null else selectedInstant,
            kpIndex = (forecast?.kpIndex ?: KpIndexForecast(emptyList()))
                .outlook(current.kpIndex, now, selectedInstant),
            geomagLocation = current.geomagLocation.outlook(),
            darkness = forecast?.darkness?.outlook(selectedInstant),
            weather = forecast?.weather?.outlook(selectedInstant),
            sufficientKp = findSufficientKpIndex(factorScores.geomagLocation),
            timeline = ScoreTimeline(entries, selectedIndex, bestIndex),
        )
    }
}

private fun factorScoresOf(report: CompleteAuroraReport): FactorScores =
    FactorScores(
        kpIndex = report.kpIndex.score(),
        geomagLocation = report.geomagLocation.score(),
        darkness = report.darkness.score(),
        weather = report.weather.score(),
    )

/**
 * Combines the four factor scores into one, and names the factor that holds it back.
 *
 * The score is the lowest of weather, darkness, and Kp index times geomagnetic location. The limiting factor is the
 * one behind that lowest term: for the Kp index and location term, whichever of the two is lower. Ties go to the
 * factor that's hardest to fix, as ordered in [TIE_ORDER].
 */
internal fun combineScores(factorScores: FactorScores): CombinedScore {
    // minBy keeps the first of equal values, so both lists are in TIE_ORDER
    val activityFactor = listOf(Factor.GEOMAG_LOCATION, Factor.KP_INDEX).minBy { factorScores[it] }
    val terms = listOf(
        activityFactor to activityScore(factorScores.kpIndex, factorScores.geomagLocation),
        Factor.DARKNESS to factorScores.darkness,
        Factor.WEATHER to factorScores.weather,
    ).sortedBy { (factor, _) -> TIE_ORDER.indexOf(factor) }
    val (lowestFactor, score) = terms.minBy { (_, score) -> score }
    val limitingFactor = lowestFactor.takeUnless { Chance.fromScore(score) == Chance.HIGH }
    return CombinedScore(score, limitingFactor)
}

private fun createFutureSteps(now: Instant, range: ClosedRange<Instant>): List<Instant> {
    val end = minOf(range.endInclusive, now + MAX_AHEAD)
    val stepMillis = STEP.inWholeMilliseconds
    val first = Instant.fromEpochMilliseconds((now.toEpochMilliseconds() / stepMillis + 1) * stepMillis)
    return generateSequence(first) { it + STEP }.takeWhile { it <= end }.filter { it >= range.start }.toList()
}

private fun findSufficientKpIndex(locationScore: Score): Double? {
    // Kp indexes come in thirds
    return (KP_INDEX_SCALE.first * 3..KP_INDEX_SCALE.last * 3)
        .map { it / 3.0 }
        .firstOrNull { kp ->
            Chance.fromScore(activityScore(KpIndex(kp, Instant.DISTANT_PAST).score(), locationScore)) >= Chance.MEDIUM
        }
}

private val STEP = 30.minutes
private val MAX_AHEAD = 3.days
private val KP_INDEX_SCALE = 0..9

/**
 * Hardest to fix first: you'd have to travel far to change your location, wait for night to get dark, or
 * hope for a change in Kp index. Clouds you can sometimes drive away from.
 */
private val TIE_ORDER = listOf(Factor.GEOMAG_LOCATION, Factor.DARKNESS, Factor.KP_INDEX, Factor.WEATHER)

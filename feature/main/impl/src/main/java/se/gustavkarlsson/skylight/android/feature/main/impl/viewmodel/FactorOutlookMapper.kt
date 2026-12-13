package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import com.ioki.textref.TextRef
import kotlinx.datetime.toLocalDateTime
import se.gustavkarlsson.skylight.android.core.common.Changes
import se.gustavkarlsson.skylight.android.core.common.findChanges
import se.gustavkarlsson.skylight.android.core.common.timesFrom
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.util.TimeLabelFormatter
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraForecastReport
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.activityScore
import se.gustavkarlsson.skylight.android.service.darkness.atTime
import se.gustavkarlsson.skylight.android.service.kpindex.atTime
import se.gustavkarlsson.skylight.android.service.weather.atTime
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.darkness.score
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.geomaglocation.score
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.score
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.service.weather.score
import javax.inject.Inject
import kotlin.math.abs
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * What's ahead for each factor. Null for a factor without a value or forecast.
 */
internal data class FactorOutlooks(
    val kpIndex: FactorOutlook?,
    val geomagLocation: FactorOutlook?,
    val darkness: FactorOutlook?,
    val weather: FactorOutlook?,
)

/**
 * @property takeaway Replaces the factor's usual takeaway, or null if there is nothing to say about what's ahead.
 */
internal data class FactorOutlook(val chart: FactorChart, val takeaway: Takeaway? = null)

/**
 * Creates the charts of the factors, and the takeaways that say what's about to change.
 */
internal class FactorOutlookMapper @Inject constructor(
    private val kpIndexFormatter: Formatter<KpIndex>,
    private val time: Time,
    private val timeLabelFormatter: TimeLabelFormatter,
) {
    private val darkEnoughElevation: Double by lazy {
        generateSequence(0) { it + 1 }
            .map { tenths -> Darkness(sunZenithAngle = 90 + tenths / 10.0, timestamp = Instant.DISTANT_PAST) }
            .takeWhile { it.sunZenithAngle <= 180 }
            .firstOrNull { isDarkEnough(it) }
            ?.sunElevation ?: -90.0
    }

    /**
     * @param report The values at [selectedTime].
     */
    fun map(
        report: LoadableAuroraReport,
        forecastReport: LoadableAuroraForecastReport?,
        selectedTime: Instant,
        now: Instant,
        isCurrentLocation: Boolean,
    ): FactorOutlooks {
        val kpIndex = report.kpIndex.getOrNull()?.getOrNull()
        val geomagLocation = report.geomagLocation.getOrNull()
        val kpIndexForecast = forecastReport?.kpIndex?.getOrNull()?.getOrNull()
        val darknessForecast = forecastReport?.darkness?.getOrNull()
        val weatherForecast = forecastReport?.weather?.getOrNull()?.getOrNull()
        return FactorOutlooks(
            kpIndex = if (kpIndex != null && geomagLocation != null) {
                createKpIndexOutlook(kpIndex, geomagLocation, kpIndexForecast, selectedTime, now)
            } else {
                null
            },
            geomagLocation = geomagLocation?.let { createGeomagLocationOutlook(it, isCurrentLocation) },
            darkness = darknessForecast?.let { createDarknessOutlook(it, selectedTime) },
            weather = weatherForecast?.let { createWeatherOutlook(it, selectedTime) },
        )
    }

    private fun createWeatherOutlook(forecast: WeatherForecast, start: Instant): FactorOutlook? {
        val firstHour = start.startOfHour()
        val hours = List(WEATHER_HOURS) { index -> firstHour + index.hours }.mapNotNull { hour ->
            // The first hour has usually begun
            val weather = forecast.atTime(maxOf(hour, start)) ?: return@mapNotNull null
            FactorChart.ClearSky.Hour(
                label = timeLabelFormatter.formatHour(hour),
                clearFraction = 1 - weather.cloudPercentage / 100f,
                score = weather.score().value,
            )
        }
        if (hours.isEmpty()) return null
        val clearsAt = findChanges(timesFrom(start, length = WEATHER_HOURS.hours, step = 30.minutes)) { time ->
            forecast.atTime(time)?.let { Chance.fromScore(it.score()) == Chance.HIGH }
        }
            .takeIf { it.isTrueAtStart == false }
            ?.times?.firstOrNull()
        return FactorOutlook(
            chart = FactorChart.ClearSky(
                hours = hours,
                clearsAt = clearsAt?.let { ((it - firstHour) / 1.hours).toFloat() }?.takeIf { it <= hours.size },
            ),
            takeaway = clearsAt?.let {
                createTakeaway(R.string.factor_weather_takeaway_clearing, timeLabelFormatter.formatClockTime(it))
            },
        )
    }

    private fun createKpIndexOutlook(
        kpIndex: KpIndex,
        geomagLocation: GeomagLocation,
        forecast: KpIndexForecast?,
        selectedTime: Instant,
        now: Instant,
    ): FactorOutlook {
        val blockStarts = forecast?.let { createBlockStarts(now, it) }.orEmpty()
        val blocks = blockStarts.mapNotNull { start -> forecast?.atTime(maxOf(start, now))?.let { start to it } }
        val peak = blocks
            .filter { (start, _) -> start > selectedTime }
            .maxByOrNull { (_, value) -> value.value }
            ?.takeIf { (_, value) -> value.value - kpIndex.value >= MIN_KP_INDEX_RISE }
        val sufficientValue = findSufficientKpIndex(geomagLocation)
        return FactorOutlook(
            chart = FactorChart.KpIndex(
                value = kpIndex.value,
                scaleScores = KP_INDEX_SCALE.map { kpIndexScore(it.toDouble()).value },
                sufficientValue = sufficientValue,
                sufficientText = if (sufficientValue != null) {
                    TextRef.stringRes(R.string.factor_kp_index_sufficient, formatKpIndex(KpIndex(sufficientValue, now)))
                } else {
                    TextRef.stringRes(R.string.factor_kp_index_insufficient)
                },
                blocks = blocks.map { (start, value) ->
                    FactorChart.KpIndex.Block(
                        value = value.value,
                        score = value.score().value,
                        isPast = start + KP_INDEX_BLOCK <= selectedTime,
                    )
                },
                dayLabels = findDayStarts(now, blocks.map { it.first }, time.timeZone()).map { index ->
                    DayLabel(index, timeLabelFormatter.formatDay(blocks[index].first))
                },
            ),
            takeaway = peak?.let { (start, value) ->
                createTakeaway(
                    R.string.factor_kp_index_takeaway_rising,
                    formatKpIndex(value),
                    timeLabelFormatter.formatShort(start),
                )
            },
        )
    }

    private fun createBlockStarts(now: Instant, forecast: KpIndexForecast): List<Instant> {
        val end = forecast.values.lastOrNull()?.timestamp ?: return emptyList()
        // Kp indexes are for three hours each, starting at midnight UTC
        val blockMillis = KP_INDEX_BLOCK.inWholeMilliseconds
        val first = Instant.fromEpochMilliseconds(now.toEpochMilliseconds() / blockMillis * blockMillis)
        return generateSequence(first) { it + KP_INDEX_BLOCK }.takeWhile { it <= end }.toList()
    }

    private fun findSufficientKpIndex(geomagLocation: GeomagLocation): Double? {
        val locationScore = geomagLocation.score()
        // Kp indexes come in thirds
        return (KP_INDEX_SCALE.first * 3..KP_INDEX_SCALE.last * 3)
            .map { it / 3.0 }
            .firstOrNull { value ->
                Chance.fromScore(activityScore(kpIndexScore(value), locationScore)) >= Chance.MEDIUM
            }
    }

    private fun kpIndexScore(value: Double): Score =
        KpIndex(value, Instant.DISTANT_PAST).score()

    private fun formatKpIndex(kpIndex: KpIndex): TextRef =
        TextRef.stringRes(R.string.factor_kp_index_value, kpIndexFormatter.format(kpIndex))

    private fun createDarknessOutlook(forecast: DarknessForecast, start: Instant): FactorOutlook? {
        val elevations = List((SUN_PATH_LENGTH / SUN_PATH_STEP).toInt() + 1) { index ->
            forecast.atTime(start + SUN_PATH_STEP * index)?.sunElevation
        }
        // Without the whole path there's no telling whether it gets dark
        if (elevations.any { it == null }) return null
        val sunElevations = elevations.filterNotNull()
        val end = start + SUN_PATH_LENGTH
        val hourLabels = generateSequence(start.startOfHour()) { it + 1.hours }
            .takeWhile { it <= end }
            .filter { it >= start && it.toLocalDateTime(time.timeZone()).hour % SUN_PATH_LABEL_HOURS == 0 }
            .map { hour ->
                FactorChart.SunPath.HourLabel(
                    position = ((hour - start) / SUN_PATH_LENGTH).toFloat(),
                    text = timeLabelFormatter.formatHour(hour),
                )
            }
            .toList()
        val darkness = findChanges(timesFrom(start, length = SUN_PATH_LENGTH, step = 10.minutes)) { time ->
            forecast.atTime(time)?.let { isDarkEnough(it) }
        }
        return FactorOutlook(
            chart = FactorChart.SunPath(
                elevations = sunElevations,
                hourLabels = hourLabels,
                darkEnoughElevation = darkEnoughElevation,
                note = when {
                    sunElevations.all { it < SUNRISE_ELEVATION } -> TextRef.stringRes(R.string.factor_darkness_polar_night)
                    sunElevations.all { it > SUNRISE_ELEVATION } -> TextRef.stringRes(R.string.factor_darkness_midnight_sun)
                    else -> null
                },
            ),
            takeaway = createDarknessTakeaway(darkness),
        )
    }

    private fun isDarkEnough(darkness: Darkness): Boolean =
        darkness.score().value >= DARK_ENOUGH_CHANCE

    private fun createDarknessTakeaway(darkness: Changes): Takeaway {
        val times = darkness.times.take(2).map { timeLabelFormatter.formatClockTime(it) }.toTypedArray()
        val text = if (darkness.isTrueAtStart == true) {
            when (times.size) {
                0 -> R.string.factor_darkness_outlook_always
                1 -> R.string.factor_darkness_outlook_until
                else -> R.string.factor_darkness_outlook_until_and_from
            }
        } else {
            when (times.size) {
                0 -> R.string.factor_darkness_outlook_never
                1 -> R.string.factor_darkness_outlook_from
                else -> R.string.factor_darkness_outlook_from_until
            }
        }
        return createTakeaway(text, *times)
    }

    private fun createGeomagLocationOutlook(location: GeomagLocation, isCurrentLocation: Boolean): FactorOutlook {
        val scores = LATITUDE_SCALE.associateWith { latitude ->
            GeomagLocation(latitude.toDouble()).score().value
        }
        return FactorOutlook(
            chart = FactorChart.Latitude(
                latitude = abs(location.latitude),
                scaleScores = scores.values.toList(),
                bestLatitude = scores.maxBy { it.value }.key,
                isCurrentLocation = isCurrentLocation,
            ),
        )
    }

    private fun Instant.startOfHour(): Instant {
        // Not all time zones are whole hours from UTC
        val local = toLocalDateTime(time.timeZone())
        return this - local.minute.minutes - (toEpochMilliseconds() % 60_000).milliseconds
    }

    private companion object {
        const val WEATHER_HOURS = 12
        val KP_INDEX_BLOCK = 3.hours

        /** Smaller rises than this aren't worth mentioning. */
        const val MIN_KP_INDEX_RISE = 0.5
        val SUN_PATH_LENGTH = 24.hours
        val SUN_PATH_STEP = 30.minutes
        const val SUN_PATH_LABEL_HOURS = 4
        const val DARK_ENOUGH_CHANCE = 0.5

        /** Below the horizon, since the sun is a disc and the atmosphere bends its light. */
        const val SUNRISE_ELEVATION = -0.8
    }
}

private fun createTakeaway(text: Int, vararg args: TextRef): Takeaway =
    Takeaway(TextRef.stringRes(text, *args), highlights = args.toList())

private val Darkness.sunElevation: Double get() = 90 - sunZenithAngle

package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import com.ioki.textref.TextRef
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import se.gustavkarlsson.skylight.android.core.common.Changes
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.util.TimeLabelFormatter
import se.gustavkarlsson.skylight.android.service.aurora.AuroraOutlook
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.service.darkness.DarknessOutlook
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.weather.WeatherOutlook
import javax.inject.Inject
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * What's ahead for each factor, as chart data and a takeaway. Null for a factor without an outlook.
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
 * Formats an [AuroraOutlook] into the charts and takeaways the screen draws. All labels and sentences live here.
 */
internal class FactorOutlookFormatter @Inject constructor(
    private val kpIndexFormatter: Formatter<KpIndex>,
    private val time: Time,
    private val timeLabelFormatter: TimeLabelFormatter,
) {
    fun format(outlook: AuroraOutlook, now: Instant, isCurrentLocation: Boolean): FactorOutlooks =
        FactorOutlooks(
            kpIndex = createKpIndexOutlook(outlook, now),
            geomagLocation = createGeomagLocationOutlook(outlook, isCurrentLocation),
            darkness = outlook.darkness?.let { createDarknessOutlook(it) },
            weather = outlook.weather?.let { createWeatherOutlook(it) },
        )

    private fun createKpIndexOutlook(outlook: AuroraOutlook, now: Instant): FactorOutlook {
        val kpIndex = outlook.kpIndex
        return FactorOutlook(
            chart = FactorChart.KpIndex(
                value = kpIndex.value,
                scale = kpIndex.scale.map { (value, score) -> value to score.value },
                sufficientValue = outlook.sufficientKp,
                sufficientText = outlook.sufficientKp
                    ?.let { TextRef.stringRes(R.string.factor_kp_index_sufficient, formatKpIndex(KpIndex(it, now))) }
                    ?: TextRef.stringRes(R.string.factor_kp_index_insufficient),
                blocks = kpIndex.blocks.map {
                    FactorChart.KpIndex.Block(value = it.value, score = it.score.value, isPast = it.isPast)
                },
                dayLabels = findDayStarts(now, kpIndex.blocks.map { it.time }, time.timeZone()).map { index ->
                    DayLabel(index, timeLabelFormatter.formatDay(kpIndex.blocks[index].time))
                },
            ),
            takeaway = kpIndex.risingPeak?.let {
                createTakeaway(
                    R.string.factor_kp_index_takeaway_rising,
                    formatKpIndex(KpIndex(it.value, now)),
                    timeLabelFormatter.formatShort(it.time, now),
                )
            },
        )
    }

    private fun createGeomagLocationOutlook(outlook: AuroraOutlook, isCurrentLocation: Boolean): FactorOutlook {
        val location = outlook.geomagLocation
        return FactorOutlook(
            chart = FactorChart.Latitude(
                latitude = location.latitude,
                scale = location.scale.map { (value, score) -> value to score.value },
                bestLatitude = location.bestLatitude,
                isCurrentLocation = isCurrentLocation,
            ),
        )
    }

    private fun createDarknessOutlook(outlook: DarknessOutlook): FactorOutlook {
        val start = outlook.elevations.first().time
        val end = outlook.elevations.last().time
        val hourLabels = generateSequence(start.startOfHour()) { it + 1.hours }
            .takeWhile { it <= end }
            .filter { it >= start && it.toLocalDateTime(time.timeZone()).hour % SUN_PATH_LABEL_HOURS == 0 }
            .map { hour ->
                FactorChart.SunPath.HourLabel(
                    position = ((hour - start) / (end - start)).toFloat(),
                    text = timeLabelFormatter.formatHour(hour),
                )
            }
            .toList()
        return FactorOutlook(
            chart = FactorChart.SunPath(
                elevations = outlook.elevations.map { it.elevation },
                hourLabels = hourLabels,
                darkEnoughElevation = outlook.darkEnoughElevation,
                note = when (outlook.note) {
                    DarknessOutlook.Note.POLAR_NIGHT -> TextRef.stringRes(R.string.factor_darkness_polar_night)
                    DarknessOutlook.Note.MIDNIGHT_SUN -> TextRef.stringRes(R.string.factor_darkness_midnight_sun)
                    null -> null
                },
            ),
            takeaway = createDarknessTakeaway(outlook.changes),
        )
    }

    private fun createWeatherOutlook(outlook: WeatherOutlook): FactorOutlook {
        val hours = outlook.hours.map { hour ->
            FactorChart.ClearSky.Hour(
                label = timeLabelFormatter.formatHour(hour.time),
                clearFraction = hour.clearFraction,
                score = hour.score.value,
            )
        }
        val firstHour = outlook.hours.first().time
        return FactorOutlook(
            chart = FactorChart.ClearSky(
                hours = hours,
                clearsAt = outlook.clearsAt
                    ?.let { ((it - firstHour) / 1.hours).toFloat() }
                    ?.takeIf { it <= hours.size },
            ),
            takeaway = outlook.clearsAt?.let {
                createTakeaway(R.string.factor_weather_takeaway_clearing, timeLabelFormatter.formatClockTime(it))
            },
        )
    }

    private fun formatKpIndex(kpIndex: KpIndex): TextRef =
        TextRef.stringRes(R.string.factor_kp_index_value, kpIndexFormatter.format(kpIndex))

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

    private fun Instant.startOfHour(): Instant {
        // Not all time zones are whole hours from UTC
        val local = toLocalDateTime(time.timeZone())
        return this - local.minute.minutes - (toEpochMilliseconds() % 60_000).milliseconds
    }

    private companion object {
        const val SUN_PATH_LABEL_HOURS = 4
    }
}

private fun createTakeaway(text: Int, vararg args: TextRef): Takeaway =
    Takeaway(TextRef.stringRes(text, *args), highlights = args.toList())

/**
 * Returns the indices in [times] (where null is [now]) that are the first of a new day in [timeZone].
 */
internal fun findDayStarts(now: Instant, times: List<Instant?>, timeZone: TimeZone): List<Int> {
    val dates = times.map { (it ?: now).toLocalDateTime(timeZone).date }
    return (1..dates.lastIndex).filter { dates[it] != dates[it - 1] }
}

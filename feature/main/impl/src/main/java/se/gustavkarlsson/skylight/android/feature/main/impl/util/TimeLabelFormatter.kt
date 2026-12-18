package se.gustavkarlsson.skylight.android.feature.main.impl.util

import com.ioki.textref.TextRef
import kotlinx.datetime.toJavaZoneId
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import java.time.ZonedDateTime
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/**
 * Formats the times of the time bar.
 */
internal class TimeLabelFormatter(
    private val time: Time,
    private val locale: () -> Locale,
) {
    @Inject
    constructor(time: Time) : this(time, Locale::getDefault)

    /**
     * Formats a time as its day and clock time relative to [now], such as "Tomorrow 22:30", or null as "Right now".
     */
    fun format(time: Instant?, now: Instant): TextRef =
        format(time, now, weekdayStyle = TextStyle.FULL, useTomorrow = true)

    /**
     * Like [format], but shorter: "Sun 22:30" for any day but today.
     */
    fun formatShort(time: Instant?, now: Instant): TextRef =
        format(time, now, weekdayStyle = TextStyle.SHORT, useTomorrow = false)

    /**
     * Formats the day of a time, such as "Sun".
     */
    fun formatDay(time: Instant): TextRef {
        return TextRef.string(time.toLocal().formatWeekday(TextStyle.SHORT, locale()))
    }

    /**
     * Formats only the clock time, such as "22:30".
     */
    fun formatClockTime(time: Instant): TextRef {
        val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale())
        return TextRef.string(formatter.format(time.toLocal()))
    }

    /**
     * Formats the hour of a time, such as "22" or "10 PM".
     */
    fun formatHour(time: Instant): TextRef {
        val locale = locale()
        val clockPattern = DateTimeFormatterBuilder
            .getLocalizedDateTimePattern(null, FormatStyle.SHORT, IsoChronology.INSTANCE, locale)
        val hourPattern = if ('H' in clockPattern) "HH" else "h a"
        return TextRef.string(DateTimeFormatter.ofPattern(hourPattern, locale).format(time.toLocal()))
    }

    private fun format(selectedTime: Instant?, now: Instant, weekdayStyle: TextStyle, useTomorrow: Boolean): TextRef {
        if (selectedTime == null) return TextRef.stringRes(R.string.right_now)
        val locale = locale()
        val dateTime = selectedTime.toLocal()
        val clockTime = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(dateTime)
        val days = dateTime.toLocalDate().toEpochDay() - now.toLocal().toLocalDate().toEpochDay()
        return when {
            days == 0L -> TextRef.stringRes(R.string.time_today, clockTime)
            days == 1L && useTomorrow -> TextRef.stringRes(R.string.time_tomorrow, clockTime)
            else -> TextRef.string("${dateTime.formatWeekday(weekdayStyle, locale)} $clockTime")
        }
    }

    private fun Instant.toLocal(): ZonedDateTime = toJavaInstant().atZone(time.timeZone().toJavaZoneId())

    private fun ZonedDateTime.formatWeekday(style: TextStyle, locale: Locale): String =
        dayOfWeek.getDisplayName(style, locale).replaceFirstChar { it.titlecase(locale) }
}

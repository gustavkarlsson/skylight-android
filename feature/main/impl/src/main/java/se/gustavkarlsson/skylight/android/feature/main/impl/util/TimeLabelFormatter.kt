package se.gustavkarlsson.skylight.android.feature.main.impl.util

import com.ioki.textref.TextRef
import kotlinx.datetime.toJavaZoneId
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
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
     * Formats a time as its day and clock time, such as "Tomorrow 22:30", or null as "Right now".
     */
    fun format(time: Instant?): TextRef = format(time, weekdayStyle = TextStyle.FULL, useTomorrow = true)

    /**
     * Like [format], but shorter: "Sun 22:30" for any day but today.
     */
    fun formatShort(time: Instant?): TextRef = format(time, weekdayStyle = TextStyle.SHORT, useTomorrow = false)

    /**
     * Formats the day of a time, such as "Sun".
     */
    fun formatDay(time: Instant): TextRef {
        val dateTime = time.toJavaInstant().atZone(this.time.timeZone().toJavaZoneId())
        return TextRef.string(dateTime.formatWeekday(TextStyle.SHORT, locale()))
    }

    private fun format(selectedTime: Instant?, weekdayStyle: TextStyle, useTomorrow: Boolean): TextRef {
        if (selectedTime == null) return TextRef.stringRes(R.string.right_now)
        val zone = time.timeZone().toJavaZoneId()
        val locale = locale()
        val dateTime = selectedTime.toJavaInstant().atZone(zone)
        val clockTime = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(dateTime)
        val days = dateTime.toLocalDate().toEpochDay() - time.now().toJavaInstant().atZone(zone).toLocalDate().toEpochDay()
        return when {
            days == 0L -> TextRef.stringRes(R.string.time_today, clockTime)
            days == 1L && useTomorrow -> TextRef.stringRes(R.string.time_tomorrow, clockTime)
            else -> TextRef.string("${dateTime.formatWeekday(weekdayStyle, locale)} $clockTime")
        }
    }

    private fun ZonedDateTime.formatWeekday(style: TextStyle, locale: Locale): String =
        dayOfWeek.getDisplayName(style, locale).replaceFirstChar { it.titlecase(locale) }
}

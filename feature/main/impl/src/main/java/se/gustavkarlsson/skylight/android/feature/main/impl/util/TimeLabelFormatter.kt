package se.gustavkarlsson.skylight.android.feature.main.impl.util

import com.ioki.textref.TextRef
import kotlinx.datetime.toJavaZoneId
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/**
 * Formats a selected time as "Right now", or as its day and clock time, such as "Tomorrow 22:30".
 */
internal class TimeLabelFormatter(
    private val time: Time,
    private val locale: () -> Locale,
) {
    @Inject
    constructor(time: Time) : this(time, Locale::getDefault)

    fun format(selectedTime: Instant?): TextRef {
        if (selectedTime == null) return TextRef.stringRes(R.string.right_now)
        val zone = time.timeZone().toJavaZoneId()
        val locale = locale()
        val dateTime = selectedTime.toJavaInstant().atZone(zone)
        val clockTime = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(dateTime)
        val days = dateTime.toLocalDate().toEpochDay() - time.now().toJavaInstant().atZone(zone).toLocalDate().toEpochDay()
        return when (days) {
            0L -> TextRef.stringRes(R.string.time_today, clockTime)
            1L -> TextRef.stringRes(R.string.time_tomorrow, clockTime)
            else -> {
                val weekday = dateTime.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
                    .replaceFirstChar { it.titlecase(locale) }
                TextRef.string("$weekday $clockTime")
            }
        }
    }
}

package se.gustavkarlsson.skylight.android.feature.debugmenu.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toJavaZoneId
import kotlinx.datetime.toLocalDateTime
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.debugmenu.impl.location.LocationMode
import se.gustavkarlsson.skylight.android.feature.debugmenu.impl.location.LocationOverride
import se.gustavkarlsson.skylight.android.feature.debugmenu.impl.time.TimeOverride
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant

@HiltViewModel
internal class DebugMenuViewModel @Inject constructor(
    private val navigator: Navigator,
    private val time: Time,
    private val timeOverride: TimeOverride,
    private val locationOverride: LocationOverride,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    private val pickerStep = MutableStateFlow<PickerStep?>(null)

    val state: StateFlow<ViewState> =
        combine(timeOverride.instant, pickerStep, locationOverride.mode, ::buildViewState)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(),
                buildViewState(timeOverride.instant.value, pickerStep.value, locationOverride.mode.value),
            )

    private fun buildViewState(overrideInstant: Instant?, step: PickerStep?, locationMode: LocationMode) = ViewState(
        timeOverrideEnabled = overrideInstant != null,
        timeOverrideText = formatTimeOverride(overrideInstant),
        timePicker = step?.toTimePickerState(),
        onTimeOverrideToggled = ::onTimeOverrideToggled,
        onSetTimeOverrideClicked = if (overrideInstant != null) ::onSetTimeOverrideClicked else null,
        locationModeOptions = LocationMode.entries.map { mode ->
            LocationModeOption(mode = mode, label = mode.label(), selected = mode == locationMode)
        },
        onLocationModeSelected = ::onLocationModeSelected,
        onBackClicked = ::onBackClicked,
    )

    private fun formatTimeOverride(instant: Instant?): TextRef {
        if (instant == null) return TextRef.stringRes(R.string.debug_menu_time_real)
        val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(Locale.getDefault())
        val dateTime = instant.toJavaInstant().atZone(time.timeZone().toJavaZoneId())
        return TextRef.string(formatter.format(dateTime))
    }

    private fun LocationMode.label(): TextRef = when (this) {
        LocationMode.Real -> TextRef.stringRes(R.string.debug_menu_location_real)
        LocationMode.Slow -> TextRef.stringRes(R.string.debug_menu_location_slow)
        LocationMode.Failing -> TextRef.stringRes(R.string.debug_menu_location_failing)
    }

    private fun PickerStep.toTimePickerState(): TimePickerState = when (this) {
        is PickerStep.PickingDate -> TimePickerState.PickDate(
            initialDateUtcMillis = initial.date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
            onDatePicked = ::onDatePicked,
            onDismissed = ::onPickerDismissed,
        )
        is PickerStep.PickingTime -> TimePickerState.PickTime(
            initialHour = initial.hour,
            initialMinute = initial.minute,
            onTimePicked = ::onTimePicked,
            onDismissed = ::onPickerDismissed,
        )
    }

    private fun onTimeOverrideToggled(enabled: Boolean) {
        timeOverride.set(if (enabled) time.now() else null)
    }

    private fun onSetTimeOverrideClicked() {
        val start = time.now().toLocalDateTime(time.timeZone())
        pickerStep.value = PickerStep.PickingDate(start)
    }

    private fun onDatePicked(utcMillis: Long) {
        val step = pickerStep.value as? PickerStep.PickingDate ?: return
        val date = Instant.fromEpochMilliseconds(utcMillis).toLocalDateTime(TimeZone.UTC).date
        pickerStep.value = PickerStep.PickingTime(date, step.initial.time)
    }

    private fun onTimePicked(hour: Int, minute: Int) {
        val step = pickerStep.value as? PickerStep.PickingTime ?: return
        val dateTime = LocalDateTime(step.date, LocalTime(hour, minute))
        timeOverride.set(dateTime.toInstant(time.timeZone()))
        pickerStep.value = null
    }

    private fun onPickerDismissed() {
        pickerStep.value = null
    }

    private fun onLocationModeSelected(mode: LocationMode) {
        locationOverride.set(mode)
    }

    private fun onBackClicked() = navigator.closeScreen()
}

private sealed interface PickerStep {
    data class PickingDate(val initial: LocalDateTime) : PickerStep
    data class PickingTime(val date: LocalDate, val initial: LocalTime) : PickerStep
}

@Immutable
internal data class ViewState(
    val timeOverrideEnabled: Boolean,
    val timeOverrideText: TextRef,
    val timePicker: TimePickerState?,
    val onTimeOverrideToggled: (enabled: Boolean) -> Unit,
    val onSetTimeOverrideClicked: (() -> Unit)?,
    val locationModeOptions: List<LocationModeOption>,
    val onLocationModeSelected: (LocationMode) -> Unit,
    val onBackClicked: () -> Unit,
)

@Immutable
internal data class LocationModeOption(
    val mode: LocationMode,
    val label: TextRef,
    val selected: Boolean,
)

/**
 * The open step of the time override picker: first a date, then a time of day.
 */
@Immutable
internal sealed interface TimePickerState {
    val onDismissed: () -> Unit

    /**
     * Picking the date. Dates are UTC-midnight milliseconds, as Material's date picker uses.
     */
    @Immutable
    data class PickDate(
        val initialDateUtcMillis: Long,
        val onDatePicked: (utcMillis: Long) -> Unit,
        override val onDismissed: () -> Unit,
    ) : TimePickerState

    @Immutable
    data class PickTime(
        val initialHour: Int,
        val initialMinute: Int,
        val onTimePicked: (hour: Int, minute: Int) -> Unit,
        override val onDismissed: () -> Unit,
    ) : TimePickerState
}

package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import android.app.Activity
import androidx.fragment.app.FragmentActivity
import androidx.annotation.DrawableRes
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import kotlin.time.Instant

internal sealed interface ViewState {
    object Loading : ViewState

    data class Ready(
        val appBar: AppBarState,
        val content: ContentState,
    ) : ViewState

    sealed interface RequiresBackgroundLocationPermission : ViewState {
        data class UseDialog(
            val description: TextRef,
        ) : RequiresBackgroundLocationPermission

        data class UseAppSettings(
            val description: TextRef,
        ) : RequiresBackgroundLocationPermission
    }
}

internal data class AppBarState(val title: TextRef)

internal sealed interface ContentState {
    data class PlaceSelected(
        val chanceText: TextRef,
        /**
         * The combined aurora score (0..1), or null while it's unknown.
         */
        val score: Double?,
        /**
         * The selected time, such as "Today 23:00" or "Right now".
         */
        val timeText: TextRef,
        val errorBannerData: BannerData?,
        val notificationsButtonState: ToggleButtonState,
        val factorItems: List<FactorItem>,
        val factorDetails: FactorDetailsState,
        val timeSlider: TimeSliderState,
        val onNotificationClickedEvent: Event,
    ) : ContentState

    sealed interface RequiresLocationPermission : ContentState {
        object UseDialog : RequiresLocationPermission
        object UseAppSettings : RequiresLocationPermission
    }

    object RequiresLocationService : ContentState
}

internal data class BannerData(
    val message: TextRef,
    val buttonText: TextRef,
    @get:DrawableRes val icon: Int,
    val buttonEvent: Event,
)

/**
 * A time bar over [times], where null is now.
 */
internal data class TimeSliderState(
    val times: List<Instant?>,
    val selectedIndex: Int,
    val label: TextRef,
    /**
     * The aurora score (0..1) at each of [times], or null where it's unknown.
     */
    val scores: List<Double?>,
    /**
     * The index in [times] with the best score, or null if no time has any score.
     */
    val bestIndex: Int?,
    val dayLabels: List<DayLabel>,
) {
    /**
     * Selects the time before the selected one, or null if it's the first.
     */
    val selectEarlier: Event.SelectTime? get() = selectIndex(selectedIndex - 1)

    /**
     * Selects the time after the selected one, or null if it's the last.
     */
    val selectLater: Event.SelectTime? get() = selectIndex(selectedIndex + 1)

    /**
     * Goes back to now, or null if it's already selected.
     */
    val selectNow: Event.SelectTime? get() = if (selectedIndex != 0) selectIndex(0) else null

    private fun selectIndex(index: Int): Event.SelectTime? =
        if (index in times.indices) Event.SelectTime(times[index]) else null
}

/**
 * The name of a day that starts at [index] in [TimeSliderState.times].
 */
internal data class DayLabel(val index: Int, val text: TextRef)

internal data class FactorItem(
    val factor: Factor,
    val title: TextRef,
    val valueText: TextRef,
    /**
     * The value for the factor's details, which can be more exact than [valueText].
     */
    val detailedValueText: TextRef,
    /**
     * What the value is and when it applies, such as "cloud cover · Today 23:00", or null if there is no value.
     */
    val valueContextText: TextRef?,
    /**
     * What the value means for seeing the aurora, or why there is none.
     */
    val takeaway: Takeaway,
    /**
     * Null if there is nothing to show, such as while the forecast is missing.
     */
    val chart: FactorChart?,
    val descriptionText: TextRef,
    /**
     * The factor's own score (0..1), or null while loading or after an error.
     */
    val score: Double?,
    /**
     * Why the factor could not be loaded, or null if there was no error.
     */
    val errorText: TextRef?,
)

/**
 * @property highlights The parts of [text] to highlight, such as times and values.
 */
internal data class Takeaway(val text: TextRef, val highlights: List<TextRef> = emptyList())

internal sealed interface Event {
    data class SetNotifications(val place: Place, val enabled: Boolean) : Event
    data class RequestLocationPermission(val activity: FragmentActivity) : Event
    data class ResolveLocationSettings(val activity: Activity) : Event
    data class SelectPlace(val placeId: PlaceId) : Event

    /**
     * Null selects now.
     */
    data class SelectTime(val time: Instant?) : Event

    /**
     * Null selects no factor.
     */
    data class SelectFactor(val factor: Factor?) : Event
    object OpenPlaceSelect : Event
    object RefreshLocationPermission : Event
    object TurnOffCurrentLocationNotifications : Event
    object Noop : Event
}

package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import android.app.Activity
import androidx.compose.runtime.Immutable
import androidx.fragment.app.FragmentActivity
import androidx.annotation.DrawableRes
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import kotlin.time.Instant

@Immutable
internal sealed interface ViewState {
    object Loading : ViewState

    @Immutable
    data class Ready(
        val appBar: AppBarState,
        val content: ContentState,
        val onOpenPlaceSelect: () -> Unit,
        val onRequestLocationPermission: (FragmentActivity) -> Unit,
        val onResolveLocationSettings: (Activity) -> Unit,
    ) : ViewState

    sealed interface RequiresBackgroundLocationPermission : ViewState {
        @Immutable
        data class UseDialog(
            val description: TextRef,
            val onTurnOffNotifications: () -> Unit,
        ) : RequiresBackgroundLocationPermission

        @Immutable
        data class UseAppSettings(
            val description: TextRef,
            val onTurnOffNotifications: () -> Unit,
        ) : RequiresBackgroundLocationPermission
    }
}

internal data class AppBarState(val title: TextRef)

@Immutable
internal sealed interface ContentState {
    @Immutable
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
        val onNotificationClicked: () -> Unit,
        val onSelectFactor: (Factor) -> Unit,
        val onCloseFactorDetails: () -> Unit,
    ) : ContentState

    sealed interface RequiresLocationPermission : ContentState {
        object UseDialog : RequiresLocationPermission
        object UseAppSettings : RequiresLocationPermission
    }

    object RequiresLocationService : ContentState
}

@Immutable
internal data class BannerData(
    val message: TextRef,
    val buttonText: TextRef,
    @get:DrawableRes val icon: Int,
    val onButtonClicked: () -> Unit,
)

/**
 * A time bar over [times], where null is now.
 */
@Immutable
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
    val onSelectTime: (Instant?) -> Unit,
    /**
     * Selects the time before the selected one, or null if it's the first.
     */
    val onSelectEarlier: (() -> Unit)?,
    /**
     * Selects the time after the selected one, or null if it's the last.
     */
    val onSelectLater: (() -> Unit)?,
    /**
     * Goes back to now, or null if it's already selected.
     */
    val onSelectNow: (() -> Unit)?,
)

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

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
        val chanceLevelText: TextRef,
        val errorBannerData: BannerData?,
        val notificationsButtonState: ToggleButtonState,
        val factorItems: List<FactorItem>,
        val selectedFactor: Factor?,
        val timeSlider: TimeSliderState?,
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
 * A slider over [times], where null is now.
 */
internal data class TimeSliderState(
    val times: List<Instant?>,
    val selectedIndex: Int,
    val label: TextRef,
    /**
     * The aurora chance (0..1) at each of [times], or null where it's unknown.
     */
    val chances: List<Double?>,
    /**
     * The index in [times] with the best chance, or null if no time has any chance.
     */
    val bestIndex: Int?,
)

internal data class FactorItem(
    val factor: Factor,
    val title: TextRef,
    val valueText: TextRef,
    val descriptionText: TextRef,
    /**
     * The factor's own chance (0..1), or null while loading or after an error.
     */
    val chance: Double?,
    /**
     * Why the factor could not be loaded, or null if there was no error.
     */
    val errorText: TextRef?,
)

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
    object RefreshLocationPermission : Event
    object TurnOffCurrentLocationNotifications : Event
    object Noop : Event
}

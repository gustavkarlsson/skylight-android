package se.gustavkarlsson.skylight.android.feature.main.viewmodel

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.lib.places.Place
import se.gustavkarlsson.skylight.android.lib.ui.compose.ToggleButtonState
import kotlin.time.Instant

internal sealed interface ViewState {
    object Loading : ViewState

    data class Ready(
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

// FIXME Inline into Ready
internal sealed interface ContentState {
    val dialog: DialogData?

    sealed interface PlaceVisible : ContentState {
        data object Loading : PlaceVisible {
            override val dialog: Nothing? = null
        }

        data object Retry : PlaceVisible {
            override val dialog: Nothing? = null
        }

        data class Success(
            val chanceLevelText: TextRef,
            val notificationsButtonState: ToggleButtonState,
            val factorItems: List<FactorItem>,
            val onNotificationClickedEvent: Event,
            val timeText: TextRef,
            val timeSliderData: TimeSliderData,
        ) : ContentState {
            override val dialog: Nothing? = null
        }
    }

    sealed interface RequiresLocationPermission : ContentState {
        override val dialog: Nothing? get() = null

        object UseDialog : RequiresLocationPermission
        object UseAppSettings : RequiresLocationPermission
    }

    object RequiresLocationService : ContentState {
        override val dialog: Nothing? = null
    }
}

internal data class TimeSliderData(
    val range: ClosedRange<Instant>,
    val value: Instant,
)

internal data class DialogData(
    val text: TextRef,
    val dismissEvent: Event,
    val confirmData: ButtonData,
    val cancelData: ButtonData,
)

internal data class ButtonData(
    val text: TextRef,
    val event: Event,
)

internal data class FactorItem(
    val title: TextRef,
    val valueText: TextRef,
    val descriptionText: TextRef,
    val valueTextColor: ColorScheme.() -> Color,
    val progress: Double?,
    val errorText: TextRef?,
)

internal sealed interface Event {
    data class SetNotifications(val place: Place, val enabled: Boolean) : Event
    data class ResolveLocationSettings(val activity: Activity) : Event
    data class SelectTime(val time: Instant) : Event
    object RefreshLocationPermission : Event
    object TurnOffCurrentLocationNotifications : Event
    object Noop : Event
}

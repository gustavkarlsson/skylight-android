package se.gustavkarlsson.skylight.android.feature.main.viewmodel

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.lib.places.Place
import kotlin.time.Instant

internal sealed interface ViewState {
    object Loading : ViewState

    sealed interface Ready : ViewState {
        val dialog: DialogData?

        sealed interface PlaceVisible : Ready {
            data object Loading : PlaceVisible {
                override val dialog: Nothing? = null
            }

            data object Retry : PlaceVisible {
                override val dialog: Nothing? = null
            }

            data class Success(
                val place: PlaceData,
                val auroraChance: AuroraChanceData,
                val clouds: FactorData,
                val darkness: FactorData,
                val kpIndex: FactorData,
                val timeSliderData: TimeSliderData,
            ) : Ready {
                override val dialog: Nothing? = null
            }
        }

        sealed interface RequiresLocationPermission :
            Ready {
            override val dialog: Nothing? get() = null

            object UseDialog : RequiresLocationPermission
            object UseAppSettings : RequiresLocationPermission
        }

        object RequiresLocationService : Ready {
            override val dialog: Nothing? = null
        }
    }

    sealed interface RequiresBackgroundLocationPermission : ViewState {
        data class UseDialog(
            val description: TextRef,
        ) : RequiresBackgroundLocationPermission

        data class UseAppSettings(
            val description: TextRef,
        ) : RequiresBackgroundLocationPermission
    }
}

internal data class PlaceData(val name: TextRef)

internal data class AuroraChanceData(
    val progressStack: List<Float>,
    val percentage: TextRef,
    val text: TextRef,
)

internal data class FactorData(
    val progress: Float,
    val text: TextRef,
)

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

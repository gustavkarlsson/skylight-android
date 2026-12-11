package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import android.app.Activity
import androidx.compose.ui.graphics.Color
import androidx.annotation.DrawableRes
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.common.R
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SearchFieldState
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightColors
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

internal sealed interface AppBarState {
    data class PlaceSelected(val title: TextRef) : AppBarState
    data class Searching(val query: String) : AppBarState
}

internal sealed interface ContentState {
    val dialog: DialogData?

    data class PlaceSelected(
        val chanceLevelText: TextRef,
        val errorBannerData: BannerData?,
        val notificationsButtonState: ToggleButtonState,
        val factorItems: List<FactorItem>,
        val timeSlider: TimeSliderState?,
        val onNotificationClickedEvent: Event,
    ) : ContentState {
        override val dialog: Nothing? = null
    }

    sealed interface Searching : ContentState {
        data class Ok(
            val searchResults: List<SearchResult>,
            override val dialog: DialogData?,
        ) : Searching

        data class Error(val text: TextRef) : Searching {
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

internal data class BannerData(
    val message: TextRef,
    val buttonText: TextRef,
    @get:DrawableRes val icon: Int,
    val buttonEvent: Event,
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

/**
 * A slider over [times], where null is now.
 */
internal data class TimeSliderState(
    val times: List<Instant?>,
    val selectedIndex: Int,
    val label: TextRef,
)

internal data class FactorItem(
    val title: TextRef,
    val valueText: TextRef,
    val descriptionText: TextRef,
    val valueTextColor: SkylightColors.() -> Color,
    val progress: Double?,
    val errorText: TextRef?,
)

internal sealed interface SearchResult {
    val title: TextRef
    val subtitle: TextRef?
    @get:DrawableRes val icon: Int
    @get:DrawableRes val trailingIcon: Int?
    val selected: Boolean
    val clickEvent: Event
    val longClickEvent: Event?

    sealed interface Known : SearchResult {
        data class Current(
            val name: String?,
            override val selected: Boolean,
            private val notifications: Boolean,
        ) : Known {
            override val title: TextRef
                get() {
                    return if (name != null) {
                        TextRef.string(name)
                    } else {
                        TextRef.stringRes(R.string.your_location)
                    }
                }
            override val subtitle: TextRef?
                get() {
                    return if (name != null) {
                        TextRef.stringRes(R.string.your_location)
                    } else {
                        null
                    }
                }
            override val icon: Int = SkylightIcons.MyLocation
            override @get:DrawableRes val trailingIcon: Int?
                get() = if (notifications) {
                    SkylightIcons.NotificationsFilled
                } else {
                    null
                }
            override val clickEvent: Event get() = Event.ClickSearchResult(this)
            override val longClickEvent: Nothing? = null
        }

        data class Saved(
            val place: Place.Saved,
            override val selected: Boolean,
            private val notifications: Boolean,
        ) : Known {
            override val title: TextRef get() = TextRef.string(place.name)
            override val subtitle: Nothing? = null
            override @get:DrawableRes val icon: Int = SkylightIcons.History
            override @get:DrawableRes val trailingIcon: Int?
                get() = if (notifications) {
                    SkylightIcons.NotificationsFilled
                } else {
                    null
                }
            override val clickEvent: Event get() = Event.ClickSearchResult(this)
            override val longClickEvent: Event get() = Event.LongClickSearchResult(this)
        }
    }

    data class New(
        val name: String,
        val details: String,
        val location: Location,
    ) : SearchResult {
        override val title: TextRef get() = TextRef.string(name)
        override val subtitle: TextRef get() = TextRef.string(details)
        override @get:DrawableRes val icon: Int = SkylightIcons.Search
        override val trailingIcon: Nothing? = null
        override val selected: Boolean = false
        override val clickEvent: Event get() = Event.ClickSearchResult(this)
        override val longClickEvent: Nothing? = null
    }
}

internal sealed interface Event {
    data class SetNotifications(val place: Place, val enabled: Boolean) : Event
    data class SearchChanged(val state: SearchFieldState) : Event
    data class ClickSearchResult(val result: SearchResult) : Event
    data class LongClickSearchResult(val result: SearchResult) : Event
    data class DeletePlace(val place: Place.Saved) : Event
    data class ResolveLocationSettings(val activity: Activity) : Event
    data class SelectPlace(val placeId: PlaceId) : Event

    /**
     * Null selects now.
     */
    data class SelectTime(val time: Instant?) : Event
    object CancelPlaceDeletion : Event
    object RefreshLocationPermission : Event
    object TurnOffCurrentLocationNotifications : Event
    object Noop : Event
}

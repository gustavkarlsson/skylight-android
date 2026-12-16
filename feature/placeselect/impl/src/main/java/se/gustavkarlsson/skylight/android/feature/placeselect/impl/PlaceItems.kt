package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import androidx.annotation.DrawableRes
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId

internal data class PlaceItem(
    val place: Place,
    val title: TextRef,
    val subtitle: TextRef?,
    @get:DrawableRes val icon: Int,
    val selected: Boolean,
    val notifications: Boolean,
    val chance: ChanceSummary?,
)

/**
 * The chance label and the score that colours it, ready to render.
 */
internal data class ChanceSummary(
    val text: TextRef,
    val score: Double,
    val limitingFactorText: TextRef?,
)

/**
 * Your location first, then saved places with the most recently used first.
 *
 * @param currentLocationName the reverse geocoded name of your location, or null if unknown
 * @param chances the current aurora chance per place, or null entries where it isn't known yet
 */
internal fun createPlaceItems(
    places: List<Place>,
    selectedPlaceId: PlaceId?,
    notificationPlaceIds: Set<PlaceId>,
    currentLocationName: String?,
    chances: Map<PlaceId, ChanceSummary?> = emptyMap(),
): List<PlaceItem> {
    val current = PlaceItem(
        place = Place.Current,
        title = currentLocationName?.let(TextRef::string) ?: TextRef.stringRes(CoreR.string.your_location),
        subtitle = currentLocationName?.let { TextRef.stringRes(CoreR.string.your_location) },
        icon = SkylightIcons.MyLocation,
        selected = selectedPlaceId == PlaceId.Current,
        notifications = PlaceId.Current in notificationPlaceIds,
        chance = chances[PlaceId.Current],
    )
    val saved = places
        .filterIsInstance<Place.Saved>()
        .sortedBy { it.sortOrder }
        .map { place ->
            PlaceItem(
                place = place,
                title = TextRef.string(place.name),
                subtitle = null,
                icon = SkylightIcons.LocationOn,
                selected = selectedPlaceId == place.id,
                notifications = place.id in notificationPlaceIds,
                chance = chances[place.id],
            )
        }
    return listOf(current) + saved
}

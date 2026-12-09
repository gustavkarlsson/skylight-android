package se.gustavkarlsson.skylight.android.feature.background.impl.notifications

import com.ioki.textref.TextRef
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.feature.background.impl.R
import se.gustavkarlsson.skylight.android.service.places.Place

internal class NotificationFormatter @Inject constructor(
    private val chanceLevelFormatter: Formatter<ChanceLevel>,
) : Formatter<Notification> {
    override fun format(value: Notification): TextRef {
        val lines = formatLines(value)
        val string = lines.joinToString("\n") { "%s" }
        return TextRef.string(string, *lines)
    }

    private fun formatLines(value: Notification): Array<TextRef> =
        value.placesWithChance
            .sortedWith(comparator)
            .map {
                val chanceText = chanceLevelFormatter.format(it.chanceLevel)
                when (it.place) {
                    Place.Current -> TextRef.stringRes(R.string.x_at_your_current_location, chanceText)
                    is Place.Saved -> TextRef.stringRes(R.string.x_in_y, chanceText, it.place.name)
                }
            }.toTypedArray()
}

private val comparator =
    compareBy(::placeTypeComparable)
        .thenByDescending { it.chanceLevel }

private fun placeTypeComparable(placeWithChance: PlaceWithChance) =
    when (placeWithChance.place) {
        Place.Current -> 1
        is Place.Saved -> 2
    }

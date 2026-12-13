package se.gustavkarlsson.skylight.android.feature.background.impl.notifications

import arrow.core.NonEmptyList
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.places.Place
import kotlin.time.Instant

internal data class Notification(
    val placesWithChance: NonEmptyList<PlaceWithChance>,
    val timestamp: Instant,
)

internal data class PlaceWithChance(val place: Place, val chance: Chance)

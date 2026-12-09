package se.gustavkarlsson.skylight.android.feature.background.impl.persistence

import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import kotlin.time.Instant

internal data class NotificationRecord(
    val data: Set<PlaceIdWithChance>,
    val timestamp: Instant,
)

internal data class PlaceIdWithChance(val id: PlaceId, val chanceLevel: ChanceLevel)

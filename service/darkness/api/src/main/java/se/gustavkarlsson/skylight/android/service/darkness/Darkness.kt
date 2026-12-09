package se.gustavkarlsson.skylight.android.service.darkness

import kotlin.time.Instant

public data class Darkness(
    val sunZenithAngle: Double,
    val timestamp: Instant,
)

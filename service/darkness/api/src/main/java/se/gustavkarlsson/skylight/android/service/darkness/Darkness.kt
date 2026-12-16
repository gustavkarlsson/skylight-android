package se.gustavkarlsson.skylight.android.service.darkness

import se.gustavkarlsson.skylight.android.core.common.Timestamped
import kotlin.time.Instant

public data class Darkness(
    val sunZenithAngle: Double,
    override val timestamp: Instant,
) : Timestamped

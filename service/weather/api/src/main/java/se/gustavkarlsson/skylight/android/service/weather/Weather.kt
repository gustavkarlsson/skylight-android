package se.gustavkarlsson.skylight.android.service.weather

import se.gustavkarlsson.skylight.android.core.common.Timestamped
import kotlin.time.Instant

public data class Weather(
    val cloudPercentage: Int, // Validate/coerce
    override val timestamp: Instant,
) : Timestamped

package se.gustavkarlsson.skylight.android.service.kpindex

import se.gustavkarlsson.skylight.android.core.common.Timestamped
import kotlin.time.Instant

public data class KpIndex(
    val value: Double,
    override val timestamp: Instant,
) : Timestamped

package se.gustavkarlsson.skylight.android.service.places

import se.gustavkarlsson.skylight.android.core.location.Location
import kotlin.time.Instant

public sealed interface Place {
    public val id: PlaceId

    public object Current : Place {
        override val id: PlaceId.Current = PlaceId.Current
    }

    public data class Saved(
        override val id: PlaceId.Saved,
        val name: String,
        val location: Location,
        val lastChanged: Instant,
    ) : Place
}

public val Place.savedLocation: Location?
    get() = when (this) {
        Place.Current -> null
        is Place.Saved -> location
    }

public sealed interface PlaceId {
    public val value: Long

    public object Current : PlaceId {
        override val value: Long = -1
    }

    public data class Saved(override val value: Long) : PlaceId {
        init {
            require(value >= 0) { "Saved place ID:s must be non-negative: $value" }
        }
    }

    public companion object {
        public fun fromLong(longId: Long): PlaceId {
            return when (longId) {
                Current.value -> Current
                else -> Saved(longId)
            }
        }
    }
}

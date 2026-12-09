package se.gustavkarlsson.skylight.android.lib.time

import kotlinx.datetime.TimeZone
import kotlin.time.Instant

public interface Time {
    public fun now(): Instant
    public fun timeZone(): TimeZone
}

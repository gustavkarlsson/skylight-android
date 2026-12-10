package se.gustavkarlsson.skylight.android.core.navigation

import android.os.Parcelable
import java.util.UUID
import kotlinx.parcelize.Parcelize

/**
 * A navigation destination: a parcelable key, declared in the api module of the feature that owns it.
 * The feature's impl module draws it with a [ScreenRenderer].
 *
 * Implementations take [screenId] as their last constructor parameter, defaulting to [ScreenId.generate], so
 * every instance gets its own state and services, even when its arguments equal another instance's.
 */
public interface Screen : Parcelable {
    public val screenId: ScreenId

    @Parcelize
    @JvmInline
    public value class ScreenId(public val value: String) : Parcelable {
        public companion object {
            public fun generate(): ScreenId = ScreenId(UUID.randomUUID().toString())
        }
    }
}

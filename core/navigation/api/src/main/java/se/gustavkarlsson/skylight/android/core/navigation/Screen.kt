package se.gustavkarlsson.skylight.android.core.navigation

import android.os.Parcelable

/**
 * A navigation destination: a parcelable key, declared in the api module of the feature that owns it.
 * The feature's impl module draws it with a [ScreenRenderer].
 */
public interface Screen : Parcelable {
    public val scopeStart: String? get() = null
}

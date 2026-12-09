package se.gustavkarlsson.skylight.android.core.common

import javax.inject.Scope

/**
 * Scope of [ScreenViewModelComponent]: one instance per built component, which is one per screen view model.
 */
@Scope
@Retention(AnnotationRetention.BINARY)
public annotation class ViewModelScope

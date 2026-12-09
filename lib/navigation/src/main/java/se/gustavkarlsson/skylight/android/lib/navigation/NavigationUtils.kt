package se.gustavkarlsson.skylight.android.lib.navigation

import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface NavigationEntryPoint {
    val navigator: Navigator
    val screens: Screens
}

private val Context.navigationEntryPoint: NavigationEntryPoint
    get() = EntryPointAccessors.fromApplication(this)

public val Context.navigator: Navigator get() = navigationEntryPoint.navigator

public val Context.screens: Screens get() = navigationEntryPoint.screens

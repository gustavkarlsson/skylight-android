package se.gustavkarlsson.skylight.android.feature.main

import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Screen

@Parcelize
public data object MainScreen : Screen {
    override val scopeStart: String get() = "main"
}

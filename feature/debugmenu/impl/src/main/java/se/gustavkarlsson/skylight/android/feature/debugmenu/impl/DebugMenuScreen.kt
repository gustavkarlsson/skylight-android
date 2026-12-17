package se.gustavkarlsson.skylight.android.feature.debugmenu.impl

import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId

@Parcelize
internal data class DebugMenuScreen(
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen

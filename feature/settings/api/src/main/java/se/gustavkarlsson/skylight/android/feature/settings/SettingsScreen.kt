package se.gustavkarlsson.skylight.android.feature.settings

import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId

@Parcelize
public data class SettingsScreen(
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen

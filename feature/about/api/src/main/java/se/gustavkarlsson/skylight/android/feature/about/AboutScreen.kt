package se.gustavkarlsson.skylight.android.feature.about

import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId

@Parcelize
public data class AboutScreen(
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen

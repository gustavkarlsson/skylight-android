package se.gustavkarlsson.skylight.android.feature.placeselect

import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId

/**
 * Lists the places to choose from. Choosing one selects it and closes this screen.
 */
@Parcelize
public data class PlaceSelectScreen(
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen

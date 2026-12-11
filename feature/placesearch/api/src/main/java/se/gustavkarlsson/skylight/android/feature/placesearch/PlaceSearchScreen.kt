package se.gustavkarlsson.skylight.android.feature.placesearch

import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId

/**
 * Finds a new place on a map. Saving it selects it and closes this screen, and the place select screen below it.
 */
@Parcelize
public data class PlaceSearchScreen(
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen

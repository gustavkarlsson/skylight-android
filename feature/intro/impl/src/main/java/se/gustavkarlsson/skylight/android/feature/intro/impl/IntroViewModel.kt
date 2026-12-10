package se.gustavkarlsson.skylight.android.feature.intro.impl

import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.ViewModelScope
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.runversion.RunVersionManager
import se.gustavkarlsson.skylight.android.core.ui.CoroutineScopedService

@ViewModelScope
internal class IntroViewModel @Inject constructor(
    private val versionManager: RunVersionManager,
    private val navigator: Navigator,
) : CoroutineScopedService() {
    fun registerScreenSeen(target: List<Screen>) {
        scope.launch {
            versionManager.signalRunCompleted()
            navigator.setBackstack(target)
        }
    }
}

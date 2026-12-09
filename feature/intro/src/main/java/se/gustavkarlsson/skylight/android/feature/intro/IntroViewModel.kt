package se.gustavkarlsson.skylight.android.feature.intro

import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.lib.navigation.Backstack
import se.gustavkarlsson.skylight.android.lib.navigation.Navigator
import se.gustavkarlsson.skylight.android.lib.runversion.RunVersionManager
import se.gustavkarlsson.skylight.android.lib.ui.CoroutineScopedService

@ViewModelScope
internal class IntroViewModel @Inject constructor(
    private val versionManager: RunVersionManager,
    private val navigator: Navigator,
) : CoroutineScopedService() {
    fun registerScreenSeen(target: Backstack) {
        scope.launch {
            versionManager.signalRunCompleted()
            navigator.setBackstack(target)
        }
    }
}

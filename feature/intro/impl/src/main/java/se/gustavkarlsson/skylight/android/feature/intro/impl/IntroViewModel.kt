package se.gustavkarlsson.skylight.android.feature.intro.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.runversion.RunVersionManager
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen

@HiltViewModel
internal class IntroViewModel @Inject constructor(
    private val versionManager: RunVersionManager,
    private val navigator: Navigator,
) : ViewModel() {
    fun registerScreenSeen(target: List<Screen>) {
        viewModelScope.launch {
            versionManager.signalRunCompleted()
            navigator.setBackstack(target)
        }
    }

    fun onPrivacyPolicyClicked() = navigator.goTo(PrivacyPolicyScreen())
}

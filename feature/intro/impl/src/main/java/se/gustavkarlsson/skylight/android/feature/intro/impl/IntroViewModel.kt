package se.gustavkarlsson.skylight.android.feature.intro.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack
import se.gustavkarlsson.skylight.android.core.runversion.RunVersionManager
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen

@HiltViewModel(assistedFactory = IntroViewModel.Factory::class)
internal class IntroViewModel @AssistedInject constructor(
    @Assisted private val screen: IntroScreen,
    private val versionManager: RunVersionManager,
    private val navigator: Navigator,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    @AssistedFactory
    internal interface Factory {
        fun create(screen: IntroScreen): IntroViewModel
    }

    val state = ViewState(
        onContinueClicked = ::onContinueClicked,
        onPrivacyPolicyClicked = ::onPrivacyPolicyClicked,
    )

    private fun onContinueClicked() {
        viewModelScope.launch {
            versionManager.signalRunCompleted()
            navigator.setBackstack(screen.target)
        }
    }

    private fun onPrivacyPolicyClicked() = navigator.goTo(PrivacyPolicyScreen())
}

@Immutable
internal data class ViewState(
    val onContinueClicked: () -> Unit,
    val onPrivacyPolicyClicked: () -> Unit,
)

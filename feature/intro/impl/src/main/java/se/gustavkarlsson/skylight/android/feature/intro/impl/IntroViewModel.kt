package se.gustavkarlsson.skylight.android.feature.intro.impl

import androidx.lifecycle.ViewModel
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
    @Assisted screen: IntroScreen,
    private val versionManager: RunVersionManager,
    private val navigator: Navigator,
) : ViewModel() {

    @AssistedFactory
    internal interface Factory {
        fun create(screen: IntroScreen): IntroViewModel
    }

    private val onContinueClicked: () -> Unit = {
        viewModelScope.launch {
            versionManager.signalRunCompleted()
            navigator.setBackstack(screen.target)
        }
    }
    private val onPrivacyPolicyClicked: () -> Unit = { navigator.goTo(PrivacyPolicyScreen()) }

    val state = ViewState(
        onContinueClicked = onContinueClicked,
        onPrivacyPolicyClicked = onPrivacyPolicyClicked,
    )
}

internal data class ViewState(
    val onContinueClicked: () -> Unit,
    val onPrivacyPolicyClicked: () -> Unit,
)

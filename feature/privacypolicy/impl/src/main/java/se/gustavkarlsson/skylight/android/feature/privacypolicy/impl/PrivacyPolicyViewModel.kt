package se.gustavkarlsson.skylight.android.feature.privacypolicy.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen

@HiltViewModel
internal class PrivacyPolicyViewModel @Inject constructor(
    private val navigator: Navigator,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    val state = ViewState(
        onBackClicked = ::onBackClicked,
    )

    private fun onBackClicked() = navigator.closeScreen()
}

@Immutable
internal data class ViewState(
    val onBackClicked: () -> Unit,
)

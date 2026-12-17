package se.gustavkarlsson.skylight.android.feature.about.impl

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.VersionCode
import se.gustavkarlsson.skylight.android.core.common.VersionName
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen

@HiltViewModel
internal class AboutViewModel @Inject constructor(
    @VersionCode versionCode: Int,
    @VersionName versionName: String,
    private val navigator: Navigator,
) : ViewModel() {

    private val onBackClicked: () -> Unit = { navigator.closeScreen() }

    val state = ViewState(
        versionName = versionName,
        versionCode = versionCode,
        showVersionCode = BuildConfig.DEVELOP,
        onBackClicked = onBackClicked,
    )
}

internal data class ViewState(
    val versionName: String,
    val versionCode: Int,
    val showVersionCode: Boolean,
    val onBackClicked: () -> Unit,
)

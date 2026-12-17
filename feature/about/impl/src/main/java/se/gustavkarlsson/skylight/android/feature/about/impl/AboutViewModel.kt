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
    @VersionCode val versionCode: Int,
    @VersionName val versionName: String,
    private val navigator: Navigator,
) : ViewModel() {
    val showVersionCode: Boolean = BuildConfig.DEVELOP

    fun onBackClicked() = navigator.closeScreen()
}

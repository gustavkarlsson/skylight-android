package se.gustavkarlsson.skylight.android.feature.settings.impl

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import se.gustavkarlsson.skylight.android.core.common.ScreenViewModelComponent

@EntryPoint
@InstallIn(ScreenViewModelComponent::class)
internal interface SettingsViewModelEntryPoint {
    val settingsViewModel: SettingsViewModel
}

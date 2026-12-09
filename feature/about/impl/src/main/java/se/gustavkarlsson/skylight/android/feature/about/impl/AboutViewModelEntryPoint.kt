package se.gustavkarlsson.skylight.android.feature.about.impl

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import se.gustavkarlsson.skylight.android.core.common.ScreenViewModelComponent

@EntryPoint
@InstallIn(ScreenViewModelComponent::class)
internal interface AboutViewModelEntryPoint {
    val aboutViewModel: AboutViewModel
}

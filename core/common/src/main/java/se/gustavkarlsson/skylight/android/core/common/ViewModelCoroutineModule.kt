package se.gustavkarlsson.skylight.android.core.common

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(ViewModelComponent::class)
internal object ViewModelCoroutineModule {
    /**
     * Passed to the `ViewModel(viewModelScope)` constructor, which makes it the view model's
     * `viewModelScope` and cancels it when the view model is cleared.
     */
    @Provides
    @ViewModelScoped
    @VM
    fun viewModelScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
}

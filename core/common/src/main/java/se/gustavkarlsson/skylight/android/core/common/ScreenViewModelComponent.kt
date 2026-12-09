package se.gustavkarlsson.skylight.android.core.common

import android.content.Context
import dagger.hilt.DefineComponent
import dagger.hilt.EntryPoint
import dagger.hilt.EntryPoints
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * A short-lived Hilt component, built once per screen view model, so bindings annotated with [ViewModelScope] are
 * shared within a single view model's object graph. Install a feature's view model `@EntryPoint` in this component
 * and get it with [createViewModelEntryPoint].
 */
@ViewModelScope
@DefineComponent(parent = SingletonComponent::class)
public interface ScreenViewModelComponent {
    @DefineComponent.Builder
    public interface Builder {
        public fun build(): ScreenViewModelComponent
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface ScreenViewModelComponentBuilderEntryPoint {
    fun screenViewModelComponentBuilder(): ScreenViewModelComponent.Builder
}

/**
 * Builds a new [ScreenViewModelComponent] and returns its entry point of type [T].
 */
public inline fun <reified T : Any> Context.createViewModelEntryPoint(): T =
    createViewModelEntryPoint(T::class.java)

public fun <T : Any> Context.createViewModelEntryPoint(entryPoint: Class<T>): T {
    val component = EntryPointAccessors
        .fromApplication<ScreenViewModelComponentBuilderEntryPoint>(this)
        .screenViewModelComponentBuilder()
        .build()
    return EntryPoints.get(component, entryPoint)
}

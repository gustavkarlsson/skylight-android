package se.gustavkarlsson.skylight.android.lib.permissions

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import me.tatarka.inject.annotations.Scope
import se.gustavkarlsson.skylight.android.core.CoreComponent
import kotlin.annotation.AnnotationTarget.CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION
import kotlin.annotation.AnnotationTarget.PROPERTY_GETTER

@Component
@PermissionsScope
public abstract class PermissionsComponent internal constructor(
    @Component internal val coreComponent: CoreComponent,
) {

    public abstract val permissionChecker: PermissionChecker

    public abstract val permissionRequester: PermissionRequester

    @Provides
    internal fun permissionChecker(impl: PermissionManager): PermissionChecker = impl

    @Provides
    internal fun permissionRequester(impl: PermissionManager): PermissionRequester = impl

    public companion object {
        public val instance: PermissionsComponent = PermissionsComponent::class.create(
            coreComponent = CoreComponent.instance,
        )
    }
}

@Scope
@Target(CLASS, FUNCTION, PROPERTY_GETTER)
internal annotation class PermissionsScope

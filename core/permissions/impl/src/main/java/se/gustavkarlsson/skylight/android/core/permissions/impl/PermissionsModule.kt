package se.gustavkarlsson.skylight.android.core.permissions.impl

import se.gustavkarlsson.skylight.android.core.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.core.permissions.PermissionRequester

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface PermissionsModule {
    @Binds
    fun permissionChecker(impl: PermissionManager): PermissionChecker

    @Binds
    fun permissionRequester(impl: PermissionManager): PermissionRequester
}

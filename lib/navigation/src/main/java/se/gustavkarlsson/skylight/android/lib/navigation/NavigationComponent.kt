package se.gustavkarlsson.skylight.android.lib.navigation

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import me.tatarka.inject.annotations.Scope
import kotlin.annotation.AnnotationTarget.CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION
import kotlin.annotation.AnnotationTarget.PROPERTY_GETTER

@Component
@NavigationScope
public abstract class NavigationComponent internal constructor(
    @get:Provides public val screens: Screens,
    @get:Provides internal val navigationOverrides: Set<NavigationOverride>,
) {

    public abstract val navigator: Navigator

    @Provides
    internal fun provideNavigator(impl: DefaultNavigator): Navigator = impl

    @Provides
    internal fun provideDefaultScreen(screens: Screens): Screen = screens.main

    public companion object {
        public lateinit var instance: NavigationComponent
    }
}

@Scope
@Target(CLASS, FUNCTION, PROPERTY_GETTER)
internal annotation class NavigationScope

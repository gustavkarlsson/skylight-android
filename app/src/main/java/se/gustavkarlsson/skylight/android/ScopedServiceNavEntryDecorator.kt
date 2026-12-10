package se.gustavkarlsson.skylight.android

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntryDecorator
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.scopedservice.LocalServiceTag
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceClearer
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceTag

/**
 * Gives each entry a [ServiceTag] derived from its content key, and clears the services registered with it
 * once the entry has been popped (after any exit animation or predictive back gesture has completed).
 *
 * TODO Replace with the ViewModel store decorator when moving from scoped services to ViewModels
 */
@Composable
internal fun rememberScopedServiceNavEntryDecorator(serviceClearer: ServiceClearer): NavEntryDecorator<Screen> =
    remember(serviceClearer) {
        NavEntryDecorator(
            onPop = { contentKey -> serviceClearer.clear(listOf(contentKey.toServiceTag())) },
            decorate = { entry ->
                CompositionLocalProvider(LocalServiceTag provides entry.contentKey.toServiceTag()) {
                    entry.Content()
                }
            },
        )
    }

private fun Any.toServiceTag(): ServiceTag = ServiceTag(toString())

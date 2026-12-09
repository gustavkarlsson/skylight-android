package se.gustavkarlsson.skylight.android.lib.kpindex

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.entities.Loadable

public interface KpIndexProvider {
    public suspend fun get(fresh: Boolean = false): KpIndexResult
    public fun stream(): Flow<Loadable<KpIndexResult>>
}

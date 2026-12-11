package se.gustavkarlsson.skylight.android.service.kpindex

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable

public interface KpIndexForecastProvider {
    public suspend fun get(fresh: Boolean = false): KpIndexForecastResult
    public fun stream(): Flow<Loadable<KpIndexForecastResult>>
}

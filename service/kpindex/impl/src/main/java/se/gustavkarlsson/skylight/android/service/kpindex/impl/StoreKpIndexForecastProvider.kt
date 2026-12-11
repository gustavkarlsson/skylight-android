package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecastProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecastResult

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import org.mobilenativefoundation.store.store5.Store
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo

internal class StoreKpIndexForecastProvider(private val store: Store<Unit, KpIndexForecast>) : KpIndexForecastProvider {

    override suspend fun get(fresh: Boolean): KpIndexForecastResult {
        val result = store.getResult(fresh)
        logInfo { "Provided Kp index forecast: $result" }
        return result
    }

    override fun stream(): Flow<Loadable<KpIndexForecastResult>> =
        store.streamResults()
            .onEach { logInfo { "Streamed Kp index forecast: $it" } }
}

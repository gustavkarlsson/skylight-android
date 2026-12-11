package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexResult

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import org.mobilenativefoundation.store.store5.Store
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo

internal class StoreKpIndexProvider(private val store: Store<Unit, KpIndex>) : KpIndexProvider {

    override suspend fun get(fresh: Boolean): KpIndexResult {
        val result = store.getResult(fresh)
        logInfo { "Provided Kp index: $result" }
        return result
    }

    override fun stream(): Flow<Loadable<KpIndexResult>> =
        store.streamResults()
            .onEach { logInfo { "Streamed Kp index: $it" } }
}

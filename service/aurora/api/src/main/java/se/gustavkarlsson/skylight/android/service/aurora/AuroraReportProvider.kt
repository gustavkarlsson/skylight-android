package se.gustavkarlsson.skylight.android.service.aurora

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.location.Location

public interface AuroraReportProvider {
    /**
     * Returns null if any factor failed to load.
     */
    public suspend fun get(location: Location): CompleteAuroraReport?
    public fun stream(location: Location?): Flow<LoadableAuroraReport>
}

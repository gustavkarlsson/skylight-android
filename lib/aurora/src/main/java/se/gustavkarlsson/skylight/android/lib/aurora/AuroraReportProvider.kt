package se.gustavkarlsson.skylight.android.lib.aurora

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.lib.location.Location

public interface AuroraReportProvider {
    public suspend fun get(location: Location): CompleteAuroraReport
    public fun stream(location: Location?): Flow<LoadableAuroraReport>
}

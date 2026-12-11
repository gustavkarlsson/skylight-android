package se.gustavkarlsson.skylight.android.service.aurora

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.location.Location

public interface AuroraForecastReportProvider {
    /**
     * Streams forecasts for [location], with the current values of each factor merged in.
     */
    public fun stream(location: Location): Flow<LoadableAuroraForecastReport>
}

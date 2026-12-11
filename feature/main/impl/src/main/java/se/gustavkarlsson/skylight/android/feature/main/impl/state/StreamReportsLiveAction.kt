package se.gustavkarlsson.skylight.android.feature.main.impl.state

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.core.common.utils.throttleLatest
import se.gustavkarlsson.skylight.android.service.aurora.AuroraReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.AuroraForecastReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraForecastReport
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.places.Place
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class StreamReportsLiveAction(
    private val auroraReportProvider: AuroraReportProvider,
    private val auroraForecastReportProvider: AuroraForecastReportProvider,
    private val throttleDuration: Duration,
    private val stayAlive: Duration,
) : Action<State> {

    @Inject
    constructor(
        auroraReportProvider: AuroraReportProvider,
        auroraForecastReportProvider: AuroraForecastReportProvider,
    ) : this(
        auroraReportProvider = auroraReportProvider,
        auroraForecastReportProvider = auroraForecastReportProvider,
        throttleDuration = 500.milliseconds,
        stayAlive = 1000.milliseconds,
    )

    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        stateFlow
            .isLive()
            .flatMapLatest { live ->
                if (live) {
                    stateFlow.reports()
                } else {
                    emptyFlow()
                }
            }
            .throttleLatest(throttleDuration)
            .collectLatest { (report, forecastReport) ->
                stateFlow.update(report, forecastReport)
            }
    }

    private fun AtomicStateFlow<State>.isLive(): Flow<Boolean> =
        storeSubscriberCount
            .mapLatest { count ->
                val live = count > 0
                if (!live) {
                    delay(stayAlive)
                }
                live
            }
            .distinctUntilChanged()

    private fun Flow<State>.reports(): Flow<Pair<LoadableAuroraReport, LoadableAuroraForecastReport?>> =
        selectedPlaceLocations()
            .flatMapLatest { location ->
                if (location == null) {
                    auroraReportProvider.stream(null).map { report -> report to null }
                } else {
                    combine(
                        auroraReportProvider.stream(location),
                        auroraForecastReportProvider.stream(location),
                    ) { report, forecastReport -> report to forecastReport }
                }
            }

    private fun Flow<State>.selectedPlaceLocations(): Flow<Location?> =
        map { state ->
            when (val selectedPlace = state.selectedPlace) {
                null -> null
                Place.Current -> state.currentLocation.getOrNull()?.getOrNull() // TODO don't ignore location errors?
                is Place.Saved -> selectedPlace.location
            }
        }.distinctUntilChanged()

    private suspend fun AtomicStateFlow<State>.update(
        report: LoadableAuroraReport,
        forecastReport: LoadableAuroraForecastReport?,
    ) {
        update {
            when (this) {
                is State.Loading -> copy(selectedAuroraReport = report, selectedForecastReport = forecastReport)
                is State.Ready -> copy(selectedAuroraReport = report, selectedForecastReport = forecastReport)
            }
        }
    }
}

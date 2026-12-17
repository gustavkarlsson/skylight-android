package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import androidx.annotation.StringRes
import arrow.core.Either
import com.ioki.textref.TextRef
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State
import se.gustavkarlsson.skylight.android.service.aurora.AuroraEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.AuroraOutlook
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.ScoreTimeline
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexError
import se.gustavkarlsson.skylight.android.core.location.LocationServiceStatus
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherError
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import arrow.core.right
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.util.TimeLabelFormatter
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import kotlin.time.Instant

internal class MainViewStateMapper @Inject constructor(
    private val auroraEvaluator: AuroraEvaluator,
    private val chanceFormatter: Formatter<Chance>,
    private val darknessFormatter: Formatter<Darkness>,
    private val geomagLocationFormatter: Formatter<GeomagLocation>,
    private val kpIndexFormatter: Formatter<KpIndex>,
    private val weatherFormatter: Formatter<Weather>,
    @BackgroundLocationName private val backgroundLocationName: String,
    private val time: Time,
    private val timeLabelFormatter: TimeLabelFormatter,
    private val factorOutlookFormatter: FactorOutlookFormatter,
) {

    fun map(state: State, callbacks: ViewStateCallbacks): ViewState = createViewState(state, callbacks)

    private fun createViewState(state: State, callbacks: ViewStateCallbacks): ViewState {
        return when (state) {
            is State.Loading -> ViewState.Loading
            is State.Ready -> createNonLoadingState(state, callbacks)
        }
    }

    private fun createNonLoadingState(state: State.Ready, callbacks: ViewStateCallbacks): ViewState {
        val requiresBackgroundLocationPermission = PlaceId.Current in state.settings.placeIdsWithNotification
        val hasLocationPermission = state.permissions[Permission.Location] == Access.Granted
        val hasBackgroundPermission = state.permissions[Permission.BackgroundLocation] == Access.Granted
        return if (hasLocationPermission && requiresBackgroundLocationPermission && !hasBackgroundPermission) {
            if (state.permissions[Permission.BackgroundLocation] == Access.DeniedForever) {
                val description = TextRef.stringRes(
                    R.string.background_location_permission_denied_forever_message,
                    backgroundLocationName,
                )
                ViewState.RequiresBackgroundLocationPermission.UseAppSettings(description, callbacks.onTurnOffNotifications)
            } else {
                val description = TextRef.stringRes(
                    R.string.background_location_permission_required_message,
                    backgroundLocationName,
                )
                ViewState.RequiresBackgroundLocationPermission.UseDialog(description, callbacks.onTurnOffNotifications)
            }
        } else {
            ViewState.Ready(
                appBar = createToolbarState(state),
                content = createContent(state, callbacks),
                onOpenPlaceSelect = callbacks.onOpenPlaceSelect,
                onRequestLocationPermission = callbacks.onRequestLocationPermission,
                onResolveLocationSettings = callbacks.onResolveLocationSettings,
            )
        }
    }

    private fun createToolbarState(state: State.Ready): AppBarState {
        val title = when (val selectedPlace = state.selectedPlace) {
            Place.Current -> {
                val name = createCurrentLocationDisplayName(state)
                if (name != null) {
                    TextRef.string(name)
                } else {
                    TextRef.stringRes(CoreR.string.your_location)
                }
            }
            is Place.Saved -> TextRef.string(selectedPlace.name)
        }
        return AppBarState(title)
    }

    private fun createContent(state: State.Ready, callbacks: ViewStateCallbacks): ContentState {
        val currentSelected = state.selectedPlace == Place.Current
        val locationServiceEnabled = state.locationServiceStatus == LocationServiceStatus.Enabled
        val locationAccess = state.permissions[Permission.Location]
        return when {
            currentSelected && !locationServiceEnabled -> {
                ContentState.RequiresLocationService
            }
            currentSelected && locationAccess == Access.Denied -> {
                ContentState.RequiresLocationPermission.UseDialog
            }
            currentSelected && locationAccess == Access.DeniedForever -> {
                ContentState.RequiresLocationPermission.UseAppSettings
            }
            else -> {
                createSelectedPlaceContent(state, callbacks)
            }
        }
    }

    private fun createSelectedPlaceContent(state: State.Ready, callbacks: ViewStateCallbacks): ContentState.PlaceSelected {
        val now = time.now()
        val forecast = state.selectedForecastReport?.toAuroraForecastReport()
        val current = state.selectedAuroraReport.toCompleteAuroraReport()
        val outlook = current?.let { auroraEvaluator.outlook(it, forecast, state.selectedTime, now) }
        val selectedTime = outlook?.selectedTime
        val report = selectedTime?.let { forecast?.atTime(it) }?.toLoadable()
            ?: state.selectedAuroraReport
        val timeText = timeLabelFormatter.format(selectedTime)
        return ContentState.PlaceSelected(
            chanceText = createChanceText(outlook?.combined),
            score = outlook?.combined?.score?.value,
            timeText = timeText,
            errorBannerData = createErrorBannerData(state, callbacks),
            notificationsButtonState = createNotificationButtonState(state),
            factorItems = createFactorItems(
                report = report,
                outlook = outlook,
                now = now,
                isCurrentLocation = state.selectedPlace == Place.Current,
                timeText = timeText,
            ),
            factorDetails = FactorDetailsState(
                limitingFactor = outlook?.combined?.limitingFactor,
                openFactor = state.selectedFactor,
            ),
            timeSlider = createTimeSliderState(outlook?.timeline ?: UNKNOWN_TIMELINE, now, timeText, callbacks),
            onNotificationClicked = callbacks.onNotificationClicked,
            onSelectFactor = callbacks.onSelectFactor,
            onCloseFactorDetails = callbacks.onCloseFactorDetails,
        )
    }

    private fun CompleteAuroraReport.toLoadable(): LoadableAuroraReport =
        LoadableAuroraReport(
            location = location,
            kpIndex = Loaded(kpIndex.right()),
            geomagLocation = Loaded(geomagLocation),
            darkness = Loaded(darkness),
            weather = Loaded(weather.right()),
        )

    private fun createChanceText(combinedScore: CombinedScore?): TextRef =
        if (combinedScore == null) {
            TextRef.stringRes(R.string.chance_unknown)
        } else {
            chanceFormatter.format(combinedScore.chance)
        }

    private fun createErrorBannerData(state: State.Ready, callbacks: ViewStateCallbacks): BannerData? {
        val needsBackgroundLocation = PlaceId.Current in state.settings.placeIdsWithNotification
        val backgroundLocationDeniedSomehow = when (state.permissions[Permission.BackgroundLocation]) {
            Access.Denied, Access.DeniedForever -> true
            Access.Granted -> false
        }
        return when {
            needsBackgroundLocation && backgroundLocationDeniedSomehow -> {
                BannerData(
                    TextRef.stringRes(R.string.banner_location_permission_issue),
                    TextRef.stringRes(R.string.fix),
                    SkylightIcons.Warning,
                    callbacks.onSelectCurrentPlace,
                )
            }
            state.selectedPlace != Place.Current -> null
            else -> null
        }
    }

    private fun createNotificationButtonState(state: State.Ready): ToggleButtonState {
        val notificationChecked = state.selectedPlace.id in state.settings.placeIdsWithNotification
        return ToggleButtonState.Enabled(notificationChecked)
    }

    private fun createFactorItems(
        report: LoadableAuroraReport,
        outlook: AuroraOutlook?,
        now: Instant,
        isCurrentLocation: Boolean,
        timeText: TextRef,
    ): List<FactorItem> {
        val outlooks = outlook?.let { factorOutlookFormatter.format(it, now, isCurrentLocation) }
        return listOf(
            createKpIndexItem(report, outlooks?.kpIndex, outlook?.factorScores?.kpIndex, timeText),
            createGeomagLocationItem(report, outlooks?.geomagLocation, outlook?.factorScores?.geomagLocation),
            createDarknessItem(report, outlooks?.darkness, outlook?.factorScores?.darkness, timeText),
            createWeatherItem(report, outlooks?.weather, outlook?.factorScores?.weather, timeText),
        )
    }

    private fun createKpIndexItem(
        report: LoadableAuroraReport,
        outlook: FactorOutlook?,
        score: Score?,
        timeText: TextRef,
    ): FactorItem =
        createFactorItem(
            factor = Factor.KP_INDEX,
            result = report.kpIndex,
            score = score,
            outlook = outlook,
            formatter = { kpIndex -> TextRef.stringRes(R.string.factor_kp_index_value, kpIndexFormatter.format(kpIndex)) },
            contextText = TextRef.stringRes(R.string.factor_kp_index_context, timeText),
            errorFormatter = { error ->
                val text = when (error) {
                    KpIndexError.Connectivity -> R.string.cause_connectivity
                    KpIndexError.ServerResponse -> R.string.cause_server_response
                    KpIndexError.Unknown -> R.string.cause_unknown
                }
                TextRef.stringRes(text)
            },
        )

    private fun createGeomagLocationItem(
        report: LoadableAuroraReport,
        outlook: FactorOutlook?,
        score: Score?,
    ): FactorItem =
        createFactorItem(
            factor = Factor.GEOMAG_LOCATION,
            result = report.geomagLocation,
            score = score,
            outlook = outlook,
            formatter = geomagLocationFormatter,
            contextText = TextRef.stringRes(R.string.factor_geomag_location_context),
        )

    private fun createDarknessItem(
        report: LoadableAuroraReport,
        outlook: FactorOutlook?,
        score: Score?,
        timeText: TextRef,
    ): FactorItem =
        createFactorItem(
            factor = Factor.DARKNESS,
            result = report.darkness,
            score = score,
            outlook = outlook,
            formatter = darknessFormatter,
            contextText = TextRef.stringRes(R.string.factor_darkness_context, timeText),
        )

    private fun createWeatherItem(
        report: LoadableAuroraReport,
        outlook: FactorOutlook?,
        score: Score?,
        timeText: TextRef,
    ): FactorItem =
        createFactorItem(
            factor = Factor.WEATHER,
            result = report.weather,
            score = score,
            outlook = outlook,
            formatter = weatherFormatter,
            detailedFormatter = { weather ->
                TextRef.stringRes(R.string.factor_weather_detailed_value, weather.cloudPercentage)
            },
            contextText = TextRef.stringRes(R.string.factor_weather_context, timeText),
            errorFormatter = { error ->
                val text = when (error) {
                    WeatherError.Connectivity -> R.string.cause_connectivity
                    WeatherError.ServerResponse -> R.string.cause_server_response
                    WeatherError.Unknown -> R.string.cause_unknown
                }
                TextRef.stringRes(text)
            },
        )

    private fun createTimeSliderState(
        timeline: ScoreTimeline,
        now: Instant,
        timeText: TextRef,
        callbacks: ViewStateCallbacks,
    ): TimeSliderState {
        val times = timeline.entries.map { it.time }
        val selectedIndex = timeline.selectedIndex
        return TimeSliderState(
            times = times,
            selectedIndex = selectedIndex,
            label = timeText,
            scores = timeline.entries.map { it.score?.value },
            bestIndex = timeline.bestIndex,
            dayLabels = findDayStarts(now, times, time.timeZone()).map { index ->
                DayLabel(index, timeLabelFormatter.formatDay(timeline.entries[index].time ?: now))
            },
            onSelectTime = callbacks.onSelectTime,
            onSelectEarlier = if (selectedIndex > 0) {
                { callbacks.onSelectTime(times[selectedIndex - 1]) }
            } else {
                null
            },
            onSelectLater = if (selectedIndex < times.lastIndex) {
                { callbacks.onSelectTime(times[selectedIndex + 1]) }
            } else {
                null
            },
            onSelectNow = if (selectedIndex != 0) {
                { callbacks.onSelectTime(null) }
            } else {
                null
            },
        )
    }

    private fun createCurrentLocationDisplayName(state: State): String? {
        return state.currentLocationName
            .flatMap { result ->
                result.getOrNone()
            }
            .getOrNull()
    }

    private fun <T : Any> createFactorItem(
        factor: Factor,
        result: Loadable<T>,
        score: Score?,
        outlook: FactorOutlook?,
        formatter: Formatter<T>,
        contextText: TextRef,
    ): FactorItem =
        createFactorItem<Nothing, T>(
            factor = factor,
            result = result.map { it.right() },
            score = score,
            outlook = outlook,
            formatter = formatter,
            contextText = contextText,
            errorFormatter = { error -> error },
        )

    private fun <L, R> createFactorItem(
        factor: Factor,
        result: Loadable<Either<L, R>>,
        score: Score?,
        outlook: FactorOutlook?,
        formatter: Formatter<R>,
        contextText: TextRef,
        errorFormatter: Formatter<L>,
        detailedFormatter: Formatter<R> = formatter,
    ): FactorItem {
        val value = result.getOrNull()
        val errorText = value?.leftOrNull()?.let { errorFormatter.format(it) }
        fun format(formatter: Formatter<R>): TextRef = when (value) {
            null -> TextRef.string("…")
            is Either.Left -> TextRef.string("?")
            is Either.Right -> formatter.format(value.value)
        }
        return FactorItem(
            factor = factor,
            title = TextRef.stringRes(factor.title),
            valueText = format(formatter),
            detailedValueText = format(detailedFormatter),
            valueContextText = contextText.takeIf { score != null },
            takeaway = when {
                errorText != null -> Takeaway(errorText)
                score == null -> Takeaway(TextRef.stringRes(R.string.factor_loading))
                else -> outlook?.takeaway ?: Takeaway(TextRef.stringRes(factor.takeaway(score)))
            },
            chart = outlook?.chart,
            descriptionText = TextRef.stringRes(factor.description),
            score = score?.value,
            errorText = errorText,
        )
    }
}

/** Shown until there is an outlook, so that the time bar doesn't come and go. */
private val UNKNOWN_TIMELINE = ScoreTimeline(
    entries = listOf(ScoreTimeline.Entry(time = null, score = null)),
    selectedIndex = 0,
    bestIndex = null,
)

@get:StringRes
private val Factor.title: Int
    get() = when (this) {
        Factor.KP_INDEX -> R.string.factor_kp_index_title
        Factor.GEOMAG_LOCATION -> R.string.factor_geomag_location_title
        Factor.DARKNESS -> R.string.factor_darkness_title
        Factor.WEATHER -> R.string.factor_weather_title
    }

@get:StringRes
private val Factor.description: Int
    get() = when (this) {
        Factor.KP_INDEX -> R.string.factor_kp_index_desc
        Factor.GEOMAG_LOCATION -> R.string.factor_geomag_location_desc
        Factor.DARKNESS -> R.string.factor_darkness_desc
        Factor.WEATHER -> R.string.factor_weather_desc
    }

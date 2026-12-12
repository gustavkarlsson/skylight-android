package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import androidx.annotation.StringRes
import arrow.core.Either
import com.ioki.textref.TextRef
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State
import se.gustavkarlsson.skylight.android.service.aurora.AuroraChance
import se.gustavkarlsson.skylight.android.service.aurora.AuroraChanceEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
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

internal class StateToViewStateMapper @Inject constructor(
    private val auroraChanceEvaluator: AuroraChanceEvaluator,
    private val chanceLevelFormatter: Formatter<ChanceLevel>,
    private val darknessChanceEvaluator: ChanceEvaluator<Darkness>,
    private val darknessFormatter: Formatter<Darkness>,
    private val geomagLocationChanceEvaluator: ChanceEvaluator<GeomagLocation>,
    private val geomagLocationFormatter: Formatter<GeomagLocation>,
    private val kpIndexChanceEvaluator: ChanceEvaluator<KpIndex>,
    private val kpIndexFormatter: Formatter<KpIndex>,
    private val weatherChanceEvaluator: ChanceEvaluator<Weather>,
    private val weatherFormatter: Formatter<Weather>,
    @BackgroundLocationName private val backgroundLocationName: String,
    private val time: Time,
    private val timeLabelFormatter: TimeLabelFormatter,
    private val factorOutlookMapper: FactorOutlookMapper,
) {

    fun map(state: State): ViewState = createViewState(state)

    private fun createViewState(state: State): ViewState {
        return when (state) {
            is State.Loading -> ViewState.Loading
            is State.Ready -> createNonLoadingState(state)
        }
    }

    private fun createNonLoadingState(state: State.Ready): ViewState {
        val requiresBackgroundLocationPermission = PlaceId.Current in state.settings.placeIdsWithNotification
        val hasLocationPermission = state.permissions[Permission.Location] == Access.Granted
        val hasBackgroundPermission = state.permissions[Permission.BackgroundLocation] == Access.Granted
        return if (hasLocationPermission && requiresBackgroundLocationPermission && !hasBackgroundPermission) {
            if (state.permissions[Permission.BackgroundLocation] == Access.DeniedForever) {
                val description = TextRef.stringRes(
                    R.string.background_location_permission_denied_forever_message,
                    backgroundLocationName,
                )
                ViewState.RequiresBackgroundLocationPermission.UseAppSettings(description)
            } else {
                val description = TextRef.stringRes(
                    R.string.background_location_permission_required_message,
                    backgroundLocationName,
                )
                ViewState.RequiresBackgroundLocationPermission.UseDialog(description)
            }
        } else {
            ViewState.Ready(
                appBar = createToolbarState(state),
                content = createContent(state),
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

    private fun createContent(state: State.Ready): ContentState {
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
                createSelectedPlaceContent(state)
            }
        }
    }

    private fun createSelectedPlaceContent(state: State.Ready): ContentState.PlaceSelected {
        val now = time.now()
        val forecastReport = state.selectedForecastReport?.toAuroraForecastReport()
        val timeSlider = forecastReport?.timeRange?.let { range ->
            createTimeSlider(now = now, selectedTime = state.selectedTime, range = range)
        }
        val selectedTime = timeSlider?.selectedTime
        val report = selectedTime?.let { forecastReport.atTime(it) }?.toLoadable()
            ?: state.selectedAuroraReport
        val auroraChance = report.toCompleteAuroraReport()?.let { auroraChanceEvaluator.evaluate(it) }
        val timeText = timeLabelFormatter.format(selectedTime)
        return ContentState.PlaceSelected(
            chanceLevelText = createChanceLevelText(auroraChance),
            errorBannerData = createErrorBannerData(state),
            notificationsButtonState = createNotificationButtonState(state),
            factorItems = createFactorItems(
                report = report,
                outlooks = factorOutlookMapper.map(
                    report = report,
                    forecastReport = state.selectedForecastReport,
                    selectedTime = selectedTime ?: now,
                    now = now,
                    isCurrentLocation = state.selectedPlace == Place.Current,
                ),
                timeText = timeText,
            ),
            factorSheet = FactorSheetState(
                limitingFactor = auroraChance?.limitingFactor,
                openFactor = state.selectedFactor,
            ),
            timeSlider = timeSlider?.let { slider ->
                val chanceTimeline = createChanceTimeline(slider.times) { time ->
                    val reportAtTime = if (time == null) {
                        state.selectedAuroraReport.toCompleteAuroraReport()
                    } else {
                        forecastReport.atTime(time)
                    }
                    reportAtTime?.let { auroraChanceEvaluator.evaluate(it).chance }
                }
                TimeSliderState(
                    times = slider.times,
                    selectedIndex = slider.selectedIndex,
                    label = timeText,
                    chances = chanceTimeline.chances.map { it?.value },
                    bestIndex = chanceTimeline.bestIndex,
                    bestLabel = chanceTimeline.bestIndex?.let { index ->
                        TextRef.stringRes(R.string.time_best, timeLabelFormatter.formatShort(slider.times[index]))
                    },
                    dayLabels = findDayStarts(now, slider.times, time.timeZone()).map { index ->
                        DayLabel(index, timeLabelFormatter.formatDay(slider.times[index] ?: now))
                    },
                )
            },
            onNotificationClickedEvent = createOnNotificationClickedEvent(state),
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

    private fun createChanceLevelText(auroraChance: AuroraChance?): TextRef =
        if (auroraChance == null) {
            TextRef.stringRes(CoreR.string.aurora_chance_unknown)
        } else {
            chanceLevelFormatter.format(ChanceLevel.fromChance(auroraChance.chance))
        }

    private fun createErrorBannerData(state: State.Ready): BannerData? {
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
                    Event.SelectPlace(PlaceId.Current),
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
        outlooks: FactorOutlooks,
        timeText: TextRef,
    ): List<FactorItem> {
        return listOf(
            createKpIndexItem(report, outlooks.kpIndex, timeText),
            createGeomagLocationItem(report, outlooks.geomagLocation),
            createDarknessItem(report, outlooks.darkness, timeText),
            createWeatherItem(report, outlooks.weather, timeText),
        )
    }

    private fun createKpIndexItem(
        report: LoadableAuroraReport,
        outlook: FactorOutlook?,
        timeText: TextRef,
    ): FactorItem =
        createFactorItem(
            factor = Factor.KP_INDEX,
            result = report.kpIndex,
            outlook = outlook,
            evaluator = kpIndexChanceEvaluator,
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

    private fun createGeomagLocationItem(report: LoadableAuroraReport, outlook: FactorOutlook?): FactorItem =
        createFactorItem(
            factor = Factor.GEOMAG_LOCATION,
            result = report.geomagLocation,
            outlook = outlook,
            evaluator = geomagLocationChanceEvaluator,
            formatter = geomagLocationFormatter,
            contextText = TextRef.stringRes(R.string.factor_geomag_location_context),
        )

    private fun createDarknessItem(
        report: LoadableAuroraReport,
        outlook: FactorOutlook?,
        timeText: TextRef,
    ): FactorItem =
        createFactorItem(
            factor = Factor.DARKNESS,
            result = report.darkness,
            outlook = outlook,
            evaluator = darknessChanceEvaluator,
            formatter = darknessFormatter,
            contextText = TextRef.stringRes(R.string.factor_darkness_context, timeText),
        )

    private fun createWeatherItem(
        report: LoadableAuroraReport,
        outlook: FactorOutlook?,
        timeText: TextRef,
    ): FactorItem =
        createFactorItem(
            factor = Factor.WEATHER,
            result = report.weather,
            outlook = outlook,
            evaluator = weatherChanceEvaluator,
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

    private fun createCurrentLocationDisplayName(state: State): String? {
        return state.currentLocationName
            .flatMap { result ->
                result.getOrNone()
            }
            .getOrNull()
    }

    private fun createOnNotificationClickedEvent(state: State.Ready): Event {
        val selectedPlace = state.selectedPlace
        val enabled = selectedPlace.id in state.settings.placeIdsWithNotification
        return Event.SetNotifications(selectedPlace, !enabled)
    }

    private fun <T : Any> createFactorItem(
        factor: Factor,
        result: Loadable<T>,
        outlook: FactorOutlook?,
        evaluator: ChanceEvaluator<T>,
        formatter: Formatter<T>,
        contextText: TextRef,
    ): FactorItem =
        createFactorItem<Nothing, T>(
            factor = factor,
            result = result.map { it.right() },
            outlook = outlook,
            evaluator = evaluator,
            formatter = formatter,
            contextText = contextText,
            errorFormatter = { error -> error },
        )

    private fun <L, R> createFactorItem(
        factor: Factor,
        result: Loadable<Either<L, R>>,
        outlook: FactorOutlook?,
        evaluator: ChanceEvaluator<R>,
        formatter: Formatter<R>,
        contextText: TextRef,
        errorFormatter: Formatter<L>,
        detailedFormatter: Formatter<R> = formatter,
    ): FactorItem {
        val value = result.getOrNull()
        val chance = value?.getOrNull()?.let { evaluator.evaluate(it) }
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
            valueContextText = contextText.takeIf { chance != null },
            takeaway = when {
                errorText != null -> Takeaway(errorText)
                chance == null -> Takeaway(TextRef.stringRes(R.string.factor_loading))
                else -> outlook?.takeaway ?: Takeaway(TextRef.stringRes(factor.takeaway(chance)))
            },
            chart = outlook?.chart,
            descriptionText = TextRef.stringRes(factor.description),
            chance = chance?.value,
            errorText = errorText,
        )
    }
}

@get:StringRes
private val Factor.title: Int
    get() = when (this) {
        Factor.KP_INDEX -> R.string.factor_kp_index_title_compact
        Factor.GEOMAG_LOCATION -> R.string.factor_geomag_location_title_compact
        Factor.DARKNESS -> R.string.factor_darkness_title_compact
        Factor.WEATHER -> R.string.factor_weather_title_compact
    }

@get:StringRes
private val Factor.description: Int
    get() = when (this) {
        Factor.KP_INDEX -> R.string.factor_kp_index_desc
        Factor.GEOMAG_LOCATION -> R.string.factor_geomag_location_desc
        Factor.DARKNESS -> R.string.factor_darkness_desc
        Factor.WEATHER -> R.string.factor_weather_desc
    }

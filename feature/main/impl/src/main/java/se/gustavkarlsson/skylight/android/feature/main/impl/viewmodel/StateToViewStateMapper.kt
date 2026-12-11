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
import se.gustavkarlsson.skylight.android.service.aurora.AuroraChanceEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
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
        val forecastReport = state.selectedForecastReport?.toAuroraForecastReport()
        val timeSlider = forecastReport?.timeRange?.let { range ->
            createTimeSlider(now = time.now(), selectedTime = state.selectedTime, range = range)
        }
        val selectedTime = timeSlider?.selectedTime
        val report = selectedTime?.let { forecastReport.atTime(it) }?.toLoadable()
            ?: state.selectedAuroraReport
        return ContentState.PlaceSelected(
            chanceLevelText = createChangeLevelText(report),
            errorBannerData = createErrorBannerData(state),
            notificationsButtonState = createNotificationButtonState(state),
            factorItems = createFactorItems(report),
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
                    label = timeLabelFormatter.format(selectedTime),
                    chances = chanceTimeline.chances.map { it?.value },
                    bestIndex = chanceTimeline.bestIndex,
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

    private fun createChangeLevelText(report: LoadableAuroraReport): TextRef {
        val completeReport = report.toCompleteAuroraReport()
            ?: return TextRef.stringRes(CoreR.string.aurora_chance_unknown)
        val level = ChanceLevel.fromChance(auroraChanceEvaluator.evaluate(completeReport).chance)
        return chanceLevelFormatter.format(level)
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

    private fun createFactorItems(report: LoadableAuroraReport): List<FactorItem> {
        return listOf(
            createKpIndexItem(report),
            createGeomagLocationItem(report),
            createDarknessItem(report),
            createWeatherItem(report),
        )
    }

    private fun createKpIndexItem(report: LoadableAuroraReport): FactorItem {
        return report.kpIndex
            .resultToFactorItem(
                texts = ItemTexts.KP_INDEX,
                evaluator = kpIndexChanceEvaluator,
                formatter = kpIndexFormatter,
                errorFormatter = { error ->
                    val text = when (error) {
                        KpIndexError.Connectivity -> R.string.cause_connectivity
                        KpIndexError.ServerResponse -> R.string.cause_server_response
                        KpIndexError.Unknown -> R.string.cause_unknown
                    }
                    TextRef.stringRes(text)
                },
            )
    }

    private fun createGeomagLocationItem(report: LoadableAuroraReport): FactorItem {
        return report.geomagLocation
            .toFactorItem(
                texts = ItemTexts.GEOMAG_LOCATION,
                evaluator = geomagLocationChanceEvaluator,
                formatter = geomagLocationFormatter,
            )
    }

    private fun createDarknessItem(report: LoadableAuroraReport): FactorItem {
        return report.darkness
            .toFactorItem(
                texts = ItemTexts.DARKNESS,
                evaluator = darknessChanceEvaluator,
                formatter = darknessFormatter,
            )
    }

    private fun createWeatherItem(report: LoadableAuroraReport): FactorItem {
        return report.weather
            .resultToFactorItem(
                texts = ItemTexts.WEATHER,
                evaluator = weatherChanceEvaluator,
                formatter = weatherFormatter,
                errorFormatter = { error ->
                    val text = when (error) {
                        WeatherError.Connectivity -> R.string.cause_connectivity
                        WeatherError.ServerResponse -> R.string.cause_server_response
                        WeatherError.Unknown -> R.string.cause_unknown
                    }
                    TextRef.stringRes(text)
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

    private fun createOnNotificationClickedEvent(state: State.Ready): Event {
        val selectedPlace = state.selectedPlace
        val enabled = selectedPlace.id in state.settings.placeIdsWithNotification
        return Event.SetNotifications(selectedPlace, !enabled)
    }

    // TODO avoid duplication with similar function below
    private fun <L, R> Loadable<Either<L, R>>.resultToFactorItem(
        texts: ItemTexts,
        evaluator: ChanceEvaluator<R>,
        formatter: Formatter<R>,
        errorFormatter: Formatter<L>,
    ): FactorItem = fold(
        ifEmpty = {
            FactorItem(
                title = TextRef.stringRes(texts.shortTitle),
                valueText = TextRef.string("…"),
                descriptionText = TextRef.stringRes(texts.description),
                valueTextColor = { onSurface.copy(alpha = 0.7F) },
                progress = null,
                errorText = null,
            )
        },
        ifSome = { result ->
            result.fold(
                ifLeft = { error ->
                    FactorItem(
                        title = TextRef.stringRes(texts.shortTitle),
                        valueText = TextRef.string("?"),
                        descriptionText = TextRef.stringRes(texts.description),
                        valueTextColor = { this.error },
                        progress = null,
                        errorText = errorFormatter.format(error),
                    )
                },
                ifRight = { value ->
                    val valueText = formatter.format(value)
                    val chance = evaluator.evaluate(value).value
                    FactorItem(
                        title = TextRef.stringRes(texts.shortTitle),
                        valueText = valueText,
                        descriptionText = TextRef.stringRes(texts.description),
                        valueTextColor = { onSurface },
                        progress = chance,
                        errorText = null,
                    )
                },
            )
        },
    )

    // TODO avoid duplication with similar function above
    private fun <T : Any> Loadable<T>.toFactorItem(
        texts: ItemTexts,
        evaluator: ChanceEvaluator<T>,
        formatter: Formatter<T>,
    ): FactorItem = fold(
        ifEmpty = {
            FactorItem(
                title = TextRef.stringRes(texts.shortTitle),
                valueText = TextRef.string("…"),
                descriptionText = TextRef.stringRes(texts.description),
                valueTextColor = { onSurface.copy(alpha = 0.7F) },
                progress = null,
                errorText = null,
            )
        },
        ifSome = { value ->
            val valueText = formatter.format(value)
            val chance = evaluator.evaluate(value).value
            FactorItem(
                title = TextRef.stringRes(texts.shortTitle),
                valueText = valueText,
                descriptionText = TextRef.stringRes(texts.description),
                valueTextColor = { onSurface },
                progress = chance,
                errorText = null,
            )
        },
    )
}

private enum class ItemTexts(
    @StringRes val shortTitle: Int,
    @StringRes val longTitle: Int,
    @StringRes val description: Int,
) {
    KP_INDEX(
        shortTitle = R.string.factor_kp_index_title_compact,
        longTitle = R.string.factor_kp_index_title_full,
        description = R.string.factor_kp_index_desc,
    ),
    GEOMAG_LOCATION(
        shortTitle = R.string.factor_geomag_location_title_compact,
        longTitle = R.string.factor_geomag_location_title_full,
        description = R.string.factor_geomag_location_desc,
    ),
    DARKNESS(
        shortTitle = R.string.factor_darkness_title_compact,
        longTitle = R.string.factor_darkness_title_full,
        description = R.string.factor_darkness_desc,
    ),
    WEATHER(
        shortTitle = R.string.factor_weather_title_compact,
        longTitle = R.string.factor_weather_title_full,
        description = R.string.factor_weather_desc,
    ),
}

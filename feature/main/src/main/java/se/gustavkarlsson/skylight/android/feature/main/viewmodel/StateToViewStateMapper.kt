package se.gustavkarlsson.skylight.android.feature.main.viewmodel

import androidx.annotation.StringRes
import arrow.core.Option
import arrow.core.getOrElse
import arrow.core.toOption
import com.ioki.textref.TextRef
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.skylight.android.core.entities.ChanceLevel
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.core.services.Formatter
import se.gustavkarlsson.skylight.android.feature.main.R
import se.gustavkarlsson.skylight.android.feature.main.state.State
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraData
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraForecastData
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraForecastReport
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraReport
import se.gustavkarlsson.skylight.android.lib.aurora.toDataOrNull
import se.gustavkarlsson.skylight.android.lib.darkness.Darkness
import se.gustavkarlsson.skylight.android.lib.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.lib.location.LocationServiceStatus
import se.gustavkarlsson.skylight.android.lib.permissions.Access
import se.gustavkarlsson.skylight.android.lib.permissions.Permission
import se.gustavkarlsson.skylight.android.lib.places.Place
import se.gustavkarlsson.skylight.android.lib.places.PlaceId
import se.gustavkarlsson.skylight.android.lib.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.lib.weather.Weather
import kotlin.math.roundToInt
import kotlin.time.Instant
import se.gustavkarlsson.skylight.android.core.R as CoreR

@Inject
internal class StateToViewStateMapper(
    private val auroraChanceEvaluator: ChanceEvaluator<AuroraData>,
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
        val hasBackgroundPermission = state.permissions[Permission.BackgroundLocation] == Access.Granted
        return if (requiresBackgroundLocationPermission && !hasBackgroundPermission) {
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
            createContent(state)
        }
    }

    private fun createContent(state: State.Ready): ViewState.Ready {
        val currentSelected = state.selectedPlace == Place.Current
        val locationServiceEnabled = state.locationServiceStatus == LocationServiceStatus.Enabled
        val locationAccess = state.permissions[Permission.Location]
        return when {
            currentSelected && !locationServiceEnabled -> {
                ViewState.Ready.RequiresLocationService
            }

            currentSelected && locationAccess == Access.Denied -> {
                ViewState.Ready.RequiresLocationPermission.UseDialog
            }

            currentSelected && locationAccess == Access.DeniedForever -> {
                ViewState.Ready.RequiresLocationPermission.UseAppSettings
            }

            else -> {
                val auroraReport = state.selectedPlaceAuroraReport.getOrNull()
                val auroraForecastReport = state.selectedPlaceAuroraForecastReport.getOrNull()
                if (auroraReport != null && auroraForecastReport != null) {
                    val forecast = tryCombineToCompleteForecast(auroraReport, auroraForecastReport)
                    if (forecast != null) {
                        createSuccessContent(state, forecast)
                    } else {
                        ViewState.Ready.PlaceVisible.Retry
                    }
                } else {
                    ViewState.Ready.PlaceVisible.Loading
                }
            }
        }
    }

    private fun tryCombineToCompleteForecast(
        auroraReport: AuroraReport,
        auroraForecastReport: AuroraForecastReport,
    ): AuroraForecastData? {
        check(auroraReport.location == auroraForecastReport.location) {
            "Location mismatch between reports"
        }
        check(auroraReport.geomagLocation == auroraForecastReport.geomagLocation) {
            "GeomagLocation mismatch between reports"
        }

        val auroraData = auroraReport.toDataOrNull() ?: return null
        val auroraForecastData = auroraForecastReport.toDataOrNull() ?: return null
        return auroraForecastData.copy(
            kpIndex = auroraForecastData.kpIndex + auroraData.kpIndex,
            darkness = auroraForecastData.darkness + auroraData.darkness,
            weather = auroraForecastData.weather + auroraData.weather,
        )
    }

    private fun createSuccessContent(
        state: State.Ready,
        forecast: AuroraForecastData,
    ): ViewState.Ready.PlaceVisible.Success {
        return ViewState.Ready.PlaceVisible.Success(
            place = PlaceData(createPlaceName(state)),
            auroraChance = AuroraChanceData(
                progressStack = createAuroraChanceProgressStacks(state),
                percentage = createChancePercentage(state),
                text = createAuroraChanceText(state),
            ),
            clouds = createCloudsFactor(state),
            darkness = createDarknessFactor(state),
            kpIndex = createKpIndexFactor(state),
            timeSliderData = createTimeSliderData(state.currentTime, state.selectedTime, forecast),
        )
    }

    private fun createCloudsFactor(state: State.Ready): FactorData {
        return getSelectedAuroraData(state)
            .map { data -> data.weather }
            .map { weather ->
                FactorData(
                    progress = weatherChanceEvaluator.evaluate(weather).value.toFloat(),
                    text = weatherFormatter.format(weather),
                )
            }
            .getOrElse { FactorData(progress = 0f, text = TextRef.string("Unknown")) } // FIXME string
    }

    private fun createDarknessFactor(state: State.Ready): FactorData {
        return getSelectedAuroraData(state)
            .map { data -> data.darkness }
            .map { darkness ->
                FactorData(
                    progress = darknessChanceEvaluator.evaluate(darkness).value.toFloat(),
                    text = darknessFormatter.format(darkness),
                )
            }
            .getOrElse { FactorData(progress = 0f, text = TextRef.string("Unknown")) } // FIXME string
    }

    private fun createKpIndexFactor(state: State.Ready): FactorData {
        return getSelectedAuroraData(state)
            .map { data -> data.kpIndex }
            .map { kpIndex ->
                FactorData(
                    progress = kpIndexChanceEvaluator.evaluate(kpIndex).value.toFloat(),
                    text = kpIndexFormatter.format(kpIndex),
                )
            }
            .getOrElse { FactorData(progress = 0f, text = TextRef.string("Unknown")) } // FIXME string
    }

    private fun createAuroraChanceProgressStacks(state: State.Ready): List<Float> {
        return getSelectedAuroraData(state).map { auroraData ->
            buildList {
                add(geomagLocationChanceEvaluator.evaluate(auroraData.geomagLocation))
                add(weatherChanceEvaluator.evaluate(auroraData.weather))
                add(darknessChanceEvaluator.evaluate(auroraData.darkness))
                add(kpIndexChanceEvaluator.evaluate(auroraData.kpIndex))
            }.map { it.value.toFloat() }
        }.getOrElse { emptyList() }
    }

    private fun createPlaceName(state: State.Ready): TextRef {
        return when (state.selectedPlace) {
            Place.Current -> state.currentLocationName.map { result ->
                result.map { name -> TextRef.string(name) }
            }.getOrNull()?.getOrNull() ?: TextRef.stringRes(CoreR.string.your_location)

            is Place.Saved -> TextRef.string(state.selectedPlace.name)
        }
    }

    private fun createChancePercentage(state: State.Ready): TextRef {
        return getSelectedAuroraData(state)
            .map { data -> auroraChanceEvaluator.evaluate(data) }
            .map { chance -> (chance.value * 100).roundToInt() }
            .map { percentage -> TextRef.string("$percentage%") }
            .getOrElse { TextRef.string("--") }
    }

    private fun createAuroraChanceText(state: State.Ready): TextRef {
        return getSelectedAuroraData(state)
            .map { data -> createChanceLevelText(data) }
            .getOrElse { TextRef.stringRes(CoreR.string.aurora_chance_unknown) }
    }

    private fun getSelectedAuroraData(state: State.Ready): Option<AuroraData> {
        return if (state.selectedTime == null) {
            state.selectedPlaceAuroraReport
                .flatMap { report -> report.toDataOrNull().toOption() }
        } else {
            state.selectedPlaceAuroraForecastReport
                .flatMap { report -> report.toDataOrNull().toOption() }
                .map { forecast -> forecast.atTime(state.selectedTime) }
        }
    }

    private fun createTimeSliderData(
        currentTime: Instant,
        selectedTime: Instant?,
        forecast: AuroraForecastData,
    ): TimeSliderData {
        val range = findTimeSliderRange(
            currentTime = currentTime,
            forecast = forecast,
        )
        val value = findTimeSliderValue(currentTime = currentTime, selectedTime = selectedTime, range = range)
        return TimeSliderData(range, value)
    }

    private fun findTimeSliderRange(
        currentTime: Instant,
        forecast: AuroraForecastData,
    ): ClosedRange<Instant> {
        val lastKpIndexTimestamp = forecast.kpIndex.last().timestamp
        val lastDarknessTimestamp = forecast.darkness.last().timestamp
        val lastWeatherTimestamp = forecast.weather.last().timestamp
        val end = listOf(lastKpIndexTimestamp, lastDarknessTimestamp, lastWeatherTimestamp).min()
        return currentTime..end
    }

    private fun findTimeSliderValue(
        currentTime: Instant,
        selectedTime: Instant?,
        range: ClosedRange<Instant>,
    ): Instant {
        val time = selectedTime ?: currentTime
        return time.coerceIn(range)
    }

    private fun AuroraForecastData.atTime(time: Instant): AuroraData {
        val kpIndex = kpIndex.getInterpolatedValueAt(
            time = time,
            getTimestamp = KpIndex::timestamp,
            toDouble = KpIndex::value,
            fromDouble = { KpIndex(it, time) },
        )
        val darkness = darkness.getInterpolatedValueAt(
            time = time,
            getTimestamp = Darkness::timestamp,
            toDouble = Darkness::sunZenithAngle,
            fromDouble = { Darkness(it, time) },
        )
        val weather = weather.getInterpolatedValueAt(
            time = time,
            getTimestamp = Weather::timestamp,
            toDouble = { it.cloudPercentage.toDouble() },
            fromDouble = { Weather(it.roundToInt(), time) },
        )
        return AuroraData(location, kpIndex, geomagLocation, darkness, weather)
    }

    private fun createChanceLevelText(data: AuroraData): TextRef {
        val chance = auroraChanceEvaluator.evaluate(data)
        val level = ChanceLevel.fromChance(chance)
        return chanceLevelFormatter.format(level)
    }

    private fun createNotificationButtonState(state: State.Ready): ToggleButtonState {
        val notificationChecked = state.selectedPlace.id in state.settings.placeIdsWithNotification
        return ToggleButtonState.Enabled(notificationChecked)
    }

    private fun createFactorItems(data: AuroraData): List<FactorItem> {
        return listOf(
            createKpIndexItem(data.kpIndex),
            createGeomagLocationItem(data.geomagLocation),
            createDarknessItem(data.darkness),
            createWeatherItem(data.weather),
        )
    }

    private fun createKpIndexItem(kpIndex: KpIndex): FactorItem {
        return kpIndex.toFactorItem(
            texts = ItemTexts.KP_INDEX,
            evaluator = kpIndexChanceEvaluator,
            formatter = kpIndexFormatter,
        )
    }

    private fun createGeomagLocationItem(geomagLocation: GeomagLocation): FactorItem {
        return geomagLocation.toFactorItem(
            texts = ItemTexts.GEOMAG_LOCATION,
            evaluator = geomagLocationChanceEvaluator,
            formatter = geomagLocationFormatter,
        )
    }

    private fun createDarknessItem(darkness: Darkness): FactorItem {
        return darkness.toFactorItem(
            texts = ItemTexts.DARKNESS,
            evaluator = darknessChanceEvaluator,
            formatter = darknessFormatter,
        )
    }

    private fun createWeatherItem(weather: Weather): FactorItem {
        return weather.toFactorItem(
            texts = ItemTexts.WEATHER,
            evaluator = weatherChanceEvaluator,
            formatter = weatherFormatter,
        )
    }

    private fun createOnNotificationClickedEvent(state: State.Ready): Event {
        val selectedPlace = state.selectedPlace
        val enabled = selectedPlace.id in state.settings.placeIdsWithNotification
        return Event.SetNotifications(selectedPlace, !enabled)
    }

    private fun <T> T.toFactorItem(
        texts: ItemTexts,
        evaluator: ChanceEvaluator<T>,
        formatter: Formatter<T>,
    ): FactorItem {
        val valueText = formatter.format(this)
        val chance = evaluator.evaluate(this).value
        return FactorItem(
            title = TextRef.stringRes(texts.shortTitle),
            valueText = valueText,
            descriptionText = TextRef.stringRes(texts.description),
            valueTextColor = { onSurface },
            progress = chance,
            errorText = null,
        )
    }
}

private fun <T> List<T>.getInterpolatedValueAt(
    time: Instant,
    getTimestamp: (T) -> Instant,
    toDouble: (T) -> Double,
    fromDouble: (Double) -> T,
): T {
    require(isNotEmpty()) {
        "Cannot interpolate an empty list"
    }
    if (size == 1) return this[0]

    // Fast-path edges
    val first = this.first()
    val last = this.last()
    val firstTime = getTimestamp(first)
    val lastTime = getTimestamp(last)
    if (time <= firstTime) return first
    if (time >= lastTime) return last

    // Find first element with timestamp >= time
    val idxAfter = indexOfFirst { getTimestamp(it) >= time }
    if (idxAfter <= 0) return first // Fallback safety (shouldn’t happen due to edge checks)

    val after = this[idxAfter]
    val before = this[idxAfter - 1]

    val t0 = getTimestamp(before)
    val t1 = getTimestamp(after)

    // If same timestamp (or zero span), just return one of them
    val spanMs = (t1 - t0).inWholeMilliseconds
    if (spanMs <= 0L) return after

    // Linear interpolation factor in [0, 1]
    val elapsedMs = (time - t0).inWholeMilliseconds
    val fraction = elapsedMs.toDouble() / spanMs.toDouble()

    val v0 = toDouble(before)
    val v1 = toDouble(after)
    val v = v0 + (v1 - v0) * fraction
    return fromDouble(v)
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

package se.gustavkarlsson.skylight.android.feature.main.viewmodel

import androidx.annotation.StringRes
import com.ioki.textref.TextRef
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.skylight.android.core.entities.ChanceLevel
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.core.services.Formatter
import se.gustavkarlsson.skylight.android.feature.main.R
import se.gustavkarlsson.skylight.android.feature.main.state.Search
import se.gustavkarlsson.skylight.android.feature.main.state.State
import se.gustavkarlsson.skylight.android.feature.main.util.DateUtilsRelativeTimeFormatter
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraData
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraForecastData
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraForecastReport
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraReport
import se.gustavkarlsson.skylight.android.lib.aurora.toDataOrNull
import se.gustavkarlsson.skylight.android.lib.darkness.Darkness
import se.gustavkarlsson.skylight.android.lib.geocoder.PlaceSuggestion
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
import kotlin.time.Duration.Companion.minutes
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
            ViewState.Ready(
                appBar = createToolbarState(state),
                content = createContent(state),
            )
        }
    }

    private fun createToolbarState(state: State.Ready): AppBarState {
        return when (state.search) {
            is Search.Inactive -> {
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
                AppBarState.PlaceVisible(title = title)
            }

            is Search.Active -> AppBarState.Searching(state.search.query)
        }
    }

    private fun createContent(state: State.Ready): ContentState {
        val deletePlaceDialog = state.placeToDelete?.let(::createDeletePlaceDialog)
        return when (val search = state.search) {
            is Search.Active.Blank -> {
                val searchResults = createPlacesSearchResults(state, filter = null)
                    .sortedWith(searchResultOrderComparator)
                ContentState.Searching.Ok(
                    searchResults = searchResults,
                    dialog = deletePlaceDialog,
                )
            }

            is Search.Active.Filled -> {
                val searchResults = createPlacesSearchResults(state, filter = search.query.trim())
                    .plus(createGeocodedSearchResults(search))
                    .mergeDuplicates()
                    .sortedWith(searchResultOrderComparator)
                ContentState.Searching.Ok(
                    searchResults = searchResults,
                    dialog = deletePlaceDialog,
                )
            }

            is Search.Active.Error -> ContentState.Searching.Error(search.text)
            Search.Inactive -> {
                val currentSelected = state.selectedPlace == Place.Current
                val locationServiceEnabled = state.locationServiceStatus == LocationServiceStatus.Enabled
                val locationAccess = state.permissions[Permission.Location]
                when {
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
                        val auroraReport = state.selectedPlaceAuroraReport.getOrNull()
                        val auroraForecastReport = state.selectedPlaceAuroraForecastReport.getOrNull()
                        if (auroraReport != null && auroraForecastReport != null) {
                            val forecast = tryCombineToCompleteForecast(auroraReport, auroraForecastReport)
                            if (forecast != null) {
                                createSuccessContent(state, forecast)
                            } else {
                                ContentState.PlaceVisible.Retry
                            }
                        } else {
                            ContentState.PlaceVisible.Loading
                        }
                    }
                }
            }
        }
    }

    private fun createDeletePlaceDialog(placeToDelete: Place.Saved): DialogData {
        return DialogData(
            text = TextRef.stringRes(R.string.delete_place_question, placeToDelete.name),
            dismissEvent = Event.CancelPlaceDeletion,
            confirmData = ButtonData(TextRef.stringRes(CoreR.string.delete), Event.DeletePlace(placeToDelete)),
            cancelData = ButtonData(TextRef.stringRes(CoreR.string.cancel), Event.CancelPlaceDeletion),
        )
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
    ): ContentState.PlaceVisible.Success {
        val timeSliderData = createTimeSliderData(state.currentTime, state.selectedTime, forecast)
        val dataAtTime = forecast.atTime(timeSliderData.value)
        return ContentState.PlaceVisible.Success(
            chanceLevelText = createChangeLevelText(dataAtTime),
            notificationsButtonState = createNotificationButtonState(state),
            factorItems = createFactorItems(dataAtTime),
            onNotificationClickedEvent = createOnNotificationClickedEvent(state),
            timeText = DateUtilsRelativeTimeFormatter.format(
                state.selectedTime ?: state.currentTime,
                state.currentTime,
                1.minutes,
            ), // FIXME inject and improve implementation
            timeSliderData = timeSliderData,
        )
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

    private fun createChangeLevelText(data: AuroraData): TextRef {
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

    private fun createPlacesSearchResults(state: State.Ready, filter: String?): List<SearchResult.Known> {
        return state.places
            .filter { place ->
                if (filter != null) {
                    when (place) {
                        Place.Current -> false
                        is Place.Saved -> place.name.contains(filter, ignoreCase = true)
                    }
                } else {
                    true
                }
            }
            .map { place ->
                val selected = place.id == state.selectedPlace.id
                val notifications = place.id in state.settings.placeIdsWithNotification
                when (place) {
                    Place.Current -> {
                        val name = createCurrentLocationDisplayName(state)
                        SearchResult.Known.Current(name, selected, notifications)
                    }

                    is Place.Saved -> SearchResult.Known.Saved(place, selected, notifications)
                }
            }
    }

    private fun createGeocodedSearchResults(search: Search.Active.Filled): List<SearchResult.New> {
        return search.suggestions.map { suggestion ->
            SearchResult.New(suggestion.simpleName, suggestion.toDetailsString(), suggestion.location)
        }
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

private val searchResultOrderComparator: Comparator<SearchResult>
    get() {
        return compareBy<SearchResult> { result ->
            result.typePriority
        }.thenByDescending { result ->
            result.lastChanged
        }
    }

private val SearchResult.typePriority: Int
    get() = when (this) {
        is SearchResult.Known.Current -> 1
        is SearchResult.Known.Saved -> 2
        is SearchResult.New -> 3
    }

private val SearchResult.lastChanged: Instant
    get() = when (this) {
        is SearchResult.Known.Saved -> place.lastChanged
        is SearchResult.Known.Current, is SearchResult.New -> Instant.fromEpochMilliseconds(0)
    }

private fun List<SearchResult>.mergeDuplicates(): List<SearchResult> {
    return groupBy { result ->
        when (result) {
            is SearchResult.Known.Current -> null
            is SearchResult.Known.Saved -> result.place.location
            is SearchResult.New -> result.location
        }
    }.mapValues { (_, results) ->
        results.firstOrNull { it is SearchResult.Known } ?: results.first()
    }.values.toList()
}

private fun PlaceSuggestion.toDetailsString(): String {
    return fullName
        .removePrefix(simpleName)
        .dropWhile { !it.isLetterOrDigit() }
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

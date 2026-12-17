package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import arrow.core.left
import arrow.core.nonEmptyListOf
import arrow.core.right
import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isCloseTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.ioki.textref.TextRef
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.location.LocationServiceStatus
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.core.permissions.Permissions
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State
import se.gustavkarlsson.skylight.android.feature.main.impl.util.TimeLabelFormatter
import se.gustavkarlsson.skylight.android.service.aurora.AuroraEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.AuroraForecastReport
import se.gustavkarlsson.skylight.android.service.aurora.AuroraOutlook
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.FactorScores
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.ScoreTimeline
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocationOutlook
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexOutlook
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.settings.Settings
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherError
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class MainViewStateMapperTest {

    @Test
    fun hasAnItemForEachFactor() {
        val items = map(LOADED).factorItems

        assertThat(items.map { it.factor }).containsExactlyInAnyOrder(*Factor.entries.toTypedArray())
    }

    @Test
    fun loadedFactorHasItsOwnValueAndScore() {
        val item = map(LOADED).item(Factor.WEATHER)

        assertThat(item.valueText).isEqualTo(TextRef.string("Clear"))
        assertThat(item.score).isNotNull().isCloseTo(0.8, 0.0001)
        assertThat(item.errorText).isNull()
    }

    @Test
    fun kpIndexValueIsPrefixed() {
        val item = map(LOADED).item(Factor.KP_INDEX)

        assertThat(item.valueText)
            .isEqualTo(TextRef.stringRes(R.string.factor_kp_index_value, TextRef.string("3+")))
    }

    @Test
    fun loadingFactorHasNoScoreOrError() {
        val item = map(LOADED.copy(darkness = Loading)).item(Factor.DARKNESS)

        assertThat(item.valueText).isEqualTo(TextRef.string("…"))
        assertThat(item.score).isNull()
        assertThat(item.errorText).isNull()
    }

    @Test
    fun failedFactorHasAnErrorAndNoScore() {
        val item = map(LOADED.copy(weather = Loaded(WeatherError.Connectivity.left()))).item(Factor.WEATHER)

        assertThat(item.valueText).isEqualTo(TextRef.string("?"))
        assertThat(item.score).isNull()
        assertThat(item.errorText).isNotNull().isEqualTo(TextRef.stringRes(R.string.cause_connectivity))
    }

    @Test
    fun detailsHaveTheLimitingAndTheSelectedFactor() {
        assertThat(map(LOADED, selectedFactor = null).factorDetails)
            .isEqualTo(FactorDetailsState(limitingFactor = Factor.KP_INDEX, openFactor = null))
        assertThat(map(LOADED, selectedFactor = Factor.WEATHER).factorDetails)
            .isEqualTo(FactorDetailsState(limitingFactor = Factor.KP_INDEX, openFactor = Factor.WEATHER))
    }

    @Test
    fun nothingIsLimitingWhileLoading() {
        assertThat(map(LOADED.copy(darkness = Loading)).factorDetails.limitingFactor).isNull()
    }

    @Test
    fun combinedScoreIsSurfaced() {
        assertThat(map(LOADED).score).isNotNull().isCloseTo(0.5, 0.0001)
    }

    @Test
    fun timeTextIsRightNowWhenNoTimeIsSelected() {
        assertThat(map(LOADED).timeText).isEqualTo(TextRef.stringRes(R.string.right_now))
    }

    @Test
    fun timeSliderOnlyHasNowWhileLoading() {
        val slider = map(LOADED.copy(darkness = Loading)).timeSlider

        assertThat(slider.times).isEqualTo(listOf(null))
        assertThat(slider.scores).isEqualTo(listOf(null))
    }

    @Test
    fun timeSliderDirectionalCallbacksAreStableAndApplicable() {
        val slider = map(LOADED).timeSlider

        assertThat(slider.onSelectEarlier).isNotNull()
        assertThat(slider.onSelectLater).isNotNull()
        assertThat(slider.onSelectNow).isNotNull()
        assertThat(slider.onSelectEarlier === CALLBACKS.onSelectEarlier).isTrue()
        assertThat(slider.onSelectLater === CALLBACKS.onSelectLater).isTrue()
        assertThat(slider.onSelectNow === CALLBACKS.onSelectNow).isTrue()
    }

    @Test
    fun timeSliderDirectionalCallbacksAreNullAtTheEdges() {
        val slider = map(LOADED.copy(darkness = Loading)).timeSlider

        assertThat(slider.onSelectEarlier).isNull()
        assertThat(slider.onSelectLater).isNull()
        assertThat(slider.onSelectNow).isNull()
    }

    @Test
    fun weatherDetailsHaveTheCloudCover() {
        val item = map(LOADED).item(Factor.WEATHER)

        assertThat(item.detailedValueText).isEqualTo(TextRef.stringRes(R.string.factor_weather_detailed_value, 10))
        assertThat(item.valueContextText)
            .isEqualTo(TextRef.stringRes(R.string.factor_weather_context, TextRef.stringRes(R.string.right_now)))
    }

    @Test
    fun takeawayFollowsTheScore() {
        assertThat(map(LOADED).item(Factor.KP_INDEX).takeaway)
            .isEqualTo(Takeaway(TextRef.stringRes(R.string.factor_kp_index_takeaway_low)))
        assertThat(map(LOADED).item(Factor.WEATHER).takeaway)
            .isEqualTo(Takeaway(TextRef.stringRes(R.string.factor_weather_takeaway_high)))
    }

    @Test
    fun errorReplacesTheTakeaway() {
        val item = map(LOADED.copy(weather = Loaded(WeatherError.Connectivity.left()))).item(Factor.WEATHER)

        assertThat(item.takeaway).isEqualTo(Takeaway(TextRef.stringRes(R.string.cause_connectivity)))
        assertThat(item.valueContextText).isNull()
    }
}

private val NOW = Instant.parse("2026-12-12T22:00:00Z")
private val LOCATION = Location(latitude = 67.9, longitude = 20.2)

private val LOADED = LoadableAuroraReport(
    location = LOCATION,
    kpIndex = Loaded(KpIndex(3.3, NOW).right()),
    geomagLocation = Loaded(GeomagLocation(65.0)),
    darkness = Loaded(Darkness(120.0, NOW)),
    weather = Loaded(Weather(10, NOW).right()),
)

private val CALLBACKS = ViewStateCallbacks(
    onNotificationClicked = {},
    onSelectFactor = {},
    onCloseFactorDetails = {},
    onSelectTime = {},
    onSelectEarlier = {},
    onSelectLater = {},
    onSelectNow = {},
    onOpenPlaceSelect = {},
    onRequestLocationPermission = {},
    onResolveLocationSettings = {},
    onSelectCurrentPlace = {},
    onTurnOffNotifications = {},
)

private fun ContentState.PlaceSelected.item(factor: Factor): FactorItem = factorItems.single { it.factor == factor }

private fun map(report: LoadableAuroraReport, selectedFactor: Factor? = null): ContentState.PlaceSelected {
    val place = Place.Saved(PlaceId.Saved(1), "Kiruna", LOCATION, 0)
    val state = State.Ready(
        permissions = Permissions(Permission.entries.associateWith { Access.Granted }),
        locationServiceStatus = LocationServiceStatus.Enabled,
        currentLocation = Loading,
        currentLocationName = Loading,
        selectedPlace = place,
        selectedAuroraReport = report,
        selectedForecastReport = null,
        selectedTime = null,
        selectedFactor = selectedFactor,
        places = nonEmptyListOf(place),
        settings = Settings(TriggerLevel.MEDIUM, emptySet()),
    )
    return (mapper.map(state, CALLBACKS) as ViewState.Ready).content as ContentState.PlaceSelected
}

private object FakeTime : Time {
    override fun now(): Instant = NOW
    override fun timeZone(): TimeZone = TimeZone.UTC
}

private object FakeAuroraEvaluator : AuroraEvaluator {
    override fun combine(report: CompleteAuroraReport): CombinedScore =
        CombinedScore(Score(0.5), limitingFactor = Factor.KP_INDEX)

    override fun outlook(
        current: CompleteAuroraReport,
        forecast: AuroraForecastReport?,
        selectedTime: Instant?,
        now: Instant,
    ): AuroraOutlook? = STUB_OUTLOOK
}

private val STUB_OUTLOOK = AuroraOutlook(
    combined = CombinedScore(Score(0.5), limitingFactor = Factor.KP_INDEX),
    factorScores = FactorScores(
        kpIndex = Score(0.1),
        geomagLocation = Score(0.2),
        darkness = Score(0.3),
        weather = Score(0.8),
    ),
    selectedTime = null,
    kpIndex = KpIndexOutlook(value = 3.3, scale = emptyList(), blocks = emptyList(), risingPeak = null),
    geomagLocation = GeomagLocationOutlook(latitude = 65.0, scale = emptyList(), bestLatitude = 67),
    darkness = null,
    weather = null,
    sufficientKp = null,
    timeline = ScoreTimeline(
        entries = listOf(
            ScoreTimeline.Entry(null, Score(0.5)),
            ScoreTimeline.Entry(NOW + 1.hours, Score(0.6)),
            ScoreTimeline.Entry(NOW + 2.hours, Score(0.4)),
        ),
        selectedIndex = 1,
        bestIndex = 1,
    ),
)

private val kpIndexFormatter = Formatter<KpIndex> { TextRef.string("3+") }
private val timeLabelFormatter = TimeLabelFormatter(FakeTime)

private val mapper = MainViewStateMapper(
    auroraEvaluator = FakeAuroraEvaluator,
    chanceFormatter = { TextRef.string("Medium") },
    darknessFormatter = { TextRef.string("100%") },
    geomagLocationFormatter = { TextRef.string("65°") },
    kpIndexFormatter = kpIndexFormatter,
    weatherFormatter = { TextRef.string("Clear") },
    backgroundLocationName = "",
    time = FakeTime,
    timeLabelFormatter = timeLabelFormatter,
    factorOutlookFormatter = FactorOutlookFormatter(
        kpIndexFormatter = kpIndexFormatter,
        time = FakeTime,
        timeLabelFormatter = timeLabelFormatter,
    ),
)

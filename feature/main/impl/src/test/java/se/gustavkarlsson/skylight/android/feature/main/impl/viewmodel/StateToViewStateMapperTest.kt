package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import arrow.core.left
import arrow.core.nonEmptyListOf
import arrow.core.right
import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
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
import se.gustavkarlsson.skylight.android.service.aurora.AuroraChance
import se.gustavkarlsson.skylight.android.service.aurora.AuroraChanceEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.FactorChances
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.settings.Settings
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherError
import kotlin.time.Instant

class StateToViewStateMapperTest {

    @Test
    fun hasAnItemForEachFactor() {
        val items = map(LOADED).factorItems

        assertThat(items.map { it.factor }).containsExactlyInAnyOrder(*Factor.entries.toTypedArray())
    }

    @Test
    fun loadedFactorHasItsOwnValueAndChance() {
        val item = map(LOADED).item(Factor.WEATHER)

        assertThat(item.valueText).isEqualTo(TextRef.string("Clear"))
        assertThat(item.chance).isEqualTo(0.4)
        assertThat(item.errorText).isNull()
    }

    @Test
    fun kpIndexValueIsPrefixed() {
        val item = map(LOADED).item(Factor.KP_INDEX)

        assertThat(item.valueText)
            .isEqualTo(TextRef.stringRes(R.string.factor_kp_index_value, TextRef.string("3+")))
    }

    @Test
    fun loadingFactorHasNoChanceOrError() {
        val item = map(LOADED.copy(darkness = Loading)).item(Factor.DARKNESS)

        assertThat(item.valueText).isEqualTo(TextRef.string("…"))
        assertThat(item.chance).isNull()
        assertThat(item.errorText).isNull()
    }

    @Test
    fun failedFactorHasAnErrorAndNoChance() {
        val item = map(LOADED.copy(weather = Loaded(WeatherError.Connectivity.left()))).item(Factor.WEATHER)

        assertThat(item.valueText).isEqualTo(TextRef.string("?"))
        assertThat(item.chance).isNull()
        assertThat(item.errorText).isNotNull().isEqualTo(TextRef.stringRes(R.string.cause_connectivity))
    }

    @Test
    fun sheetHasTheLimitingAndTheSelectedFactor() {
        assertThat(map(LOADED, selectedFactor = null).factorSheet)
            .isEqualTo(FactorSheetState(limitingFactor = Factor.KP_INDEX, openFactor = null))
        assertThat(map(LOADED, selectedFactor = Factor.WEATHER).factorSheet)
            .isEqualTo(FactorSheetState(limitingFactor = Factor.KP_INDEX, openFactor = Factor.WEATHER))
    }

    @Test
    fun nothingIsLimitingWhileLoading() {
        assertThat(map(LOADED.copy(darkness = Loading)).factorSheet.limitingFactor).isNull()
    }

    @Test
    fun weatherDetailsHaveTheCloudCover() {
        val item = map(LOADED).item(Factor.WEATHER)

        assertThat(item.detailedValueText).isEqualTo(TextRef.stringRes(R.string.factor_weather_detailed_value, 10))
        assertThat(item.valueContextText)
            .isEqualTo(TextRef.stringRes(R.string.factor_weather_context, TextRef.stringRes(R.string.right_now)))
    }

    @Test
    fun takeawayFollowsTheChance() {
        assertThat(map(LOADED).item(Factor.KP_INDEX).takeaway)
            .isEqualTo(Takeaway(TextRef.stringRes(R.string.factor_kp_index_takeaway_low)))
        assertThat(map(LOADED).item(Factor.WEATHER).takeaway)
            .isEqualTo(Takeaway(TextRef.stringRes(R.string.factor_weather_takeaway_medium)))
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

private fun ContentState.PlaceSelected.item(factor: Factor): FactorItem = factorItems.single { it.factor == factor }

private fun map(report: LoadableAuroraReport, selectedFactor: Factor? = null): ContentState.PlaceSelected {
    val place = Place.Saved(PlaceId.Saved(1), "Kiruna", LOCATION, NOW)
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
    return (mapper.map(state) as ViewState.Ready).content as ContentState.PlaceSelected
}

private object FakeTime : Time {
    override fun now(): Instant = NOW
    override fun timeZone(): TimeZone = TimeZone.UTC
}

private object FakeAuroraChanceEvaluator : AuroraChanceEvaluator {
    override fun evaluate(report: CompleteAuroraReport): AuroraChance {
        val chance = Chance(0.5)
        return AuroraChance(chance, FactorChances(chance, chance, chance, chance), limitingFactor = Factor.KP_INDEX)
    }
}

private fun <T> chanceOf(chance: Double) = object : ChanceEvaluator<T> {
    override fun evaluate(value: T): Chance = Chance(chance)
}

private val darknessChanceEvaluator = chanceOf<Darkness>(0.3)
private val geomagLocationChanceEvaluator = chanceOf<GeomagLocation>(0.2)
private val kpIndexChanceEvaluator = chanceOf<KpIndex>(0.1)
private val kpIndexFormatter = Formatter<KpIndex> { TextRef.string("3+") }
private val weatherChanceEvaluator = chanceOf<Weather>(0.4)
private val timeLabelFormatter = TimeLabelFormatter(FakeTime)

private val mapper = StateToViewStateMapper(
    auroraChanceEvaluator = FakeAuroraChanceEvaluator,
    chanceLevelFormatter = { TextRef.string("Medium") },
    darknessChanceEvaluator = darknessChanceEvaluator,
    darknessFormatter = { TextRef.string("100%") },
    geomagLocationChanceEvaluator = geomagLocationChanceEvaluator,
    geomagLocationFormatter = { TextRef.string("65°") },
    kpIndexChanceEvaluator = kpIndexChanceEvaluator,
    kpIndexFormatter = kpIndexFormatter,
    weatherChanceEvaluator = weatherChanceEvaluator,
    weatherFormatter = { TextRef.string("Clear") },
    backgroundLocationName = "",
    time = FakeTime,
    timeLabelFormatter = timeLabelFormatter,
    factorOutlookMapper = FactorOutlookMapper(
        darknessChanceEvaluator = darknessChanceEvaluator,
        geomagLocationChanceEvaluator = geomagLocationChanceEvaluator,
        kpIndexChanceEvaluator = kpIndexChanceEvaluator,
        kpIndexFormatter = kpIndexFormatter,
        weatherChanceEvaluator = weatherChanceEvaluator,
        time = FakeTime,
        timeLabelFormatter = timeLabelFormatter,
    ),
)

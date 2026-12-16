package se.gustavkarlsson.skylight.android.service.aurora

import kotlin.time.Instant
import se.gustavkarlsson.skylight.android.service.darkness.DarknessOutlook
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocationOutlook
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexOutlook
import se.gustavkarlsson.skylight.android.service.weather.WeatherOutlook

/**
 * The aurora score and each factor's outlook at a selected time, plus the score over the near future.
 */
public data class AuroraOutlook(
    public val combined: CombinedScore,
    public val factorScores: FactorScores,
    /**
     * The instant this outlook is about, or null for now.
     */
    public val selectedTime: Instant?,
    public val kpIndex: KpIndexOutlook,
    public val geomagLocation: GeomagLocationOutlook,
    public val darkness: DarknessOutlook?,
    public val weather: WeatherOutlook?,
    /**
     * The lowest Kp index that gives a fair score at the place, or null if none does.
     */
    public val sufficientKp: Double?,
    public val timeline: ScoreTimeline,
)

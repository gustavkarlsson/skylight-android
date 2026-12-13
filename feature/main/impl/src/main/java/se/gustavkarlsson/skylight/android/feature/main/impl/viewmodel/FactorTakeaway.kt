package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import androidx.annotation.StringRes
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Chance

/**
 * A sentence on what the factor's own [score] means for seeing the aurora.
 */
@StringRes
internal fun Factor.takeaway(score: Score): Int {
    val level = Chance.fromScore(score)
    return when (this) {
        Factor.KP_INDEX -> when (level) {
            Chance.NONE, Chance.LOW -> R.string.factor_kp_index_takeaway_low
            Chance.MEDIUM -> R.string.factor_kp_index_takeaway_medium
            Chance.HIGH -> R.string.factor_kp_index_takeaway_high
        }
        Factor.GEOMAG_LOCATION -> when (level) {
            Chance.NONE, Chance.LOW -> R.string.factor_geomag_location_takeaway_low
            Chance.MEDIUM -> R.string.factor_geomag_location_takeaway_medium
            Chance.HIGH -> R.string.factor_geomag_location_takeaway_high
        }
        Factor.DARKNESS -> when (level) {
            Chance.NONE, Chance.LOW -> R.string.factor_darkness_takeaway_low
            Chance.MEDIUM -> R.string.factor_darkness_takeaway_medium
            Chance.HIGH -> R.string.factor_darkness_takeaway_high
        }
        Factor.WEATHER -> when (level) {
            Chance.NONE, Chance.LOW -> R.string.factor_weather_takeaway_low
            Chance.MEDIUM -> R.string.factor_weather_takeaway_medium
            Chance.HIGH -> R.string.factor_weather_takeaway_high
        }
    }
}

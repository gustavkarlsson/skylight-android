package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import androidx.annotation.StringRes
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel

/**
 * A sentence on what the factor's own [chance] means for seeing the aurora.
 */
@StringRes
internal fun Factor.takeaway(chance: Chance): Int {
    val level = ChanceLevel.fromChance(chance)
    return when (this) {
        Factor.KP_INDEX -> when (level) {
            ChanceLevel.NONE, ChanceLevel.LOW -> R.string.factor_kp_index_takeaway_low
            ChanceLevel.MEDIUM -> R.string.factor_kp_index_takeaway_medium
            ChanceLevel.HIGH -> R.string.factor_kp_index_takeaway_high
        }
        Factor.GEOMAG_LOCATION -> when (level) {
            ChanceLevel.NONE, ChanceLevel.LOW -> R.string.factor_geomag_location_takeaway_low
            ChanceLevel.MEDIUM -> R.string.factor_geomag_location_takeaway_medium
            ChanceLevel.HIGH -> R.string.factor_geomag_location_takeaway_high
        }
        Factor.DARKNESS -> when (level) {
            ChanceLevel.NONE, ChanceLevel.LOW -> R.string.factor_darkness_takeaway_low
            ChanceLevel.MEDIUM -> R.string.factor_darkness_takeaway_medium
            ChanceLevel.HIGH -> R.string.factor_darkness_takeaway_high
        }
        Factor.WEATHER -> when (level) {
            ChanceLevel.NONE, ChanceLevel.LOW -> R.string.factor_weather_takeaway_low
            ChanceLevel.MEDIUM -> R.string.factor_weather_takeaway_medium
            ChanceLevel.HIGH -> R.string.factor_weather_takeaway_high
        }
    }
}

package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import com.ioki.textref.TextRef

/**
 * What to draw in a factor's details. All chances are from 0 to 1.
 */
internal sealed interface FactorChart {
    /**
     * How clear the sky is, with one bar per hour.
     */
    data class ClearSky(
        val hours: List<Hour>,
        /**
         * When the sky clears, in hours from the start of the first bar, or null if it doesn't.
         */
        val clearsAt: Float?,
    ) : FactorChart {
        /**
         * @property clearFraction How much of the sky is free from clouds, from 0 to 1.
         */
        data class Hour(val label: TextRef, val clearFraction: Float, val chance: Double)
    }

    /**
     * The Kp index on its scale, and its forecast.
     */
    data class KpIndex(
        val value: Double,
        /**
         * The chance at each whole Kp index from 0 to 9.
         */
        val scaleChances: List<Double>,
        /**
         * The lowest Kp index that gives a fair chance at the place, or null if none does.
         */
        val sufficientValue: Double?,
        val sufficientText: TextRef,
        /**
         * The forecast in blocks of three hours, or empty if there is none.
         */
        val blocks: List<Block>,
        val dayLabels: List<DayLabel>,
    ) : FactorChart {
        /**
         * @property isPast Whether the block ends before the selected time.
         */
        data class Block(val value: Double, val chance: Double, val isPast: Boolean)
    }

    /**
     * The sun's height over 24 hours.
     */
    data class SunPath(
        /**
         * Degrees above the horizon, evenly spaced from the selected time.
         */
        val elevations: List<Double>,
        val hourLabels: List<HourLabel>,
        val darkEnoughElevation: Double,
        /**
         * About the polar night or midnight sun, or null if the sun both rises and sets.
         */
        val note: TextRef?,
    ) : FactorChart {
        /**
         * @property position Where the hour is along the path, from 0 to 1.
         */
        data class HourLabel(val position: Float, val text: TextRef)
    }

    /**
     * The place's distance to the geomagnetic poles. The hemispheres look the same.
     */
    data class Latitude(
        /**
         * Degrees from the geomagnetic equator, never negative.
         */
        val latitude: Double,
        /**
         * The chance at each whole degree of [LATITUDE_SCALE].
         */
        val scaleChances: List<Double>,
        val bestLatitude: Int,
        val isCurrentLocation: Boolean,
    ) : FactorChart
}

internal val KP_INDEX_SCALE = 0..9
internal val LATITUDE_SCALE = 50..80

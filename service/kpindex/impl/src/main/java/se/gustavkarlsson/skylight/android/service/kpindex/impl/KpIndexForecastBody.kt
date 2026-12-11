package se.gustavkarlsson.skylight.android.service.kpindex.impl

import kotlinx.serialization.Serializable

@Serializable
internal data class KpIndexForecastBody(val kpIndexes: List<Entry>) {
    @Serializable
    data class Entry(
        val value: Double,
        /**
         * Epoch milliseconds
         */
        val timestamp: Long,
    )
}

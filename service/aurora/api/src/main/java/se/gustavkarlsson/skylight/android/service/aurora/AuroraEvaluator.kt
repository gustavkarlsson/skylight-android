package se.gustavkarlsson.skylight.android.service.aurora

import kotlin.time.Instant

public interface AuroraEvaluator {
    /**
     * The combined score at [report]'s single instant. Never null.
     */
    public fun combine(report: CompleteAuroraReport): CombinedScore

    /**
     * The combined score and the four outlooks at [selectedTime] (null for now), plus the score over the near future.
     *
     * Returns null when [selectedTime] is in the future and [forecast] cannot provide it.
     */
    public fun outlook(
        current: CompleteAuroraReport,
        forecast: AuroraForecastReport?,
        selectedTime: Instant?,
        now: Instant,
    ): AuroraOutlook?
}

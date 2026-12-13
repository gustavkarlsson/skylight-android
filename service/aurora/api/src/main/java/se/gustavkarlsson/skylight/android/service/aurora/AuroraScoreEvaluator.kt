package se.gustavkarlsson.skylight.android.service.aurora

public interface AuroraScoreEvaluator {
    public fun evaluate(report: CompleteAuroraReport): AuroraScore
}

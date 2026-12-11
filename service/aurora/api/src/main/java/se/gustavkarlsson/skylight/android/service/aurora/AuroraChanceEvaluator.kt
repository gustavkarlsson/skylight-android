package se.gustavkarlsson.skylight.android.service.aurora

public interface AuroraChanceEvaluator {
    public fun evaluate(report: CompleteAuroraReport): AuroraChance
}

package se.gustavkarlsson.skylight.android.service.chance


public interface ScoreEvaluator<T> {
    public fun evaluate(value: T): Score
}

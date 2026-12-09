package se.gustavkarlsson.skylight.android.service.chance


public interface ChanceEvaluator<T> {
    public fun evaluate(value: T): Chance
}

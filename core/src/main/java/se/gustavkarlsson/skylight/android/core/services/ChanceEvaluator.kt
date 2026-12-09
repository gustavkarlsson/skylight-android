package se.gustavkarlsson.skylight.android.core.services

import se.gustavkarlsson.skylight.android.core.entities.Chance

public interface ChanceEvaluator<T> {
    public fun evaluate(value: T): Chance
}

package se.gustavkarlsson.skylight.android.lib.darkness

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.core.services.Formatter
import se.gustavkarlsson.skylight.android.lib.time.TimeComponent

@Component
public abstract class DarknessComponent internal constructor(
    @Component internal val timeComponent: TimeComponent,
) {

    @get:Provides
    public val darknessFormatter: Formatter<Darkness> = DarknessFormatter

    @get:Provides
    public val darknessEvaluator: ChanceEvaluator<Darkness> = DarknessEvaluator

    public abstract val darknessProvider: DarknessProvider

    @Provides
    internal fun darknessProvider(impl: KlausBrunnerDarknessProvider): DarknessProvider = impl

    public companion object {
        public val instance: DarknessComponent = DarknessComponent::class.create(
            timeComponent = TimeComponent.instance,
        )
    }
}

package se.gustavkarlsson.skylight.android.lib.geomaglocation

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import se.gustavkarlsson.skylight.android.core.CoreComponent
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.core.services.Formatter

@Component
public abstract class GeomagLocationComponent internal constructor(
    @Component internal val coreComponent: CoreComponent,
) {

    @get:Provides
    public val geomagLocationChanceEvaluator: ChanceEvaluator<GeomagLocation> = GeomagLocationEvaluator

    @get:Provides
    public val geomagLocationProvider: GeomagLocationProvider = GeomagLocationProviderImpl

    public abstract val geomagLocationFormatter: Formatter<GeomagLocation>

    @Provides
    internal fun geomagLocationFormatter(impl: GeomagLocationFormatter): Formatter<GeomagLocation> = impl

    public companion object {
        public val instance: GeomagLocationComponent = GeomagLocationComponent::class.create(
            coreComponent = CoreComponent.instance,
        )
    }
}

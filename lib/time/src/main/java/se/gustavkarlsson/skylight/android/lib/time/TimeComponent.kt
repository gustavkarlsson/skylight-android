package se.gustavkarlsson.skylight.android.lib.time

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides

@Component
public abstract class TimeComponent {

    @get:Provides
    public val time: Time = SystemTime

    public companion object {
        public val instance: TimeComponent = TimeComponent::class.create()
    }
}

package se.gustavkarlsson.skylight.android.initializers

import se.gustavkarlsson.skylight.android.core.common.ModuleStarter

internal fun Set<ModuleStarter>.startAll() {
    for (starter in this) {
        starter.start()
    }
}

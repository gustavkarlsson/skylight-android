package se.gustavkarlsson.skylight.android.feature.background.impl.scheduling

internal fun interface BackgroundWork {
    public suspend operator fun invoke()
}

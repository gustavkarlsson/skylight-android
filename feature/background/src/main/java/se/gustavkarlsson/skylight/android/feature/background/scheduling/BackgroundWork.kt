package se.gustavkarlsson.skylight.android.feature.background.scheduling

internal fun interface BackgroundWork {
    public suspend operator fun invoke()
}

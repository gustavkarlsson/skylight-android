package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import se.gustavkarlsson.skylight.android.service.aurora.Factor

/**
 * The bottom sheet that explains a factor. It's open when the user has picked a factor to know more about. Otherwise it
 * peeks with the limiting factor, or hides if no factor is limiting.
 */
internal data class FactorSheetState(
    val limitingFactor: Factor?,
    val openFactor: Factor?,
) {
    /**
     * The factor that the sheet is about, or null if the sheet is hidden.
     */
    val shownFactor: Factor? get() = openFactor ?: limitingFactor

    val isOpen: Boolean get() = openFactor != null

    /**
     * Whether there is anything left to show after collapsing the sheet.
     */
    val canPeek: Boolean get() = limitingFactor != null

    /**
     * Opens the sheet on the factor it's about.
     */
    val open: Event.SelectFactor get() = Event.SelectFactor(shownFactor)

    val collapse: Event.SelectFactor get() = Event.SelectFactor(null)

    /**
     * Opens the sheet on [factor], or collapses it if it's already open on that factor.
     */
    fun toggle(factor: Factor): Event.SelectFactor = Event.SelectFactor(factor.takeUnless { it == openFactor })
}

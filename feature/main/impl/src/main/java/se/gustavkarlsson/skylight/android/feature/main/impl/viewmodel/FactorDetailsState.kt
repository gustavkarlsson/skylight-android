package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import se.gustavkarlsson.skylight.android.service.aurora.Factor

/**
 * Which factor's details are on screen, and which factor limits the chance.
 */
internal data class FactorDetailsState(
    val limitingFactor: Factor?,
    val openFactor: Factor?,
) {
    val isOpen: Boolean get() = openFactor != null

    val collapse: Event.SelectFactor get() = Event.SelectFactor(null)

    fun toggle(factor: Factor): Event.SelectFactor = Event.SelectFactor(factor.takeUnless { it == openFactor })
}

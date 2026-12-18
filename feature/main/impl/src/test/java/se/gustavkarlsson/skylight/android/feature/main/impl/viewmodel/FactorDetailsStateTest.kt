package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.aurora.Factor

class FactorDetailsStateTest {

    @Test
    fun hiddenWhenNoFactorIsOpen() {
        val state = FactorDetailsState(limitingFactor = Factor.WEATHER, openFactor = null)

        expect(state.isOpen).toEqual(false)
    }

    @Test
    fun openWhenAFactorIsSelected() {
        val state = FactorDetailsState(limitingFactor = null, openFactor = Factor.DARKNESS)

        expect(state.isOpen).toEqual(true)
    }
}

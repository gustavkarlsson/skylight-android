package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.aurora.Factor

class FactorDetailsStateTest {

    @Test
    fun hiddenWhenNoFactorIsOpen() {
        val state = FactorDetailsState(limitingFactor = Factor.WEATHER, openFactor = null)

        assertThat(state.isOpen).isFalse()
    }

    @Test
    fun openWhenAFactorIsSelected() {
        val state = FactorDetailsState(limitingFactor = null, openFactor = Factor.DARKNESS)

        assertThat(state.isOpen).isTrue()
    }
}

package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.isEqualTo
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

    @Test
    fun collapsingClosesTheDetails() {
        val state = FactorDetailsState(limitingFactor = Factor.WEATHER, openFactor = Factor.DARKNESS)

        assertThat(state.collapse).isEqualTo(Event.SelectFactor(null))
    }

    @Test
    fun togglingAFactorOpensIt() {
        val state = FactorDetailsState(limitingFactor = Factor.WEATHER, openFactor = null)

        assertThat(state.toggle(Factor.WEATHER)).isEqualTo(Event.SelectFactor(Factor.WEATHER))
    }

    @Test
    fun togglingAnotherFactorSwitchesToIt() {
        val state = FactorDetailsState(limitingFactor = Factor.WEATHER, openFactor = Factor.WEATHER)

        assertThat(state.toggle(Factor.DARKNESS)).isEqualTo(Event.SelectFactor(Factor.DARKNESS))
    }

    @Test
    fun togglingTheOpenFactorCloses() {
        val state = FactorDetailsState(limitingFactor = Factor.WEATHER, openFactor = Factor.DARKNESS)

        assertThat(state.toggle(Factor.DARKNESS)).isEqualTo(Event.SelectFactor(null))
    }
}

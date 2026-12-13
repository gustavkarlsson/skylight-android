package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.aurora.Factor

class FactorSheetStateTest {

    @Test
    fun hiddenWhenNothingIsLimitingOrOpen() {
        val state = FactorSheetState(limitingFactor = null, openFactor = null)

        assertThat(state.shownFactor).isNull()
        assertThat(state.canPeek).isFalse()
        assertThat(state.isOpen).isFalse()
    }

    @Test
    fun peeksWithTheLimitingFactor() {
        val state = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = null)

        assertThat(state.shownFactor).isEqualTo(Factor.WEATHER)
        assertThat(state.canPeek).isTrue()
        assertThat(state.isOpen).isFalse()
    }

    @Test
    fun openFactorIsShownInsteadOfTheLimitingOne() {
        val state = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = Factor.DARKNESS)

        assertThat(state.shownFactor).isEqualTo(Factor.DARKNESS)
        assertThat(state.isOpen).isTrue()
    }

    @Test
    fun staysOpenWhenNothingIsLimiting() {
        val state = FactorSheetState(limitingFactor = null, openFactor = Factor.DARKNESS)

        assertThat(state.shownFactor).isEqualTo(Factor.DARKNESS)
        assertThat(state.isOpen).isTrue()
        assertThat(state.canPeek).isFalse()
    }

    @Test
    fun draggingUpThePeekOpensTheLimitingFactor() {
        val state = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = null)

        assertThat(state.open).isEqualTo(Event.SelectFactor(Factor.WEATHER))
    }

    @Test
    fun collapsingClosesTheOpenFactor() {
        val state = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = Factor.DARKNESS)

        assertThat(state.collapse).isEqualTo(Event.SelectFactor(null))
    }

    @Test
    fun togglingAFactorOpensIt() {
        val peeking = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = null)

        assertThat(peeking.toggle(Factor.WEATHER)).isEqualTo(Event.SelectFactor(Factor.WEATHER))
        assertThat(peeking.toggle(Factor.DARKNESS)).isEqualTo(Event.SelectFactor(Factor.DARKNESS))
    }

    @Test
    fun togglingAnotherFactorSwitchesToIt() {
        val open = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = Factor.WEATHER)

        assertThat(open.toggle(Factor.DARKNESS)).isEqualTo(Event.SelectFactor(Factor.DARKNESS))
    }

    @Test
    fun togglingTheOpenFactorCollapses() {
        val open = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = Factor.DARKNESS)

        assertThat(open.toggle(Factor.DARKNESS)).isEqualTo(Event.SelectFactor(null))
    }
}

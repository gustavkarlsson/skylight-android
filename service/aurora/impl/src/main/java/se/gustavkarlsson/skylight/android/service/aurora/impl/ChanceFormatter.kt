package se.gustavkarlsson.skylight.android.service.aurora.impl

import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.common.R
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Formatter

internal object ChanceFormatter : Formatter<Chance> {
    override fun format(value: Chance): TextRef =
        when (value) {
            Chance.NONE -> TextRef.stringRes(R.string.aurora_chance_none)
            Chance.LOW -> TextRef.stringRes(R.string.aurora_chance_low)
            Chance.MEDIUM -> TextRef.stringRes(R.string.aurora_chance_medium)
            Chance.HIGH -> TextRef.stringRes(R.string.aurora_chance_high)
        }
}

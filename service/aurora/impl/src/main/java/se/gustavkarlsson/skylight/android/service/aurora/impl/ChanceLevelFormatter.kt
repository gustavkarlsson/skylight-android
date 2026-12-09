package se.gustavkarlsson.skylight.android.service.aurora.impl

import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.common.R
import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel
import se.gustavkarlsson.skylight.android.service.chance.Formatter

internal object ChanceLevelFormatter : Formatter<ChanceLevel> {
    override fun format(value: ChanceLevel): TextRef =
        when (value) {
            ChanceLevel.UNKNOWN -> TextRef.stringRes(R.string.aurora_chance_unknown)
            ChanceLevel.NONE -> TextRef.stringRes(R.string.aurora_chance_none)
            ChanceLevel.LOW -> TextRef.stringRes(R.string.aurora_chance_low)
            ChanceLevel.MEDIUM -> TextRef.stringRes(R.string.aurora_chance_medium)
            ChanceLevel.HIGH -> TextRef.stringRes(R.string.aurora_chance_high)
        }
}

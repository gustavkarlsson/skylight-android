package se.gustavkarlsson.skylight.android.service.chance

import com.ioki.textref.TextRef

internal object ChanceFormatter : Formatter<Chance> {
    override fun format(value: Chance): TextRef =
        when (value) {
            Chance.NONE -> TextRef.stringRes(R.string.chance_none)
            Chance.LOW -> TextRef.stringRes(R.string.chance_low)
            Chance.MEDIUM -> TextRef.stringRes(R.string.chance_medium)
            Chance.HIGH -> TextRef.stringRes(R.string.chance_high)
        }
}

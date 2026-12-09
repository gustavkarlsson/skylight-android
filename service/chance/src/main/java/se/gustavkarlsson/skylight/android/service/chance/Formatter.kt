package se.gustavkarlsson.skylight.android.service.chance

import com.ioki.textref.TextRef

public fun interface Formatter<T> {
    public fun format(value: T): TextRef
}

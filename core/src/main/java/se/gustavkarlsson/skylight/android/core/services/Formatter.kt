package se.gustavkarlsson.skylight.android.core.services

import com.ioki.textref.TextRef

public fun interface Formatter<T> {
    public fun format(value: T): TextRef
}

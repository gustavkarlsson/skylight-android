package se.gustavkarlsson.skylight.android.core.entities

import arrow.core.None
import arrow.core.Option
import arrow.core.Some

public typealias Loadable<T> = Option<T>
public typealias Loading = None
public typealias Loaded<T> = Some<T>

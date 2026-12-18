package se.gustavkarlsson.skylight.android.core.common

/**
 * Wraps a service owned by another module. The owning module declares an optional binding
 * (`@BindsOptionalOf Decorator<Service>`) and applies it in the service's provider; a debug-only
 * module binds one. See `docs/debug-tools.md`.
 */
public fun interface Decorator<T> {
    public fun decorate(real: T): T
}

package se.gustavkarlsson.skylight.android.core.scopedservice

public interface ServiceCatalog {
    public fun register(id: ServiceId, tag: ServiceTag, service: ScopedService)
    public operator fun get(id: ServiceId): ScopedService?
}

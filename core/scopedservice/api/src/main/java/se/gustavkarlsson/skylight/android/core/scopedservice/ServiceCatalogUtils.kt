package se.gustavkarlsson.skylight.android.core.scopedservice

public inline fun <reified T : ScopedService> ServiceCatalog.getService(id: ServiceId): T? {
    val service = this[id] ?: return null
    check(service is T) {
        "Service is not of type: ${T::class.java.name} (${service.javaClass.name})"
    }
    return service
}

public inline fun <reified T : ScopedService> ServiceCatalog.getOrRegisterService(
    id: ServiceId,
    tag: ServiceTag,
    createService: () -> T,
): T {
    val existingService = getService<T>(id)
    if (existingService != null) return existingService
    val createdService = createService()
    register(id, tag, createdService)
    return createdService
}

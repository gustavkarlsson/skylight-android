package se.gustavkarlsson.skylight.android.lib.ui

import android.content.Context
import se.gustavkarlsson.skylight.android.lib.scopedservice.ScopedService
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.lib.scopedservice.serviceCatalog

public inline fun <reified T : ScopedService> Context.getService(id: ServiceId): T? {
    val service = serviceCatalog[id] ?: return null
    check(service is T) {
        "Service is not of type: ${T::class.java.name} (${service.javaClass.name})"
    }
    return service
}

public inline fun <reified T : ScopedService> Context.getOrRegisterService(
    id: ServiceId,
    tag: ServiceTag,
    createService: () -> T,
): T {
    val existingService = getService<T>(id)
    if (existingService != null) return existingService
    val createdService = createService()
    serviceCatalog.register(id, tag, createdService)
    return createdService
}

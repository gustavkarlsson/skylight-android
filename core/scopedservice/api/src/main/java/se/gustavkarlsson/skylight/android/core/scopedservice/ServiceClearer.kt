package se.gustavkarlsson.skylight.android.core.scopedservice

public interface ServiceClearer {
    public fun clear(tags: Collection<ServiceTag>)
}

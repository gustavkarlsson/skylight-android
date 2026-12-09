package se.gustavkarlsson.skylight.android.lib.scopedservice

public interface ServiceClearer {
    public fun clear(tags: Collection<ServiceTag>)
}

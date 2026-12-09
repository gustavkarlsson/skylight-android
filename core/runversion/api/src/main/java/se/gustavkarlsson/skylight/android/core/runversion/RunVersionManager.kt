package se.gustavkarlsson.skylight.android.core.runversion

public interface RunVersionManager {
    public suspend fun isFirstRun(): Boolean
    public suspend fun signalRunCompleted()
}

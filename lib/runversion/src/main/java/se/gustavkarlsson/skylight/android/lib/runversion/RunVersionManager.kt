package se.gustavkarlsson.skylight.android.lib.runversion

public interface RunVersionManager {
    public suspend fun isFirstRun(): Boolean
    public suspend fun signalRunCompleted()
}

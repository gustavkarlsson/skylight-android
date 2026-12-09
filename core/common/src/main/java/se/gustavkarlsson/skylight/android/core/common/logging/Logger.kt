package se.gustavkarlsson.skylight.android.core.common.logging

public interface Logger {
    public fun isEnabledFor(level: Level): Boolean
    public fun log(level: Level, tag: String, throwable: Throwable?, message: String?)
    public enum class Level { VERBOSE, DEBUG, INFO, WARN, ERROR }
}

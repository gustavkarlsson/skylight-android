package se.gustavkarlsson.skylight.android.core.ui.compose

public sealed interface ToggleButtonState {
    public val visible: Boolean
    public val checked: Boolean

    public object Gone : ToggleButtonState {
        override val visible: Boolean = false
        override val checked: Boolean = false
    }

    public data class Enabled(override val checked: Boolean) : ToggleButtonState {
        override val visible: Boolean = true
    }
}

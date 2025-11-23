package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals

internal data class SnackbarVisualsImpl(
    override val message: String,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration,
    override val withDismissAction: Boolean,
) : SnackbarVisuals

@ConsistentCopyVisibility
data class SnackbarData private constructor(
    override val visuals: SnackbarVisuals,
    private val action: () -> Unit,
) : SnackbarData {

    constructor(
        message: String,
        actionLabel: String,
        action: () -> Unit,
        withDismissAction: Boolean = true,
        duration: SnackbarDuration = SnackbarDuration.Indefinite,
    ) : this(
        visuals = SnackbarVisualsImpl(
            message = message,
            actionLabel = actionLabel,
            duration = duration,
            withDismissAction = withDismissAction,
        ),
        action = action,
    )

    constructor(
        message: String,
        withDismissAction: Boolean = true,
        duration: SnackbarDuration = if (withDismissAction) SnackbarDuration.Indefinite else SnackbarDuration.Long,
    ) : this(
        visuals = SnackbarVisualsImpl(
            message = message,
            actionLabel = null,
            duration = duration,
            withDismissAction = withDismissAction,
        ),
        action = {},
    )

    override fun performAction() {
        action()
    }

    override fun dismiss() {}
}

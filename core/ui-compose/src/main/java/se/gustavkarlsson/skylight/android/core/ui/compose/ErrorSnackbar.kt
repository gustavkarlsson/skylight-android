package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
public fun ErrorSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
) {
    Snackbar(
        snackbarData = snackbarData,
        modifier = modifier,
        containerColor = Colors.error,
        contentColor = Colors.onError,
        actionColor = Colors.onError,
        dismissActionContentColor = Colors.onError,
    )
}

package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

internal class GooglePlayServicesScreenRenderer @Inject constructor() : ScreenRenderer<GooglePlayServicesScreen> {

    @Composable
    override fun Content(screen: GooglePlayServicesScreen) {
        val activity = checkNotNull(LocalActivity.current)
        val viewModel = hiltViewModel<GooglePlayServicesViewModel, GooglePlayServicesViewModel.Factory> {
            it.create(screen)
        }
        val viewState by viewModel.state.collectAsLifecycleAwareState()
        Content(
            errorSnackbarVisible = viewState.errorVisible,
            onInstallClicked = { viewState.onInstallClicked(activity) },
            onErrorSnackbarDismissed = viewState.onErrorSnackbarDismissed,
        )
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewContentError() {
    SkylightPreview {
        Content(
            errorSnackbarVisible = true,
            onInstallClicked = {},
            onErrorSnackbarDismissed = {},
        )
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewContentIdle() {
    SkylightPreview {
        Content(
            errorSnackbarVisible = false,
            onInstallClicked = {},
            onErrorSnackbarDismissed = {},
        )
    }
}

@Composable
private fun Content(
    errorSnackbarVisible: Boolean,
    onInstallClicked: () -> Unit,
    onErrorSnackbarDismissed: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = stringResource(R.string.google_play_services_install_failed)
    val dismissText = stringResource(CoreR.string.dismiss)
    LaunchedEffect(errorSnackbarVisible) {
        if (errorSnackbarVisible && snackbarHostState.currentSnackbarData == null) {
            snackbarHostState.showSnackbar(
                message = messageText,
                actionLabel = dismissText,
                duration = SnackbarDuration.Long,
            )
            onErrorSnackbarDismissed()
        }
    }
    FullScreenDialog(
        image = {
            Surface(
                shape = CircleShape,
                color = Colors.material.surfaceContainerLow,
            ) {
                Box(
                    modifier = Modifier.size(148.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        modifier = Modifier
                            .size(72.dp)
                            .offset(x = 5.dp),
                        painter = painterResource(R.drawable.ic_google_play_store),
                        contentScale = ContentScale.Fit,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Colors.onBackground),
                    )
                }
            }
        },
        title = { Text(stringResource(R.string.google_play_services_title)) },
        body = { Text(stringResource(R.string.google_play_services_desc)) },
        actions = {
            Button(
                onClick = onInstallClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text(stringResource(R.string.google_play_services_install))
            }
        },
        snackbarHostState = snackbarHostState,
    )
}

@Parcelize
internal data class GooglePlayServicesScreen(
    val target: List<Screen>,
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen

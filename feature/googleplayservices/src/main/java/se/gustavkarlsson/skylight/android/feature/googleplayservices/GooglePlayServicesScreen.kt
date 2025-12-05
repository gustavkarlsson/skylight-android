package se.gustavkarlsson.skylight.android.feature.googleplayservices

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.lib.navigation.Backstack
import se.gustavkarlsson.skylight.android.lib.navigation.Screen
import se.gustavkarlsson.skylight.android.lib.navigation.navigator
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.lib.ui.compose.Colors
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.lib.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.lib.ui.compose.SnackbarData
import se.gustavkarlsson.skylight.android.lib.ui.getOrRegisterService

private val VIEW_MODEL_ID = ServiceId("googlePlayServicesViewModel")

@Parcelize
internal data class GooglePlayServicesScreen(private val target: Backstack) : Screen {

    @IgnoredOnParcel
    override val type: Screen.Type = Screen.Type.GooglePlayServices

    @Composable
    override fun Content(activity: AppCompatActivity, tag: ServiceTag) {
        val viewModel = getOrRegisterService(VIEW_MODEL_ID, tag) {
            GooglePlayServicesViewModelComponent.build().viewModel
        }
        LaunchedEffect(key1 = null) {
            viewModel.success.collect {
                navigator.setBackstack(target)
            }
        }
        Content(
            onInstallClicked = { viewModel.installGooglePlayServices(activity) },
            errors = viewModel.errors,
        )
    }
}

@Composable
private fun Content(
    onInstallClicked: () -> Unit,
    errors: Flow<Unit>,
) {
    val errorMessage = stringResource(R.string.google_play_services_install_failed)
    FullScreenScaffold { contentPadding ->
        FullScreenDialog(
            contentPadding = contentPadding,
            image = {
                Image(
                    modifier = Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxWidth(0.4f),
                    painter = painterResource(R.drawable.ic_google_play_store),
                    contentScale = ContentScale.FillWidth,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(Colors.onBackground),
                )
            },
            title = {
                Text(stringResource(R.string.google_play_services_title))
            },
            body = {
                Text(stringResource(R.string.google_play_services_desc))
            },
            actions = {
                ExtendedFloatingActionButton(onClick = onInstallClicked) {
                    Text(stringResource(id = R.string.google_play_services_install))
                }
            },
            errorSnackbarMessages = errors.map {
                SnackbarData(
                    message = errorMessage,
                    withDismissAction = true,
                    duration = SnackbarDuration.Long,
                )
            },
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            onInstallClicked = {},
            errors = emptyFlow(),
        )
    }
}

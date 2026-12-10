package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import androidx.activity.compose.LocalActivity
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack
import kotlinx.parcelize.Parcelize

import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceCatalog
import se.gustavkarlsson.skylight.android.core.scopedservice.getService

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.ExtendedFloatingActionButton
import androidx.compose.material.SnackbarDuration
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.core.common.createViewModelEntryPoint
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.core.scopedservice.LocalServiceTag
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.ErrorSnackbar
import se.gustavkarlsson.skylight.android.core.ui.compose.ScreenBackground
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.core.scopedservice.getOrRegisterService
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

private val VIEW_MODEL_ID = ServiceId("googlePlayServicesViewModel")

internal class GooglePlayServicesScreenRenderer @Inject constructor(
    private val navigator: Navigator,
    private val serviceCatalog: ServiceCatalog,
) : ScreenRenderer<GooglePlayServicesScreen> {

    private fun optionalViewModel() = serviceCatalog.getService<GooglePlayServicesViewModel>(VIEW_MODEL_ID)

    @Composable
    override fun Content(screen: GooglePlayServicesScreen) {
        val activity = LocalActivity.current as AppCompatActivity
        val target = screen.target
        val viewModel = serviceCatalog.getOrRegisterService(VIEW_MODEL_ID, LocalServiceTag.current) {
            activity.createViewModelEntryPoint<GooglePlayServicesViewModelEntryPoint>().googlePlayServicesViewModel
        }
        val errorSnackbarVisible = viewModel.error.collectAsLifecycleAwareState()
        LaunchedEffect(key1 = null) {
            optionalViewModel()?.success?.collect {
                navigator.setBackstack(target)
            }
        }
        Content(
            errorSnackbarVisible = errorSnackbarVisible.value,
            onInstallClicked = { viewModel.installGooglePlayServices(activity) },
            onErrorSnackbarDismissed = viewModel::clearError,
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    Content(
        errorSnackbarVisible = true,
        onInstallClicked = {},
        onErrorSnackbarDismissed = {},
    )
}

@Composable
private fun Content(
    errorSnackbarVisible: Boolean,
    onInstallClicked: () -> Unit,
    onErrorSnackbarDismissed: () -> Unit,
) {
    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.systemBars.asPaddingValues())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(64.dp))
            Image(
                modifier = Modifier.fillMaxSize(0.6f),
                painter = painterResource(R.drawable.ic_google_play_store),
                contentScale = ContentScale.FillWidth,
                contentDescription = null,
                colorFilter = ColorFilter.tint(Colors.onBackground),
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.google_play_services_title),
                style = Typography.h5,
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.google_play_services_desc),
                style = Typography.body1,
            )
            Spacer(modifier = Modifier.weight(1f))
            ErrorSnackbar(errorSnackbarVisible, onErrorSnackbarDismissed)
            ExtendedFloatingActionButton(
                backgroundColor = Colors.primary,
                text = { Text(stringResource(id = R.string.google_play_services_install)) },
                onClick = onInstallClicked,
            )
        }
    }
}

@Composable
private fun ErrorSnackbar(
    errorSnackbarVisible: Boolean,
    onDismissed: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = stringResource(R.string.google_play_services_install_failed)
    val dismissText = stringResource(CoreR.string.dismiss)
    LaunchedEffect(key1 = errorSnackbarVisible) {
        if (errorSnackbarVisible && snackbarHostState.currentSnackbarData == null) {
            snackbarHostState.showSnackbar(
                message = messageText,
                actionLabel = dismissText,
                duration = SnackbarDuration.Long,
            )
            onDismissed()
        }
    }
    SnackbarHost(hostState = snackbarHostState) { snackbarData ->
        ErrorSnackbar(snackbarData)
    }
}

@Parcelize
internal data class GooglePlayServicesScreen(
    val target: List<Screen>,
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen

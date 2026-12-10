package se.gustavkarlsson.skylight.android.feature.about.impl

import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceCatalog
import se.gustavkarlsson.skylight.android.feature.about.AboutScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.core.common.createViewModelEntryPoint
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.core.scopedservice.LocalServiceTag
import se.gustavkarlsson.skylight.android.core.ui.compose.AutoMirroredIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.ScreenBackground
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.core.scopedservice.getOrRegisterService
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.ui.R as UiR

private val VIEW_MODE_ID = ServiceId("aboutViewModel")

internal class AboutScreenRenderer @Inject constructor(
    private val navigator: Navigator,
    private val serviceCatalog: ServiceCatalog,
) : ScreenRenderer<AboutScreen> {

    @Composable
    override fun Content(screen: AboutScreen) {
        val context = LocalContext.current
        val viewModel = serviceCatalog.getOrRegisterService(VIEW_MODE_ID, LocalServiceTag.current) {
            context.createViewModelEntryPoint<AboutViewModelEntryPoint>().aboutViewModel
        }
        val text = textRef(viewModel.detailsText)
        Content(
            text = text,
            onBackClicked = { navigator.closeScreen() },
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    Content(
        text = "Line1\nLine2",
        onBackClicked = {},
    )
}

@Composable
private fun Content(
    text: String,
    onBackClicked: () -> Unit,
) {
    ScreenBackground {
        Scaffold(
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets.statusBars,
                    navigationIcon = {
                        IconButton(onClick = onBackClicked) {
                            Icon(AutoMirroredIcons.ArrowBack, contentDescription = null)
                        }
                    },
                    title = {
                        Text(stringResource(CoreR.string.about))
                    },
                )
            },
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(64.dp))
                Image(
                    modifier = Modifier.fillMaxWidth(0.6f),
                    painter = painterResource(UiR.drawable.app_logo),
                    contentScale = ContentScale.FillWidth,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = stringResource(CoreR.string.app_name),
                    style = Typography.h4,
                )
                Spacer(modifier = Modifier.height(32.dp))
                Text(text = text, textAlign = TextAlign.Center)
            }
        }
    }
}

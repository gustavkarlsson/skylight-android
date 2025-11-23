package se.gustavkarlsson.skylight.android.feature.about

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.lib.navigation.Screen
import se.gustavkarlsson.skylight.android.lib.navigation.navigator
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.lib.ui.compose.LargeDialog
import se.gustavkarlsson.skylight.android.lib.ui.compose.ScreenBackground
import se.gustavkarlsson.skylight.android.lib.ui.compose.textRef
import se.gustavkarlsson.skylight.android.lib.ui.getOrRegisterService
import se.gustavkarlsson.skylight.android.core.R as CoreR
import se.gustavkarlsson.skylight.android.lib.ui.R as UiR

private val VIEW_MODE_ID = ServiceId("aboutViewModel")

@Parcelize
object AboutScreen : Screen {
    override val type: Screen.Type get() = Screen.Type.About

    @Composable
    override fun Content(activity: AppCompatActivity, tag: ServiceTag) {
        val viewModel = getOrRegisterService(VIEW_MODE_ID, tag) {
            AboutViewModelComponent.build().viewModel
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Content(
    text: String,
    onBackClicked: () -> Unit, // FIXME add support for back button in LargeDialog
) {
    ScreenBackground {
        LargeDialog(
            image = {
                Image(
                    modifier = Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxWidth(0.6f),
                    painter = painterResource(UiR.drawable.app_logo),
                    contentScale = ContentScale.FillWidth,
                    contentDescription = null,
                )
            },
            title = {
                Text(stringResource(CoreR.string.app_name))
            },
            body = {
                Text(text)
            },
        )
    }
}

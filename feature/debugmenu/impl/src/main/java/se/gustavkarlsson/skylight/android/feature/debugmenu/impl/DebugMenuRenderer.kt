package se.gustavkarlsson.skylight.android.feature.debugmenu.impl

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography

internal class DebugMenuRenderer @Inject constructor() : ScreenRenderer<DebugMenuScreen> {

    @Composable
    override fun Content(screen: DebugMenuScreen) {
        val viewModel = hiltViewModel<DebugMenuViewModel>()
        Content(onBackClicked = viewModel.state.onBackClicked)
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewContent() {
    SkylightPreview {
        Content(onBackClicked = {})
    }
}

@Composable
private fun Content(
    onBackClicked: () -> Unit,
) {
    FullScreenScaffold(
        onBackClick = onBackClicked,
        title = { Text(stringResource(R.string.debug_menu_title)) },
    ) { paddingValues ->
        Text(
            text = stringResource(R.string.debug_menu_placeholder),
            style = Typography.bodyMedium,
            color = Colors.onSurfaceVariant,
            modifier = Modifier.padding(paddingValues).padding(16.dp),
        )
    }
}

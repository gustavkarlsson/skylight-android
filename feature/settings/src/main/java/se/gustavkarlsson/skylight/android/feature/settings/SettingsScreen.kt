package se.gustavkarlsson.skylight.android.feature.settings

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.entities.TriggerLevel
import se.gustavkarlsson.skylight.android.lib.navigation.Screen
import se.gustavkarlsson.skylight.android.lib.navigation.navigator
import se.gustavkarlsson.skylight.android.lib.navigation.screens
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.IconsMirrored
import se.gustavkarlsson.skylight.android.lib.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.lib.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.lib.ui.compose.textRef
import se.gustavkarlsson.skylight.android.lib.ui.getOrRegisterService
import se.gustavkarlsson.skylight.android.core.R as CoreR

private val VIEW_MODE_ID = ServiceId("settingsViewModel")

@Parcelize
object SettingsScreen : Screen {
    override val type: Screen.Type get() = Screen.Type.Settings

    @Composable
    override fun Content(activity: AppCompatActivity, tag: ServiceTag) {
        val viewModel = getOrRegisterService(VIEW_MODE_ID, tag) {
            SettingsViewModelComponent.build().viewModel()
        }
        val viewState by viewModel.state.collectAsLifecycleAwareState()
        Content(
            notificationLevelText = textRef(viewState.triggerLevelText),
            placesWithTriggerLevelText = textRef(viewState.placesWithTriggerLevelText),
            triggerLevelItems = viewState.triggerLevelItems,
            onTriggerLevelChanged = { triggerLevel ->
                viewModel.onTriggerLevelChanged(triggerLevel)
            },
            onBackClicked = { navigator.closeScreen() },
            onAboutClicked = { navigator.goTo(screens.about) },
        ) { navigator.goTo(screens.privacyPolicy) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Content(
    notificationLevelText: String,
    placesWithTriggerLevelText: String,
    triggerLevelItems: List<TriggerLevelItem>,
    onTriggerLevelChanged: (TriggerLevel) -> Unit,
    onBackClicked: () -> Unit,
    onAboutClicked: () -> Unit,
    onPrivacyPolicyClicked: () -> Unit,
) {
    FullScreenScaffold {
        Scaffold( // FIXME Remove this scaffold
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
            ),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    navigationIcon = {
                        IconButton(onClick = onBackClicked) {
                            Icon(IconsMirrored.ArrowBack, contentDescription = null)
                        }
                    },
                    title = {
                        Text(stringResource(CoreR.string.settings))
                    },
                )
            },
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues),
            ) {
                TriggerLevelItem(
                    notificationLevelText,
                    placesWithTriggerLevelText,
                    triggerLevelItems,
                    onTriggerLevelChanged,
                )
                AboutItem(onClick = onAboutClicked)
                PrivacyPolicyItem(onClick = onPrivacyPolicyClicked)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TriggerLevelItem(
    triggerLevelText: String,
    placesWithTriggerLevelText: String,
    triggerLevelItems: List<TriggerLevelItem>,
    onTriggerLevelChanged: (TriggerLevel) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    if (showDialog) {
        SetTriggerLevelAlertDialog(
            items = triggerLevelItems,
            onTriggerLevelChanged = onTriggerLevelChanged,
            onDismiss = { showDialog = false },
        )
    }
    ListItem(
        modifier = Modifier.clickable { showDialog = true },
        leadingContent = {
            Icon(imageVector = Icons.Notifications, contentDescription = null)
        },
        headlineContent = {
            Text(text = stringResource(R.string.notify_title))
        },
        supportingContent = {
            Text(placesWithTriggerLevelText)
        },
        trailingContent = {
            Text(triggerLevelText)
        },
    )
}

@Composable
private fun SetTriggerLevelAlertDialog(
    items: List<TriggerLevelItem>,
    onTriggerLevelChanged: (TriggerLevel) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.notify_title))
        },
        text = {
            Column {
                for (item in items) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onTriggerLevelChanged(item.triggerLevel)
                                onDismiss()
                            }
                            .padding(8.dp),
                    ) {
                        RadioButton(
                            selected = item.selected,
                            onClick = null,
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(textRef(textRef = item.text))
                    }
                }
            }
        },
        confirmButton = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutItem(onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = {
            Text(text = stringResource(CoreR.string.about))
        },
        leadingContent = {
            Icon(imageVector = Icons.Info, contentDescription = null)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrivacyPolicyItem(onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = {
            Text(text = stringResource(CoreR.string.privacy_policy))
        },
        leadingContent = {
            Icon(imageVector = Icons.PrivacyTip, contentDescription = null)
        },
    )
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            notificationLevelText = "At low chance",
            placesWithTriggerLevelText = "2 places",
            triggerLevelItems = emptyList(),
            onTriggerLevelChanged = {},
            onBackClicked = {},
            onAboutClicked = {},
        ) {}
    }
}

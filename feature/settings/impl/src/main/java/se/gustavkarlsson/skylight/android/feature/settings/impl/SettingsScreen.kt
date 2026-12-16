package se.gustavkarlsson.skylight.android.feature.settings.impl

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.about.AboutScreen
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen
import se.gustavkarlsson.skylight.android.feature.settings.SettingsScreen
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

internal class SettingsScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<SettingsScreen> {

    @Composable
    override fun Content(screen: SettingsScreen) {
        val viewModel = hiltViewModel<SettingsViewModel>()
        val viewState by viewModel.state.collectAsLifecycleAwareState()
        Content(
            notificationLevelText = textRef(viewState.triggerLevelText),
            placesWithTriggerLevelText = textRef(viewState.placesWithTriggerLevelText),
            triggerLevelItems = viewState.triggerLevelItems,
            onTriggerLevelChanged = { triggerLevel ->
                viewModel.onTriggerLevelChanged(triggerLevel)
            },
            onBackClicked = { navigator.closeScreen() },
            onAboutClicked = { navigator.goTo(AboutScreen()) },
        ) { navigator.goTo(PrivacyPolicyScreen()) }
    }
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            notificationLevelText = "At medium chance",
            placesWithTriggerLevelText = "Enabled for 2 places",
            triggerLevelItems = emptyList(),
            onTriggerLevelChanged = {},
            onBackClicked = {},
            onAboutClicked = {},
        ) {}
    }
}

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
    FullScreenScaffold(
        onBackClick = onBackClicked,
        title = { Text(stringResource(CoreR.string.settings)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Colors.material.surfaceContainerLow,
            ) {
                Column {
                    TriggerLevelRow(
                        notificationLevelText = notificationLevelText,
                        placesWithTriggerLevelText = placesWithTriggerLevelText,
                        triggerLevelItems = triggerLevelItems,
                        onTriggerLevelChanged = onTriggerLevelChanged,
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        icon = SkylightIcons.Info,
                        title = stringResource(CoreR.string.about),
                        onClick = onAboutClicked,
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        icon = SkylightIcons.PrivacyTip,
                        title = stringResource(CoreR.string.privacy_policy),
                        onClick = onPrivacyPolicyClicked,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TriggerLevelRow(
    notificationLevelText: String,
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
    SettingsRow(
        icon = SkylightIcons.Notifications,
        title = stringResource(R.string.notify_title),
        subtitle = placesWithTriggerLevelText,
        trailing = {
            Surface(
                shape = RoundedCornerShape(50),
                color = Colors.material.primaryContainer,
            ) {
                Text(
                    text = notificationLevelText,
                    style = Typography.labelMedium,
                    color = Colors.material.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        },
        onClick = { showDialog = true },
    )
}

@Composable
private fun SettingsRow(
    icon: Int,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painter = painterResource(icon), contentDescription = null, tint = Colors.onSurfaceVariant)
        Spacer(Modifier.width(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = Typography.bodyLarge)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(text = subtitle, style = Typography.bodyMedium, color = Colors.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            trailing()
            Spacer(Modifier.width(12.dp))
        }
        Icon(
            painter = painterResource(SkylightIcons.ChevronRight),
            contentDescription = null,
            tint = Colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        color = Colors.material.outlineVariant,
        modifier = Modifier.padding(start = 72.dp),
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

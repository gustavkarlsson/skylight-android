package se.gustavkarlsson.skylight.android.feature.debugmenu.impl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef

internal class DebugMenuRenderer @Inject constructor() : ScreenRenderer<DebugMenuScreen> {

    @Composable
    override fun Content(screen: DebugMenuScreen) {
        val viewModel = hiltViewModel<DebugMenuViewModel>()
        val viewState by viewModel.state.collectAsLifecycleAwareState()
        Content(
            timeOverrideEnabled = viewState.timeOverrideEnabled,
            timeOverrideText = textRef(viewState.timeOverrideText),
            timePicker = viewState.timePicker,
            onTimeOverrideToggled = viewState.onTimeOverrideToggled,
            onSetTimeOverrideClicked = viewState.onSetTimeOverrideClicked,
            onBackClicked = viewState.onBackClicked,
        )
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewRealTime() {
    SkylightPreview {
        Content(
            timeOverrideEnabled = false,
            timeOverrideText = "Real time",
            timePicker = null,
            onTimeOverrideToggled = {},
            onSetTimeOverrideClicked = null,
            onBackClicked = {},
        )
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewTimeOverridden() {
    SkylightPreview {
        Content(
            timeOverrideEnabled = true,
            timeOverrideText = "21 Dec 2026, 22:00",
            timePicker = null,
            onTimeOverrideToggled = {},
            onSetTimeOverrideClicked = {},
            onBackClicked = {},
        )
    }
}

@Composable
private fun Content(
    timeOverrideEnabled: Boolean,
    timeOverrideText: String,
    timePicker: TimePickerState?,
    onTimeOverrideToggled: (Boolean) -> Unit,
    onSetTimeOverrideClicked: (() -> Unit)?,
    onBackClicked: () -> Unit,
) {
    FullScreenScaffold(
        onBackClick = onBackClicked,
        title = { Text(stringResource(R.string.debug_menu_title)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.debug_menu_time)) },
                supportingContent = {
                    Text(
                        text = timeOverrideText,
                        color = if (timeOverrideEnabled) Colors.material.primary else Colors.onSurfaceVariant,
                    )
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onSetTimeOverrideClicked != null) {
                            OutlinedButton(onClick = onSetTimeOverrideClicked) {
                                Text(stringResource(R.string.debug_menu_set))
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                        // The row's toggleable handles clicks, so the switch itself doesn't take them.
                        Switch(checked = timeOverrideEnabled, onCheckedChange = null)
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Colors.background),
                modifier = Modifier.toggleable(
                    value = timeOverrideEnabled,
                    role = Role.Switch,
                    onValueChange = onTimeOverrideToggled,
                ),
            )
        }
    }
    when (timePicker) {
        is TimePickerState.PickDate -> DatePickerStep(timePicker)
        is TimePickerState.PickTime -> TimePickerStep(timePicker)
        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerStep(step: TimePickerState.PickDate) {
    val state = rememberDatePickerState(initialSelectedDateMillis = step.initialDateUtcMillis)
    DatePickerDialog(
        onDismissRequest = step.onDismissed,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let(step.onDatePicked) },
                enabled = state.selectedDateMillis != null,
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = step.onDismissed) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerStep(step: TimePickerState.PickTime) {
    val state = rememberTimePickerState(initialHour = step.initialHour, initialMinute = step.initialMinute)
    TimePickerDialog(
        onDismissRequest = step.onDismissed,
        title = { Text(stringResource(R.string.debug_menu_select_time)) },
        confirmButton = {
            TextButton(onClick = { step.onTimePicked(state.hour, state.minute) }) {
                Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = step.onDismissed) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    ) {
        TimePicker(state = state)
    }
}

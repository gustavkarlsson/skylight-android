package se.gustavkarlsson.skylight.android.feature.debugmenu.impl

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
            timeOverrideText = textRef(viewState.timeOverrideText),
            timePicker = viewState.timePicker,
            onTimeOverrideClicked = viewState.onTimeOverrideClicked,
            onTimeOverrideReset = viewState.onTimeOverrideReset,
            onBackClicked = viewState.onBackClicked,
        )
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewRealTime() {
    SkylightPreview {
        Content(
            timeOverrideText = "Real time",
            timePicker = null,
            onTimeOverrideClicked = {},
            onTimeOverrideReset = null,
            onBackClicked = {},
        )
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewTimeOverridden() {
    SkylightPreview {
        Content(
            timeOverrideText = "21 Dec 2026, 22:00",
            timePicker = null,
            onTimeOverrideClicked = {},
            onTimeOverrideReset = {},
            onBackClicked = {},
        )
    }
}

@Composable
private fun Content(
    timeOverrideText: String,
    timePicker: TimePickerState?,
    onTimeOverrideClicked: () -> Unit,
    onTimeOverrideReset: (() -> Unit)?,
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
                supportingContent = { Text(timeOverrideText) },
                trailingContent = onTimeOverrideReset?.let { onReset ->
                    {
                        TextButton(onClick = onReset) {
                            Text(stringResource(R.string.debug_menu_reset))
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Colors.background),
                modifier = Modifier.clickable(onClick = onTimeOverrideClicked),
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

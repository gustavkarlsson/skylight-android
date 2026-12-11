package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
private fun PreviewSearchField() {
    SearchField(
        modifier = Modifier,
        state = SearchFieldState.Inactive,
        inactiveText = "Current location",
        placeholderText = "Enter your search term",
        onStateChanged = {},
    )
}

// TODO Fix flickering when focus changes
@OptIn(ExperimentalComposeUiApi::class)
@Composable
public fun SearchField(
    modifier: Modifier = Modifier,
    state: SearchFieldState,
    inactiveText: String,
    placeholderText: String,
    textStyle: TextStyle = LocalTextStyle.current,
    onStateChanged: (SearchFieldState) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    var canClearFocus by remember { mutableStateOf(false) } // Prevents clearing focus when started as Inactive
    val active = state is SearchFieldState.Active
    val activeText = (state as? SearchFieldState.Active)?.text
    SideEffect {
        when {
            active -> {
                focusRequester.requestFocus()
                canClearFocus = true
            }
            canClearFocus -> focusManager.clearFocus(force = true)
        }
    }
    TextField(
        modifier = modifier
            .focusRequester(focusRequester)
            .onFocusChanged { focus ->
                val newState = if (focus.isFocused) {
                    SearchFieldState.Active(activeText ?: "")
                } else {
                    SearchFieldState.Inactive
                }
                onStateChanged(newState)
            },
        textStyle = textStyle,
        value = activeText ?: inactiveText,
        singleLine = true,
        trailingIcon = if (!activeText.isNullOrEmpty()) {
            {
                IconButton(
                    onClick = {
                        val newState = SearchFieldState.Active("")
                        onStateChanged(newState)
                    },
                ) {
                    Icon(
                        painter = painterResource(SkylightIcons.Close),
                        contentDescription = null,
                    )
                }
            }
        } else {
            null
        },
        placeholder = {
            Text(placeholderText)
        },
        onValueChange = { newText ->
            val newState = if (active) {
                SearchFieldState.Active(newText)
            } else {
                SearchFieldState.Inactive
            }
            onStateChanged(newState)
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Colors.tertiary,
        ),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        keyboardActions = KeyboardActions { keyboardController?.hide() },
    )
}

public sealed interface SearchFieldState {
    public object Inactive : SearchFieldState
    public data class Active(val text: String) : SearchFieldState
}

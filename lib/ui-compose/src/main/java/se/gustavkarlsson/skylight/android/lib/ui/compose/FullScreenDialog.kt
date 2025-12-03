package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.receiveAsFlow
import se.gustavkarlsson.skylight.android.core.utils.mapState
import se.gustavkarlsson.skylight.android.lib.navigation.navigator

@Composable
fun FullScreenDialog(
    modifier: Modifier = Modifier,
    image: @Composable () -> Unit,
    title: @Composable () -> Unit,
    body: @Composable () -> Unit,
    actions: @Composable ColumnScope.() -> Unit = {},
    errorSnackbarMessages: Flow<SnackbarData> = emptyFlow(),
    allowBackButton: Boolean = true,
) {
    Box(modifier = modifier.background(Colors.background)) {
        Column(
            modifier = Modifier
                .matchParentSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(0.5f))

            image()

            Spacer(modifier = Modifier.weight(0.25f))
            Spacer(modifier = Modifier.height(16.dp))

            CompositionLocalProvider(
                LocalTextStyle provides Typography.headlineLarge.copy(textAlign = TextAlign.Center),
            ) {
                title()
            }

            Spacer(modifier = Modifier.height(16.dp))

            body()

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(16.dp))

            actions()
        }

        if (allowBackButton) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Start),
                    )
                    .padding(start = 4.dp, top = 8.dp),
            ) {
                AutomaticBackButton()
            }
        }

        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(errorSnackbarMessages) {
            errorSnackbarMessages.collectLatest { snackbarData ->
                val result = snackbarHostState.showSnackbar(snackbarData.visuals)
                when (result) {
                    SnackbarResult.ActionPerformed -> snackbarData.performAction()
                    SnackbarResult.Dismissed -> snackbarData.dismiss()
                }
            }
        }
        SnackbarHost(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .animateContentSize(),
            hostState = snackbarHostState,
        ) { snackbarData ->
            ErrorSnackbar(snackbarData)
        }
    }
}

@Composable
private fun AutomaticBackButton() {
    if (LocalInspectionMode.current) {
        BackButton(onClick = {})
    } else {
        val showBackButton by navigator.backstackChanges.mapState { it.new.screens.size > 1 }.collectAsState()
        if (showBackButton) {
            BackButton(onClick = navigator::closeScreen)
        }
    }
}

@Composable
private fun BackButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(modifier = modifier, onClick = onClick) {
        Icon(IconsMirrored.ArrowBack, contentDescription = null)
    }
}

@Preview
@Composable
private fun PreviewFullScreenDialog() {
    SkylightTheme {
        val snackbarChannel = remember {
            Channel<SnackbarData>(Channel.CONFLATED).also { channel ->
                channel.trySend(SnackbarData("An error has occurred"))
            }
        }
        FullScreenDialog(
            modifier = Modifier
                .background(Color.White)
                .size(height = 800.dp, width = 450.dp),
            image = {
                Icon(
                    modifier = Modifier.size(160.dp),
                    imageVector = Icons.MyLocation,
                    contentDescription = null,
                    tint = Colors.onBackground,
                )
            },
            title = {
                Text(text = "Title")
            },
            body = {
                Text(text = "Lorem ipsum dolor sit amet consectetur adipiscing elit. Vestibulum ante ipsum primis.")
            },
            actions = {
                ExtendedFloatingActionButton(
                    onClick = {
                        snackbarChannel.trySend(
                            SnackbarData(
                                message = "I have an action",
                                actionLabel = "Another one!",
                                action = { snackbarChannel.trySend(SnackbarData("Whoaa")) },
                            ),
                        )
                    },
                ) {
                    Text(text = "Primary action")
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    onClick = {
                        snackbarChannel.trySend(
                            SnackbarData(
                                message = "Disappearing soon",
                                duration = SnackbarDuration.Short,
                            ),
                        )
                    },
                ) {
                    Text(text = "Secondary action")
                }
            },
            errorSnackbarMessages = snackbarChannel.receiveAsFlow(),
        )
    }
}

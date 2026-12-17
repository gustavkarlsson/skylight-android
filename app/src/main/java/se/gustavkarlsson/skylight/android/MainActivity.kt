package se.gustavkarlsson.skylight.android

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.RootOverlay
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack
import se.gustavkarlsson.skylight.android.feature.main.MainScreen
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.service.places.getPlaceId
import java.util.Optional
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    internal lateinit var navigator: Navigator

    @Inject
    internal lateinit var navigationHost: NavigationHost

    @Inject
    internal lateinit var selectedPlaceRepository: SelectedPlaceRepository

    @Inject
    internal lateinit var rootOverlay: Optional<RootOverlay>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is dark-only, so the system bars always get light icons
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        intent?.getPlaceId()?.let { placeId ->
            onNewPlaceId(placeId)
        }
        setContent {
            SkylightTheme {
                // Shows behind screens during transitions, such as predictive back
                Box(modifier = Modifier.fillMaxSize().background(Colors.background)) {
                    navigationHost.Content()
                    if (rootOverlay.isPresent) {
                        rootOverlay.get().Content()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getPlaceId()?.let { placeId ->
            onNewPlaceId(placeId)
        }
    }

    private var onNewPlaceJob: Job? = null
    private fun onNewPlaceId(placeId: PlaceId) {
        onNewPlaceJob?.cancel()
        onNewPlaceJob = lifecycleScope.launch {
            selectedPlaceRepository.set(placeId)
            navigator.setBackstack(listOf(MainScreen()))
        }
    }
}

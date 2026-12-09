package se.gustavkarlsson.skylight.android.feature.main.impl.state

import com.ioki.textref.TextRef
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.core.common.utils.throttleLatest
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.service.geocoder.Geocoder
import se.gustavkarlsson.skylight.android.service.geocoder.GeocodingError
import se.gustavkarlsson.skylight.android.service.geocoder.GeocodingResult
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion
import se.gustavkarlsson.skylight.android.core.ui.compose.SearchFieldState
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class ContinuouslySearchAction(
    private val searchChannel: ReceiveChannel<SearchFieldState>,
    private val geocoder: Geocoder,
    private val queryThrottleDuration: Duration,
) : Action<State> {

    @Inject
    constructor(
        searchChannel: ReceiveChannel<@JvmSuppressWildcards SearchFieldState>,
        geocoder: Geocoder,
    ) : this(
        searchChannel = searchChannel,
        geocoder = geocoder,
        queryThrottleDuration = 500.milliseconds,
    )

    override suspend fun execute(stateFlow: AtomicStateFlow<State>): Unit = coroutineScope {
        launch {
            searchChannel.consumeEach { searchFieldState ->
                stateFlow.update {
                    updateSearch(searchFieldState)
                }
            }
        }

        stateFlow
            .map { it.search }
            .distinctUntilChangedBy { search ->
                if (search is Search.Active) {
                    search.query.trim()
                } else {
                    null
                }
            }
            .filterIsInstance<Search.Active>()
            .map { search -> search.query.trim() }
            .filter { query -> query.isNotBlank() }
            .throttleLatest(queryThrottleDuration)
            .collectLatest { query ->
                // TODO Ensure no race condition
                launch {
                    val currentLocation = stateFlow.value.currentLocation.getOrNull()?.getOrNull()
                    val result = geocoder.geocode(query, biasAround = currentLocation)
                    stateFlow.update { update(result) }
                }
            }
    }

    private fun State.updateSearch(searchFieldState: SearchFieldState): State {
        val newSearch = when (searchFieldState) {
            SearchFieldState.Inactive -> Search.Inactive
            is SearchFieldState.Active -> {
                val query = searchFieldState.text
                if (query.isBlank()) {
                    Search.Active.Blank(query)
                } else {
                    when (val search = search) {
                        Search.Inactive, is Search.Active.Blank -> {
                            Search.Active.Filled(query, emptyList())
                        }

                        is Search.Active.Error -> search.copy(query)
                        is Search.Active.Filled -> search.copy(query)
                    }
                }
            }
        }
        return when (this) {
            is State.Loading -> copy(search = newSearch)
            is State.Ready -> copy(search = newSearch)
        }
    }

    private fun State.update(result: GeocodingResult): State {
        val search = search
        if (search !is Search.Active) return this

        val newSearch = result.fold(
            ifLeft = { error ->
                val text = when (error) {
                    GeocodingError.Io -> TextRef.stringRes(R.string.place_search_failed_io)
                    GeocodingError.Server -> TextRef.stringRes(R.string.place_search_failed_server_response)
                    GeocodingError.Unknown -> TextRef.stringRes(R.string.place_search_failed_generic)
                }
                search.update(search.suggestions, text)
            },
            ifRight = { suggestions ->
                search.update(suggestions)
            },
        )
        return when (this) {
            is State.Loading -> copy(search = newSearch)
            is State.Ready -> copy(search = newSearch)
        }
    }

    private fun Search.Active.update(
        suggestions: List<PlaceSuggestion>,
        errorText: TextRef? = null,
    ): Search {
        if (this is Search.Active.Blank) return this
        return when {
            errorText != null -> Search.Active.Error(query, errorText)
            else -> Search.Active.Filled(query, suggestions)
        }
    }
}

package se.gustavkarlsson.skylight.android.feature.privacypolicy.impl

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen

@HiltViewModel
internal class PrivacyPolicyViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableMarkdownText = MutableStateFlow("")
    val markdownText: StateFlow<String> = mutableMarkdownText

    init {
        viewModelScope.launch {
            val markdown = withContext(Dispatchers.IO) {
                context.resources.openRawResource(R.raw.privacy_policy).bufferedReader().readText()
            }
            mutableMarkdownText.value = markdown
        }
    }

    fun onBackClick() = navigator.closeScreen()
}

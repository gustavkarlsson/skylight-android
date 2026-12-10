package se.gustavkarlsson.skylight.android.feature.about.impl

import androidx.lifecycle.ViewModel
import com.ioki.textref.TextRef
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.VersionCode
import se.gustavkarlsson.skylight.android.core.common.VersionName

@HiltViewModel
internal class AboutViewModel(
    private val showDevelopData: Boolean,
    private val versionCode: Int,
    private val versionName: String,
) : ViewModel() {

    @Inject
    constructor(
        @VersionCode versionCode: Int,
        @VersionName versionName: String,
    ) : this(
        showDevelopData = BuildConfig.DEVELOP,
        versionCode = versionCode,
        versionName = versionName,
    )

    val detailsText: TextRef = createDetailsText()

    private fun createDetailsText(): TextRef {
        val lines = getTextLines()
        val formatString = lines.joinToString(separator = "\n") { "%s" }
        return TextRef.string(formatString, *lines.toTypedArray())
    }

    private fun getTextLines(): List<TextRef> =
        listOfNotNull(
            TextRef.stringRes(R.string.about_app_by, TextRef.stringRes(R.string.author)),
            TextRef.stringRes(R.string.about_version_name, versionName),
            if (showDevelopData) TextRef.stringRes(R.string.about_version_code, versionCode) else null,
        )
}

package se.gustavkarlsson.skylight.android.feature.about.impl

import com.ioki.textref.TextRef
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.VersionCode
import se.gustavkarlsson.skylight.android.core.common.VersionName
import se.gustavkarlsson.skylight.android.core.common.ViewModelScope
import se.gustavkarlsson.skylight.android.core.scopedservice.ScopedService

@ViewModelScope
internal class AboutViewModel(
    private val showDevelopData: Boolean,
    private val versionCode: Int,
    private val versionName: String,
) : ScopedService {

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

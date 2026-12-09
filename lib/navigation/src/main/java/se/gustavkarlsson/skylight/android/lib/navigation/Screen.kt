package se.gustavkarlsson.skylight.android.lib.navigation

import android.os.Parcelable
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag

public interface Screen : Parcelable {
    public val type: Type
    public val scopeStart: String? get() = null

    @Composable
    public fun Content(activity: AppCompatActivity, tag: ServiceTag)

    public enum class Type {
        Intro,
        GooglePlayServices,
        Main,
        About,
        Settings,
        PrivacyPolicy,
    }
}

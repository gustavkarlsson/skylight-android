package se.gustavkarlsson.skylight.android.service.geomaglocation.impl

import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation

import com.ioki.textref.TextRef
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import java.util.Locale

internal class GeomagLocationFormatter @Inject constructor(
    private val locale: @JvmSuppressWildcards () -> Locale,
) : Formatter<GeomagLocation> {
    override fun format(value: GeomagLocation): TextRef {
        val latitude = value.latitude
        val text = String.format(locale(), "%.0f°", latitude)
        return TextRef.string(text)
    }
}

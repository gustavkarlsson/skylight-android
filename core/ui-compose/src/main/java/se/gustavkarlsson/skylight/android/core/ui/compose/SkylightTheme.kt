package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The app's colours: the Material [ColorScheme], plus room for colours of our own.
 */
@Immutable
public class SkylightColors internal constructor(
    public val material: ColorScheme,
) {
    public val primary: Color get() = material.primary
    public val tertiary: Color get() = material.tertiary
    public val background: Color get() = material.background
    public val onBackground: Color get() = material.onBackground
    public val surface: Color get() = material.surface
    public val onSurface: Color get() = material.onSurface
    public val onSurfaceVariant: Color get() = material.onSurfaceVariant
    public val error: Color get() = material.error
    public val onError: Color get() = material.onError

    /** Behind things that hold the chance back, without being errors. */
    public val cautionContainer: Color get() = CautionContainer
    public val onCautionContainer: Color get() = OnCautionContainer

    /**
     * The colour of a chance from 0 to 1: red for none, amber halfway and green at best. Values outside 0..1 are
     * clamped.
     */
    public fun chance(value: Float): Color {
        val clamped = value.coerceIn(0f, 1f)
        return if (clamped < 0.5f) {
            lerp(ChanceNone, ChanceHalf, clamped * 2)
        } else {
            lerp(ChanceHalf, ChanceBest, (clamped - 0.5f) * 2)
        }
    }
}

private val ChanceNone = Color(0xFFFF8A80)
private val ChanceHalf = Color(0xFFFFD54F)
private val ChanceBest = Color(0xFF69F0AE)
private val CautionContainer = Color(0xFF4A3F12)
private val OnCautionContainer = Color(0xFFFFE38A)

// background linked to the app's colors.xml
private val darkScheme = darkColorScheme(
    primary = Color(0xFF82D5C9),
    onPrimary = Color(0xFF003732),
    primaryContainer = Color(0xFF005049),
    onPrimaryContainer = Color(0xFF9EF2E5),
    secondary = Color(0xFF82D5C9),
    onSecondary = Color(0xFF003732),
    secondaryContainer = Color(0xFF005048),
    onSecondaryContainer = Color(0xFF9EF2E5),
    tertiary = Color(0xFFFFB0CB),
    onTertiary = Color(0xFF541D35),
    tertiaryContainer = Color(0xFF6F334B),
    onTertiaryContainer = Color(0xFFFFD9E4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1513),
    onBackground = Color(0xFFDDE4E1),
    surface = Color(0xFF0E1513),
    onSurface = Color(0xFFDDE4E1),
    surfaceVariant = Color(0xFF3F4947),
    onSurfaceVariant = Color(0xFFBEC9C6),
    outline = Color(0xFF899390),
    outlineVariant = Color(0xFF3F4947),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFDDE4E1),
    inverseOnSurface = Color(0xFF2B3230),
    inversePrimary = Color(0xFF006A61),
    surfaceDim = Color(0xFF0E1513),
    surfaceBright = Color(0xFF343A39),
    surfaceContainerLowest = Color(0xFF090F0E),
    surfaceContainerLow = Color(0xFF161D1C),
    surfaceContainer = Color(0xFF1A2120),
    surfaceContainerHigh = Color(0xFF252B2A),
    surfaceContainerHighest = Color(0xFF303635),
)

private val darkColors = SkylightColors(darkScheme)

private val LocalColors = staticCompositionLocalOf { darkColors }

/** The app's theme. The app is dark-only, so there is no light variant and no dynamic colour. */
@Composable
public fun SkylightTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalColors provides darkColors) {
        MaterialTheme(colorScheme = darkColors.material) {
            // Content outside a Surface would otherwise default to black
            CompositionLocalProvider(LocalContentColor provides darkColors.onBackground, content)
        }
    }
}

public val Colors: SkylightColors
    @Composable
    get() = LocalColors.current

public val Typography: Typography
    @Composable
    get() = MaterialTheme.typography

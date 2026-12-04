package com.vknxworks.lijnctrl.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.lijnctrl.R

/** One Ctrl / Signal palette. [CtrlColors.Dark] and [CtrlColors.Light] are the two; screens read the current one. */
@Immutable
data class CtrlPalette(
    val isDark: Boolean,
    /** Accent as a fill: hero cards, primary buttons, the selected tab, switch tracks, PIN cells. */
    val accent: Color,
    val onAccent: Color,
    /** Accent as text or an icon on the background (wordmark slash, LIVE, links, focused fields). */
    val accentText: Color,
    val background: Color,
    val surface: Color,
    val raised: Color,
    val outline: Color,
    val controlOutline: Color,
    val divider: Color,
    val onBackground: Color,
    val muted: Color,
    val inactive: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val switchOffTrack: Color,
    val switchOffKnob: Color,
    val pinEmpty: Color,
    val progressTrack: Color,
    val progressFill: Color,
)

val LocalCtrlColors = staticCompositionLocalOf { CtrlColors.Dark }

/**
 * Ctrl / Signal: the shared look of the Ctrl series, dark or light following the phone's setting.
 * The accent is defined once here ([ACCENT]); everything else reads the current palette through these
 * properties (or [LocalCtrlColors]).
 */
object CtrlColors {
    private val ACCENT get() = PulseAccent.fill(Color(0xFFFACC15))
    private val ON_ACCENT = Color(0xFF000000)

    /** The app's own colour: the seed of every tone when wallpaper colours are off or unavailable. */
    private val TonalSeed = Color(0xFFFACC15)

    /** Ctrl Tonal: the palettes below with their tones from the wallpaper (or [TonalSeed]). */
    val Dark: CtrlPalette get() = BaseDark.withTonal(PulseAccent.tonal(TonalSeed, true))

    val Light: CtrlPalette get() = BaseLight.withTonal(PulseAccent.tonal(TonalSeed, false))

    private val BaseDark get() = CtrlPalette(
        isDark = true,
        accent = ACCENT,
        onAccent = ON_ACCENT,
        accentText = ACCENT,
        background = Color(0xFF000000),
        surface = Color(0xFF111215),
        raised = Color(0xFF1A1B1F),
        outline = Color(0xFF111215),
        controlOutline = Color(0xFF1F2025),
        divider = Color(0xFF1C1D22),
        onBackground = Color(0xFFF4F5F7),
        muted = Color(0xFF8E929B),
        inactive = Color(0xFF7A7E87),
        error = Color(0xFFFB7185),
        onError = Color(0xFF000000),
        errorContainer = Color(0xFF2A1416),
        switchOffTrack = Color(0xFF26272D),
        switchOffKnob = Color(0xFF7A7E87),
        pinEmpty = Color(0xFF2E2F35),
        progressTrack = Color(0xFF1F2025),
        progressFill = Color(0xFFF4F5F7),
    )

    /** "Signal Light". The accent fill stays the same; accent text is darker so it reads on white. */
    private val BaseLight get() = CtrlPalette(
        isDark = false,
        accent = ACCENT,
        onAccent = ON_ACCENT,
        accentText = PulseAccent.ink(Color(0xFFA16207)),
        background = Color(0xFFF3F4F7),
        surface = Color(0xFFFFFFFF),
        raised = Color(0xFFE9EBEF),
        outline = Color(0xFFFFFFFF),
        controlOutline = Color(0xFFD9DCE2),
        divider = Color(0xFFECEEF1),
        onBackground = Color(0xFF111216),
        muted = Color(0xFF5E626C),
        inactive = Color(0xFF747882),
        error = Color(0xFFD12B4A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFBE9E9),
        switchOffTrack = Color(0xFFDADDE3),
        switchOffKnob = Color(0xFF747882),
        pinEmpty = Color(0xFFCDD1D8),
        progressTrack = Color(0xFFE3E6EA),
        progressFill = Color(0xFF111216),
    )

    private val p: CtrlPalette @Composable @ReadOnlyComposable get() = LocalCtrlColors.current

    val Accent: Color @Composable @ReadOnlyComposable get() = p.accent
    val OnAccent: Color @Composable @ReadOnlyComposable get() = p.onAccent
    val AccentText: Color @Composable @ReadOnlyComposable get() = p.accentText
    val Background: Color @Composable @ReadOnlyComposable get() = p.background
    val Surface: Color @Composable @ReadOnlyComposable get() = p.surface
    val Raised: Color @Composable @ReadOnlyComposable get() = p.raised
    /** Card borders. */
    val Outline: Color @Composable @ReadOnlyComposable get() = p.outline
    /** Borders on controls (buttons, fields, the tab bar). */
    val ControlOutline: Color @Composable @ReadOnlyComposable get() = p.controlOutline
    val Divider: Color @Composable @ReadOnlyComposable get() = p.divider
    val OnBackground: Color @Composable @ReadOnlyComposable get() = p.onBackground
    val Muted: Color @Composable @ReadOnlyComposable get() = p.muted
    /** Disabled, stopped, timetable-only. */
    val Inactive: Color @Composable @ReadOnlyComposable get() = p.inactive
    val Error: Color @Composable @ReadOnlyComposable get() = p.error
    val SwitchOffTrack: Color @Composable @ReadOnlyComposable get() = p.switchOffTrack
    val SwitchOffKnob: Color @Composable @ReadOnlyComposable get() = p.switchOffKnob
    val PinEmpty: Color @Composable @ReadOnlyComposable get() = p.pinEmpty
    val ProgressTrack: Color @Composable @ReadOnlyComposable get() = p.progressTrack
    val ProgressFill: Color @Composable @ReadOnlyComposable get() = p.progressFill
}

/** Corner sizes of the Ctrl series. */
object CtrlShapes {
    val Card = RoundedCornerShape(22.dp)
    val Hero = RoundedCornerShape(30.dp)
    val Control = RoundedCornerShape(16.dp)
    val Button = RoundedCornerShape(percent = 50)
    val Square = RoundedCornerShape(14.dp)
    val Badge = RoundedCornerShape(9.dp)
    val Dot = RoundedCornerShape(percent = 50)
}

val CardBorder: BorderStroke @Composable @ReadOnlyComposable get() = BorderStroke(1.dp, CtrlColors.Outline)
val ControlBorder: BorderStroke @Composable @ReadOnlyComposable get() = BorderStroke(1.dp, CtrlColors.ControlOutline)

/** The 1dp edge on dialogs (their own shape is 26dp, from the theme). */
val CtrlDialogModifier: Modifier @Composable @ReadOnlyComposable get() = Modifier.border(1.dp, CtrlColors.Outline, RoundedCornerShape(26.dp))

private fun scheme(c: CtrlPalette): ColorScheme {
    // Material's "primary" is mostly text and icons (links, selected items, pickers), so it takes the accent text
    // colour; fills that should be the accent use CtrlColors.Accent directly.
    val primary = c.accentText
    val onPrimary = if (c.isDark) c.onAccent else Color.White
    val base = if (c.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = c.accent,
        onPrimaryContainer = c.onAccent,
        inversePrimary = c.accent,
        secondary = c.onBackground,
        onSecondary = c.background,
        secondaryContainer = c.raised,
        onSecondaryContainer = c.onBackground,
        tertiary = c.onBackground,
        onTertiary = c.background,
        tertiaryContainer = c.raised,
        onTertiaryContainer = c.onBackground,
        background = c.background,
        onBackground = c.onBackground,
        surface = c.surface,
        onSurface = c.onBackground,
        surfaceVariant = c.raised,
        onSurfaceVariant = c.muted,
        // Same as surface, so elevated surfaces aren't tinted with the accent.
        surfaceTint = c.surface,
        inverseSurface = c.onBackground,
        inverseOnSurface = c.background,
        surfaceBright = c.raised,
        surfaceDim = c.background,
        surfaceContainerLowest = c.background,
        surfaceContainerLow = c.surface,
        surfaceContainer = c.surface,
        surfaceContainerHigh = c.surface,
        surfaceContainerHighest = c.raised,
        outline = c.controlOutline,
        outlineVariant = c.outline,
        scrim = if (c.isDark) Color(0xCC000000) else Color(0x66000000),
        error = c.error,
        onError = c.onError,
        errorContainer = c.errorContainer,
        onErrorContainer = c.onBackground,
    )
}

/** The phone's own system font (Roboto, or the manufacturer's): all UI text and headings. */
val SystemSans: FontFamily = FontFamily.Default

/** JetBrains Mono (SIL OFL 1.1): numbers, times, data readouts, section labels and the wordmark. */
val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
)

private fun style(size: Int, line: Int, weight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = SystemSans,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.em,
)

private val AppTypography = Typography(
    displayLarge = style(56, 58, 700, -0.04),
    displayMedium = style(48, 50, 700, -0.04),
    displaySmall = style(36, 40, 700, -0.035),
    headlineLarge = style(40, 42, 700, -0.035),
    headlineMedium = style(30, 34, 700, -0.03),
    headlineSmall = style(24, 28, 700, -0.02),
    titleLarge = style(20, 26, 600, -0.01),
    titleMedium = style(18, 24, 600),
    titleSmall = style(15, 20, 600),
    bodyLarge = style(16, 22, 400),
    bodyMedium = style(14, 20, 400),
    bodySmall = style(12, 17, 400),
    labelLarge = style(14, 20, 600),
    labelMedium = style(12, 16, 500),
    labelSmall = style(11, 14, 500, 0.02),
)

/** Text styles beyond Material's scale. */
object CtrlType {
    /** Section headers: mono, uppercase (call .uppercase()), tracked out, muted. */
    val Label = TextStyle(
        fontFamily = SystemSans,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.em,
    )
    val Wordmark = TextStyle(
        fontFamily = SystemSans,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.em,
    )
    /** Small data: stop numbers, clock times next to a countdown, "LIVE". */
    val Data = TextStyle(fontFamily = SystemSans, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
    val DataSmall = TextStyle(fontFamily = SystemSans, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.em)
    /** A time or count in a list row. */
    val Readout = TextStyle(fontFamily = SystemSans, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.02).em)
    /** The big countdown on a hero card. */
    val Countdown = TextStyle(fontFamily = SystemSans, fontSize = 72.sp, lineHeight = 68.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.06).em)
    val Key = TextStyle(fontFamily = SystemSans, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium)
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

/** Horizontal page margin used everywhere. */
val Gutter = 20.dp

/**
 * Follows the phone: dark when the system is dark, Signal Light otherwise. There's no in-app theme choice and
 * no wallpaper colours, so every Ctrl app looks the same.
 */
@Composable
fun LijnCtrlTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val pulseContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember(pulseContext.resources.configuration) { PulseAccent.load(pulseContext); 0 }
    val palette = if (dark) CtrlColors.Dark else CtrlColors.Light
    CompositionLocalProvider(LocalCtrlColors provides palette) {
        MaterialTheme(colorScheme = scheme(palette), typography = AppTypography, shapes = AppShapes, content = content)
    }
}

/** Ctrl Tonal: a palette with its backgrounds, text, accent text and controls taken from [t]. */
private fun CtrlPalette.withTonal(t: Tonal) = copy(
    accentText = t.primary,
    background = t.background,
    surface = t.surface,
    raised = t.raised,
    outline = t.raised,
    controlOutline = t.highest,
    divider = t.raised,
    muted = t.muted,
    switchOffTrack = t.highest,
    switchOffKnob = t.muted,
    pinEmpty = t.highest,
    progressTrack = t.raised,
)

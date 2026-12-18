package com.totalpower.anatomy

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Dark studio palette ─────────────────────────────────────────────────────
// Near-black background, accent blue and gold — the design language of the
// anatomy explainer videos. The app is always dark (no light variant).
val StudioBackground = Color(0xFF010106)
val StudioSurface = Color(0xFF0B0B17)
val StudioSurfaceHigh = Color(0xFF171726)
val AccentBlue = Color(0xFF66B3FF)
val AccentGold = Color(0xFFFFCF55)
val StrengthRed = Color(0xFFFF6E6E)
val HypertrophyGold = AccentGold
val EnduranceMint = Color(0xFF7BE8B8)
val TextPrimary = Color(0xFFEDF1FA)
val TextMuted = Color(0xFF98A2B8)

private val StudioColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = StudioBackground,
    primaryContainer = Color(0xFF123052),
    onPrimaryContainer = AccentBlue,
    inversePrimary = Color(0xFF0A3B72),
    secondary = AccentGold,
    onSecondary = StudioBackground,
    secondaryContainer = Color(0xFF3A2E0E),
    onSecondaryContainer = AccentGold,
    tertiary = EnduranceMint,
    onTertiary = StudioBackground,
    tertiaryContainer = Color(0xFF10352A),
    onTertiaryContainer = EnduranceMint,
    background = StudioBackground,
    onBackground = TextPrimary,
    surface = StudioBackground,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = TextMuted,
    surfaceTint = AccentBlue,
    inverseSurface = Color(0xFFE4E7F2),
    inverseOnSurface = Color(0xFF17171F),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3B0000),
    errorContainer = Color(0xFF5C1A16),
    onErrorContainer = Color(0xFFFFB4AA),
    outline = Color(0xFF2B3040),
    outlineVariant = Color(0xFF1C2130),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF22232F),
    surfaceDim = StudioBackground,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = Color(0xFF1F1F2E),
    surfaceContainerLow = Color(0xFF08080F),
    surfaceContainerLowest = Color(0xFF000000),
)

// Default sans font, with adjusted weights/sizes for the section headers.
private val StudioTypography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
)

/** Always-dark Material 3 theme for the whole app. */
@Composable
fun TotalPowerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = StudioTypography,
        content = content,
    )
}

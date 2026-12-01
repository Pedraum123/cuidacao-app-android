package br.com.cuidacao.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import br.com.cuidacao.app.data.CuidAcaoData
import br.com.cuidacao.app.model.AccountPrefs
import br.com.cuidacao.app.model.ThemeMode

val BrandPrimaryLight = Color(0xFF159947)
val BrandDarkLight = Color(0xFF0F7033)
val BrandLightSurface = Color(0xFFDCF2E4)
val AppBgLight = Color(0xFFF3F8F5)
val CardBgLight = Color(0xFFFFFFFF)
val TextPrimaryLight = Color(0xFF112418)
val TextSecondaryLight = Color(0xFF3F5948)
val BorderLight = Color(0xFFD5E5DB)

val BrandPrimaryDark = Color(0xFF25C460)
val AppBgDark = Color(0xFF0C1A12)
val CardBgDark = Color(0xFF13281C)
val CardSecondaryDark = Color(0xFF1A3526)
val TextPrimaryDark = Color(0xFFEFF7F2)
val TextSecondaryDark = Color(0xFFB6D0C0)
val BorderDark = Color(0xFF23422F)

private val LightColors = lightColorScheme(
    primary = BrandPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = BrandLightSurface,
    onPrimaryContainer = BrandDarkLight,
    secondary = Color(0xFF0F7033),
    onSecondary = Color.White,
    background = AppBgLight,
    onBackground = TextPrimaryLight,
    surface = CardBgLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFE8F3EC),
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight
)

private val DarkColors = darkColorScheme(
    primary = BrandPrimaryDark,
    onPrimary = Color(0xFF07190E),
    primaryContainer = Color(0xFF1B3F2A),
    onPrimaryContainer = TextPrimaryDark,
    secondary = Color(0xFF4ADE80),
    onSecondary = Color(0xFF07190E),
    background = AppBgDark,
    onBackground = TextPrimaryDark,
    surface = CardBgDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardSecondaryDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark
)

private val HighContrastDarkColors = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF111F18),
    onPrimaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0B1410),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF111F18),
    onSurfaceVariant = Color(0xFFF3F4F6),
    outline = Color(0xFF4ADE80)
)

@Composable
fun CuidAcaoTheme(
    prefs: AccountPrefs,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (prefs.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> systemDark
    }
    val colors = when {
        prefs.highContrast && useDark -> HighContrastDarkColors
        useDark -> DarkColors
        else -> LightColors
    }

    val scale = CuidAcaoData.fontScales.getOrElse(prefs.fontIndex) { 1.0f }
    val baseWeight = if (prefs.boldText) FontWeight.SemiBold else FontWeight.Normal
    val letterSpacing = if (prefs.readingSpacing) 0.5.sp else 0.sp
    val defaultTypo = Typography()
    val scaledTypo = Typography(
        headlineMedium = defaultTypo.headlineMedium.copy(
            fontSize = (22f * scale).sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = letterSpacing
        ),
        titleLarge = defaultTypo.titleLarge.copy(
            fontSize = (19f * scale).sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = letterSpacing
        ),
        titleMedium = defaultTypo.titleMedium.copy(
            fontSize = (16f * scale).sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = letterSpacing
        ),
        bodyLarge = defaultTypo.bodyLarge.copy(
            fontSize = (15f * scale).sp,
            fontWeight = baseWeight,
            letterSpacing = letterSpacing
        ),
        bodyMedium = defaultTypo.bodyMedium.copy(
            fontSize = (13.5f * scale).sp,
            fontWeight = baseWeight,
            letterSpacing = letterSpacing
        ),
        labelLarge = defaultTypo.labelLarge.copy(
            fontSize = (13f * scale).sp,
            fontWeight = FontWeight.SemiBold
        ),
        labelMedium = defaultTypo.labelMedium.copy(
            fontSize = (11.5f * scale).sp,
            fontWeight = FontWeight.Medium
        )
    )

    MaterialTheme(
        colorScheme = colors,
        typography = scaledTypo,
        content = content
    )
}

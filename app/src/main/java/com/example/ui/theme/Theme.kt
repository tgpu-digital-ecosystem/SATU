package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ThemeMode

// Genuine official static Google Fonts (weights 400/500/600/700 bundled locally, OFL licenses in docs/licenses/)
val OutfitFontFamily = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

val NotoKufiArabicFontFamily = FontFamily(
    Font(R.font.noto_kufi_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_kufi_arabic_medium, FontWeight.Medium),
    Font(R.font.noto_kufi_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.noto_kufi_arabic_bold, FontWeight.Bold)
)

val NotoSansTamilFontFamily = FontFamily(
    Font(R.font.noto_sans_tamil_regular, FontWeight.Normal),
    Font(R.font.noto_sans_tamil_medium, FontWeight.Medium),
    Font(R.font.noto_sans_tamil_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_tamil_bold, FontWeight.Bold)
)

val NotoSansScFontFamily = FontFamily(
    Font(R.font.noto_sans_sc_regular, FontWeight.Normal),
    Font(R.font.noto_sans_sc_regular, FontWeight.Medium),
    Font(R.font.noto_sans_sc_bold, FontWeight.SemiBold),
    Font(R.font.noto_sans_sc_bold, FontWeight.Bold)
)

fun fontFamilyFor(language: AppLanguage, isDisplay: Boolean): FontFamily = when (language) {
    AppLanguage.AR -> NotoKufiArabicFontFamily
    AppLanguage.TA -> NotoSansTamilFontFamily
    AppLanguage.ZH -> NotoSansScFontFamily
    AppLanguage.MS, AppLanguage.EN, AppLanguage.ID -> if (isDisplay) OutfitFontFamily else PlusJakartaSansFontFamily
}

/**
 * Full 15-style Material 3 Typography scale with script-aware fonts.
 * Arabic enforces zero letter spacing, stronger weights, larger readable sizes, and generous line height.
 */
fun appTypography(language: AppLanguage): Typography {
    val isArabic = language == AppLanguage.AR
    val display = fontFamilyFor(language, isDisplay = true)
    val body = fontFamilyFor(language, isDisplay = false)
    val sizeBoost = if (isArabic) 1.08f else 1.0f
    val lineBoost = when (language) {
        AppLanguage.AR -> 1.38f
        AppLanguage.TA -> 1.24f
        AppLanguage.ZH -> 1.18f
        else -> 1.0f
    }
    fun spS(v: Float) = (v * sizeBoost).sp
    fun lhS(v: Float) = (v * lineBoost).sp
    fun ls(v: Float) = if (isArabic || language == AppLanguage.ZH || language == AppLanguage.TA) 0.sp else v.sp

    return Typography(
        displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = spS(48f), lineHeight = lhS(56f), letterSpacing = ls(-0.25f)),
        displayMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = spS(38f), lineHeight = lhS(46f), letterSpacing = ls(-0.2f)),
        displaySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = spS(30f), lineHeight = lhS(38f), letterSpacing = ls(-0.15f)),
        headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = spS(28f), lineHeight = lhS(36f), letterSpacing = ls(0f)),
        headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = spS(23f), lineHeight = lhS(31f), letterSpacing = ls(0f)),
        headlineSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = spS(20f), lineHeight = lhS(27f), letterSpacing = ls(0f)),
        titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = spS(18f), lineHeight = lhS(25f), letterSpacing = ls(0f)),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = spS(15.5f), lineHeight = lhS(22f), letterSpacing = ls(0.1f)),
        titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = spS(14f), lineHeight = lhS(20f), letterSpacing = ls(0.1f)),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = if (isArabic) FontWeight.Medium else FontWeight.Normal, fontSize = spS(15.5f), lineHeight = lhS(23f), letterSpacing = ls(0.15f)),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = if (isArabic) FontWeight.Medium else FontWeight.Normal, fontSize = spS(14f), lineHeight = lhS(21f), letterSpacing = ls(0.15f)),
        bodySmall = TextStyle(fontFamily = body, fontWeight = if (isArabic) FontWeight.Normal else FontWeight.Normal, fontSize = spS(12.5f), lineHeight = lhS(18f), letterSpacing = ls(0.1f)),
        labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = spS(14f), lineHeight = lhS(20f), letterSpacing = ls(0.1f)),
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = spS(12.5f), lineHeight = lhS(17f), letterSpacing = ls(0.2f)),
        labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = spS(11.5f), lineHeight = lhS(16f), letterSpacing = ls(0.25f))
    )
}

/** Detect script family for any character to enforce genuine Noto Kufi Arabic / Tamil / SC even in mixed-script strings. */
fun isArabicChar(ch: Char): Boolean {
    val c = ch.code
    return (c in 0x0600..0x06FF) || (c in 0x0750..0x077F) || (c in 0x08A0..0x08FF) ||
        (c in 0xFB50..0xFDFF) || (c in 0xFE70..0xFEFF)
}

fun isTamilChar(ch: Char): Boolean = ch.code in 0x0B80..0x0BFF
fun isCjkChar(ch: Char): Boolean = ch.code in 0x4E00..0x9FFF || ch.code in 0x3400..0x4DBF || ch.code in 0x3000..0x303F

/**
 * Formats any text string so embedded Arabic runs ALWAYS render with Noto Kufi Arabic (0.sp letter spacing),
 * Tamil runs with Noto Sans Tamil, and Mandarin runs with Noto Sans SC — regardless of active UI language.
 */
fun scriptAwareText(text: String, baseWeight: FontWeight = FontWeight.Normal): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    val needsSpan = text.any { isArabicChar(it) || isTamilChar(it) || isCjkChar(it) }
    if (!needsSpan) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        var i = 0
        while (i < text.length) {
            val script = when {
                isArabicChar(text[i]) -> 1
                isTamilChar(text[i]) -> 2
                isCjkChar(text[i]) -> 3
                else -> 0
            }
            var j = i + 1
            while (j < text.length) {
                val next = when {
                    isArabicChar(text[j]) -> 1
                    isTamilChar(text[j]) -> 2
                    isCjkChar(text[j]) -> 3
                    text[j] == ' ' && script != 0 -> script
                    else -> 0
                }
                if (next == script) j++ else break
            }
            if (script != 0) {
                val fam = when (script) {
                    1 -> NotoKufiArabicFontFamily
                    2 -> NotoSansTamilFontFamily
                    else -> NotoSansScFontFamily
                }
                addStyle(
                    style = SpanStyle(
                        fontFamily = fam,
                        letterSpacing = 0.sp,
                        fontWeight = baseWeight
                    ),
                    start = i,
                    end = j
                )
            }
            i = j
        }
    }
}

private val SatuLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAccent,
    onSecondary = TextPrimary,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldText,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    background = SurfaceIvory,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = EmeraldBorder,
    outlineVariant = Color(0xFFEBECE7),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerSoft,
    onErrorContainer = DangerRed
)

private val SatuDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4CC38A),
    onPrimary = Color(0xFF042416),
    primaryContainer = Color(0xFF0E3D2B),
    onPrimaryContainer = Color(0xFFD5F3E3),
    secondary = GoldBright,
    onSecondary = Color(0xFF281D03),
    secondaryContainer = Color(0xFF392E14),
    onSecondaryContainer = Color(0xFFF6E7C3),
    tertiary = Color(0xFF5BD49B),
    onTertiary = Color(0xFF042416),
    background = Color(0xFF0D1411),
    onBackground = Color(0xFFF0F3F1),
    surface = Color(0xFF141E19),
    onSurface = Color(0xFFF0F3F1),
    surfaceVariant = Color(0xFF1D2A24),
    onSurfaceVariant = Color(0xFFAEBCB4),
    outline = Color(0xFF2A3B33),
    outlineVariant = Color(0xFF213029),
    error = Color(0xFFFF897D),
    onError = Color(0xFF410E0B),
    errorContainer = Color(0xFF5D1D18),
    onErrorContainer = Color(0xFFFFDAD6)
)

val SatuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SatuTheme(
    language: AppLanguage = AppLanguage.MS,
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) SatuDarkColorScheme else SatuLightColorScheme,
        typography = appTypography(language),
        shapes = SatuShapes,
        content = content
    )
}

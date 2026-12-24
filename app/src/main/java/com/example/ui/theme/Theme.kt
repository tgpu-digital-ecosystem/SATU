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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ThemeMode

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold),
    Font(R.font.outfit, FontWeight.ExtraBold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

// Genuine locally bundled Noto Kufi Arabic font (no Latin fallback substitution)
val NotoKufiArabicFontFamily = FontFamily(
    Font(R.font.noto_kufi_arabic, FontWeight.Normal),
    Font(R.font.noto_kufi_arabic, FontWeight.Medium),
    Font(R.font.noto_kufi_arabic, FontWeight.SemiBold),
    Font(R.font.noto_kufi_arabic, FontWeight.Bold)
)

fun appTypography(isArabic: Boolean): Typography {
    val displayFamily = if (isArabic) NotoKufiArabicFontFamily else OutfitFontFamily
    val bodyFamily = if (isArabic) NotoKufiArabicFontFamily else PlusJakartaSansFontFamily
    val lineBoost = if (isArabic) 1.25f else 1.0f
    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = (36 * lineBoost).sp,
            letterSpacing = if (isArabic) 0.sp else (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = (30 * lineBoost).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = (26 * lineBoost).sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = (24 * lineBoost).sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = (21 * lineBoost).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = (22 * lineBoost).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = (20 * lineBoost).sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = (17 * lineBoost).sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = (19 * lineBoost).sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = (16 * lineBoost).sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = (15 * lineBoost).sp,
            letterSpacing = if (isArabic) 0.sp else 0.5.sp
        )
    )
}

private val SatuLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldAccent,
    onSecondary = TextPrimary,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldText,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    background = SurfacePage,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = EmeraldBorder,
    outlineVariant = Color(0xFFE4EAE6),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerSoft,
    onErrorContainer = DangerRed
)

private val SatuDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4CC38A),
    onPrimary = Color(0xFF042617),
    primaryContainer = Color(0xFF104531),
    onPrimaryContainer = Color(0xFFD5F3E3),
    secondary = GoldBright,
    onSecondary = Color(0xFF281D03),
    secondaryContainer = Color(0xFF3E3112),
    onSecondaryContainer = Color(0xFFFDEBB5),
    tertiary = Color(0xFF5BD49B),
    onTertiary = Color(0xFF042617),
    background = Color(0xFF0E1512),
    onBackground = Color(0xFFEAF1ED),
    surface = Color(0xFF15201B),
    onSurface = Color(0xFFEAF1ED),
    surfaceVariant = Color(0xFF1E2B25),
    onSurfaceVariant = Color(0xFFA9B9B0),
    outline = Color(0xFF2E3F37),
    outlineVariant = Color(0xFF24332C),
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
    isArabic: Boolean = false,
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
        typography = appTypography(isArabic),
        shapes = SatuShapes,
        content = content
    )
}

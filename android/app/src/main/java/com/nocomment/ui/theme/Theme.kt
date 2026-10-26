package com.nocomment.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Paper = Color(0xFFF4EBD4)
private val Ivory = Color(0xFFF8F2E3)
private val Snow = Color(0xFFFFFFFF)
private val Ink = Color(0xFF1F1B14)
private val WarmGray = Color(0xFF6A6356)
private val Hairline = Color(0xFFE4D6B4)

private val Mustard = Color(0xFFC6A035)
private val MustardDeep = Color(0xFF8F7316)
private val MustardWash = Color(0xFFF3E6B8)

private val Sage = Color(0xFF3D8F57)
private val SageWash = Color(0xFFDCEFDF)

private val Terracotta = Color(0xFFC45C48)
private val TerracottaWash = Color(0xFFF8DDD7)

private val NoCommentColorScheme = lightColorScheme(
    primary = Mustard,
    onPrimary = Ink,
    primaryContainer = MustardWash,
    onPrimaryContainer = MustardDeep,
    inversePrimary = MustardWash,
    secondary = WarmGray,
    onSecondary = Snow,
    secondaryContainer = MustardWash,
    onSecondaryContainer = MustardDeep,
    tertiary = Sage,
    onTertiary = Snow,
    tertiaryContainer = SageWash,
    onTertiaryContainer = Color(0xFF1E3A26),
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEDE3C8),
    onSurfaceVariant = WarmGray,
    surfaceTint = Color.Transparent,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    error = Terracotta,
    onError = Snow,
    errorContainer = TerracottaWash,
    onErrorContainer = Color(0xFF5C1C14),
    outline = Color(0xFFD4C4A0),
    outlineVariant = Hairline,
    scrim = Color(0xFF1F1B14),
    surfaceBright = Ivory,
    surfaceDim = Color(0xFFE8DCC0),
    surfaceContainerLowest = Ivory,
    surfaceContainerLow = Ivory,
    surfaceContainer = Ivory,
    surfaceContainerHigh = Color(0xFFF0E6C9),
    surfaceContainerHighest = Ivory,
)

private val NoCommentShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NoCommentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NoCommentColorScheme,
        shapes = NoCommentShapes,
        content = content,
    )
}

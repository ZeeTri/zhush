package com.zfolderstudio.zhush.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = SurfaceLevel3,
    onPrimaryContainer = PureWhite,
    secondary = LightGrey,
    onSecondary = PureBlack,
    surface = SurfaceLevel1,
    onSurface = PureWhite,
    surfaceVariant = SurfaceLevel2,
    onSurfaceVariant = MidGrey,
    background = PureBlack,
    onBackground = PureWhite,
    outline = SurfaceLevel4,
    surfaceContainer = SurfaceLevel2,
    surfaceContainerHigh = SurfaceLevel3
)

private val LightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = LightGrey,
    onPrimaryContainer = PureBlack,
    secondary = MidGrey,
    onSecondary = PureWhite,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = LightGrey,
    onSurfaceVariant = MutedGrey,
    background = PureWhite,
    onBackground = PureBlack,
    outline = LightGrey
)

@Composable
fun ZHushTheme(
    darkTheme: Boolean = true,
    isAmoled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

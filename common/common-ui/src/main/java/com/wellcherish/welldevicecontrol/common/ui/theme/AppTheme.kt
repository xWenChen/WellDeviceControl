package com.wellcherish.welldevicecontrol.common.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// 种子参考色: Lime Moss #9BC53D
private val SeedLimeMoss = Color(0xFF9BC53D)

private val FallbackLightColorScheme = lightColorScheme(
    primary = Color(0xFF4B6600),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCE976),
    onPrimaryContainer = Color(0xFF141E00),

    secondary = Color(0xFF5A6147),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDFE6C4),
    onSecondaryContainer = Color(0xFF181E09),

    tertiary = Color(0xFF3A665E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBCECE1),
    onTertiaryContainer = Color(0xFF00201B),

    background = Color(0xFFFAFBF3),
    onBackground = Color(0xFF1B1D16),
    surface = Color(0xFFFAFBF3),
    onSurface = Color(0xFF1B1D16),
    surfaceVariant = Color(0xFFE3E5D5),
    onSurfaceVariant = Color(0xFF46483B),
    outline = Color(0xFF77796A)
)

private val FallbackDarkColorScheme = darkColorScheme(
    primary = Color(0xFFB1CD5D),
    onPrimary = Color(0xFF253400),
    primaryContainer = Color(0xFF384D00),
    onPrimaryContainer = Color(0xFFCCE976),

    secondary = Color(0xFFC3CAA9),
    onSecondary = Color(0xFF2D331B),
    secondaryContainer = Color(0xFF434930),
    onSecondaryContainer = Color(0xFFDFE6C4),

    tertiary = Color(0xFFA1D0C5),
    onTertiary = Color(0xFF033730),
    tertiaryContainer = Color(0xFF214E46),
    onTertiaryContainer = Color(0xFFBCECE1),

    background = Color(0xFF12140E),
    onBackground = Color(0xFFE4E3DA),
    surface = Color(0xFF12140E),
    onSurface = Color(0xFFE4E3DA),
    surfaceVariant = Color(0xFF46483B),
    onSurfaceVariant = Color(0xFFC7C8B8),
    outline = Color(0xFF919283)
)

/**
 * 默认应用项目的绿色配色，并随系统切换深浅模式。
 * @param darkTheme 是否使用深色配色。
 * @param dynamicColor 是否在支持的系统上使用壁纸动态取色。
 * @param content 使用此主题的界面内容。
 * @return 无返回值（Unit）。
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // 动态取色，Android 12 上生效。
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FallbackDarkColorScheme
        else -> FallbackLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

package com.example.dailywaterintake.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ViewCompat

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    secondary = BlueSecondary,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueOnContainer,
    background = BackgroundWhite,
    surface = White,
    onPrimary = White,
    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun DailyWaterIntakeTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = ViewCompat.getRootView(androidx.compose.ui.platform.LocalView.current)
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.statusBarColor = colorScheme.primary.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

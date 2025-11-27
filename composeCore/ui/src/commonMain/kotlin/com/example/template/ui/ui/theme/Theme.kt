package com.example.template.ui.ui.theme


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.template.app.ui.ui.theme.AppColor
import com.example.template.app.ui.ui.theme.Black2
import com.example.template.app.ui.ui.theme.Blue400
import com.example.template.app.ui.ui.theme.Grey1
import com.example.template.app.ui.ui.theme.NavyDark
import com.example.template.app.ui.ui.theme.NavyDarkTransparent
import com.example.template.app.ui.ui.theme.Orange
import com.example.template.app.ui.ui.theme.RedErrorDark
import com.example.template.app.ui.ui.theme.RedErrorLight
import com.example.template.app.ui.ui.theme.Shapes
import com.example.template.app.ui.ui.theme.SurfaceLight
import com.example.template.app.ui.ui.theme.Teal300
import com.example.template.app.ui.ui.theme.Typography

private val lightThemeColors = lightColorScheme(
    primary = AppColor,
    primaryContainer = Blue400,
    onPrimary = Color.White,
    secondary = Color.White,
    secondaryContainer = Teal300,
    error = RedErrorDark,
    onError = RedErrorLight,
    background = Grey1,
    onBackground = Color.Black,
    surface = SurfaceLight
)

private val darkThemeColors = darkColorScheme(
    primary = Orange,
    onPrimary = Black2,
    secondary = NavyDark,
    onSecondary = Color.White,
    error = RedErrorLight,
    background = Color.Black,
    onBackground = Color.White,
    surface = NavyDarkTransparent,
    onSurface = Color.White,
    surfaceContainerLow = NavyDarkTransparent.copy(alpha = 0.5f)
)


@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> darkThemeColors
        else -> lightThemeColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Column {
                content()
            }
        }
    }
}
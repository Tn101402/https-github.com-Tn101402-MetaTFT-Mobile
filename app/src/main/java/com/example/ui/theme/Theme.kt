package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val PremiumTftColorScheme = darkColorScheme(
    primary = PrimaryGold,
    secondary = HextechLightGold,
    tertiary = TierS,
    background = DarkBackground,
    surface = MidnightSlate,
    onPrimary = DarkBackground,
    onSecondary = DarkBackground,
    onBackground = androidx.compose.ui.graphics.Color.White,
    onSurface = androidx.compose.ui.graphics.Color.White,
    surfaceVariant = DeepGray,
    outline = LightGrayBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for the gaming dashboard
    dynamicColor: Boolean = false, // Use our handcrafted game theme instead of host system colors
    content: @Composable () -> Unit,
) {
    val colorScheme = PremiumTftColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

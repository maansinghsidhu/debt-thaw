package io.appfactory.debtthaw.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val NordicLightColors =
    lightColorScheme(
        primary = GlacierTealLight,
        onPrimary = OnGlacierTealLight,
        primaryContainer = GlacierTealContainerLight,
        onPrimaryContainer = OnGlacierTealContainerLight,
        secondary = MilestoneAmberLight,
        onSecondary = OnMilestoneAmberLight,
        secondaryContainer = MilestoneAmberContainerLight,
        onSecondaryContainer = OnMilestoneAmberContainerLight,
        tertiary = FjordTealLight,
        onTertiary = OnFjordTealLight,
        tertiaryContainer = FjordTealContainerLight,
        onTertiaryContainer = OnFjordTealContainerLight,
        background = FrostBackground,
        onBackground = SlateInkLight,
        surface = FrostBackground,
        onSurface = SlateInkLight,
        surfaceVariant = FrostSurfaceContainer,
        onSurfaceVariant = SlateMutedLight,
        surfaceContainerLowest = FrostSurfaceLowest,
        surfaceContainerLow = FrostSurfaceLow,
        surfaceContainer = FrostSurfaceContainer,
        surfaceContainerHigh = FrostSurfaceHigh,
        outline = SlateMutedLight,
        outlineVariant = HairlineLight,
        error = ErrorCrimsonLight,
    )

private val FjordDarkColors =
    darkColorScheme(
        primary = GlacierTealDark,
        onPrimary = OnGlacierTealDark,
        primaryContainer = GlacierTealContainerDark,
        onPrimaryContainer = OnGlacierTealContainerDark,
        secondary = MilestoneAmberDark,
        onSecondary = OnMilestoneAmberDark,
        secondaryContainer = MilestoneAmberContainerDark,
        onSecondaryContainer = OnMilestoneAmberContainerDark,
        tertiary = FjordTealDark,
        onTertiary = OnFjordTealDark,
        tertiaryContainer = FjordTealContainerDark,
        onTertiaryContainer = OnFjordTealContainerDark,
        background = FjordBackground,
        onBackground = FrostInkDark,
        surface = FjordBackground,
        onSurface = FrostInkDark,
        surfaceVariant = FjordSurfaceContainer,
        onSurfaceVariant = SlateMutedDark,
        surfaceContainerLowest = FjordSurfaceLowest,
        surfaceContainerLow = FjordSurfaceLow,
        surfaceContainer = FjordSurfaceContainer,
        surfaceContainerHigh = FjordSurfaceHigh,
        outline = SlateMutedDark,
        outlineVariant = HairlineDark,
        error = ErrorCrimsonDark,
    )

@Composable
fun DebtThawTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> FjordDarkColors
            else -> NordicLightColors
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DebtThawTypography,
        shapes = DebtThawShapes,
        content = content,
    )
}

@Composable
fun AppFactoryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    DebtThawTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

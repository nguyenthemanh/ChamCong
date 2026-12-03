package app.chamcong.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Soft blue-gray depth behind Liquid Glass panels (iOS 26/27). */
fun liquidPageBrush(pageBg: Color): Brush = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.55f),
        pageBg,
        pageBg.copy(
            red = (pageBg.red * 0.92f).coerceIn(0f, 1f),
            green = (pageBg.green * 0.94f).coerceIn(0f, 1f),
            blue = (pageBg.blue * 0.98f).coerceIn(0f, 1f),
        ),
    ),
)

/**
 * iOS 26/27 Liquid Glass: translucent fill, specular top rim, soft depth.
 * Simulated (no blur API dependency) so it stays glossy on all devices.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    base: Color = Color.White.copy(alpha = 0.42f),
    elevation: Dp = 10.dp,
): Modifier {
    val fill = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to Color.White.copy(alpha = 0.78f),
            0.22f to Color.White.copy(alpha = 0.55f),
            0.55f to base,
            1.0f to Color.White.copy(alpha = 0.18f),
        ),
    )
    val rim = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.92f),
            Color.White.copy(alpha = 0.4f),
            Color.Black.copy(alpha = 0.08f),
        ),
    )
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color(0x14000000),
            spotColor = Color(0x40FFFFFF),
        )
        .clip(shape)
        .background(fill)
        .border(width = 1.dp, brush = rim, shape = shape)
}

/** Compact glass capsule for chips / icon buttons. */
fun Modifier.liquidGlassCapsule(
    shape: Shape = RoundedCornerShape(percent = 50),
    tint: Color = Color.White.copy(alpha = 0.4f),
    elevation: Dp = 4.dp,
): Modifier = liquidGlass(shape = shape, base = tint, elevation = elevation)

@Composable
fun themedDialogContainerColor(): Color {
    val theme = LocalUiTheme.current
    return if (theme.layout.glass) {
        Color.White.copy(alpha = 0.78f)
    } else {
        theme.settingsPageBg
    }
}

@Composable
fun themedDialogShape(): Shape {
    val theme = LocalUiTheme.current
    return if (theme.layout.glass) {
        RoundedCornerShape(28.dp)
    } else {
        RoundedCornerShape(16.dp)
    }
}

/**
 * Theme-aware surface chrome. Layout differs per [UiLayoutContract]; posture/IME stay elsewhere.
 */
@Composable
fun Modifier.themePanel(
    elevated: Boolean = false,
    glassOverride: Boolean? = null,
): Modifier {
    val theme = LocalUiTheme.current
    val glass = glassOverride ?: theme.layout.glass
    val shape = theme.cardShape
    if (glass) {
        return this.liquidGlass(
            shape = shape,
            base = theme.surface.copy(alpha = 0.48f),
            elevation = if (elevated) 14.dp else 8.dp,
        )
    }
    var mod = this.clip(shape)
    if (elevated && theme.cardElevation > 0.dp) {
        mod = mod.shadow(theme.cardElevation, shape, clip = false)
    }
    mod = mod.background(
        when {
            theme.layout.austere -> Color.Transparent
            else -> theme.surface
        },
    )
    if (theme.settingsHairline || theme.layout.austere) {
        mod = mod.border(
            width = if (theme.layout.austere) 0.5.dp else 1.dp,
            color = theme.line,
            shape = shape,
        )
    }
    return mod
}

@Composable
fun Modifier.themeHeaderBar(): Modifier {
    val theme = LocalUiTheme.current
    return when (theme.layout.header) {
        HeaderChrome.IosLargeTitle -> {
            val shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
            this.liquidGlass(
                shape = shape,
                base = theme.header.copy(alpha = 0.55f),
                elevation = 12.dp,
            )
        }
        HeaderChrome.OneUiHeroCard ->
            this
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clip(theme.cardShape)
                .shadow(2.dp, theme.cardShape, clip = false)
                .background(theme.surface)
        HeaderChrome.HarmonyToolbar ->
            this
                .background(theme.header)
                .border(1.dp, theme.accent.copy(alpha = 0.35f))
        HeaderChrome.MinimalLine ->
            this
                .background(theme.pageBg)
                .border(0.5.dp, theme.line)
        HeaderChrome.SheetStack ->
            this.background(theme.pageBg)
    }
}

@Composable
fun themeContentPad(): Dp {
    val theme = LocalUiTheme.current
    return when {
        theme.layout.airy -> 16.dp
        theme.layout.austere -> 8.dp
        theme.layout.glass -> 14.dp
        else -> 12.dp
    }
}

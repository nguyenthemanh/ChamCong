package app.chamcong.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import app.chamcong.ui.theme.packs.buildDefaultTokens
import app.chamcong.ui.theme.packs.buildHarmonyTokens
import app.chamcong.ui.theme.packs.buildIosTokens
import app.chamcong.ui.theme.packs.buildMinimalTokens
import app.chamcong.ui.theme.packs.buildOneUiTokens
import app.chamcong.ui.theme.packs.buildSheetTokens

/**
 * Visual contract every UI style must fill — report sheet + settings chrome.
 * Styles must not copy each other’s palette / radius / density.
 * Adaptive skeleton (Fold cover/book/tabletop, bar, tablet) is NOT owned here.
 */
data class UiThemeTokens(
    val style: AppUiStyle,
    /** Short label key resolved via Strings (fallback English id). */
    val labelEn: String,
    val labelVi: String,
    val blurbEn: String,
    val blurbVi: String,
    val pageBg: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val header: Color,
    val sundayWash: Color,
    val saturdayWash: Color,
    val accent: Color,
    val accentOn: Color,
    val danger: Color,
    val chipIdle: Color,
    val chipActive: Color,
    val summaryBar: Color,
    val summaryOn: Color,
    val settingsPageBg: Color,
    val settingsCardBg: Color,
    val cardRadius: Dp,
    val fieldRadius: Dp,
    val rowRadius: Dp,
    val cardElevation: Dp,
    /** true = settings use bordered rows instead of filled cards */
    val settingsHairline: Boolean,
    /** true = denser paddings / smaller title */
    val compact: Boolean,
    /** Layout / interaction shell — required distinct per style. */
    val layout: UiLayoutContract,
) {
    val cardShape: Shape get() = RoundedCornerShape(cardRadius)
    val fieldShape: Shape get() = RoundedCornerShape(fieldRadius)
    val rowShape: Shape get() = RoundedCornerShape(rowRadius)

    fun colorScheme(): ColorScheme = lightColorScheme(
        primary = accent,
        onPrimary = accentOn,
        secondary = summaryBar,
        onSecondary = summaryOn,
        background = pageBg,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceAlt,
        onSurfaceVariant = muted,
        outline = line,
        error = danger,
    )
}

val LocalUiTheme = staticCompositionLocalOf { UiThemes.default }

object UiThemes {
    val default: UiThemeTokens = buildDefaultTokens()
    val sheet: UiThemeTokens = buildSheetTokens()
    val ios: UiThemeTokens = buildIosTokens()
    val oneUi: UiThemeTokens = buildOneUiTokens()
    val harmony: UiThemeTokens = buildHarmonyTokens()
    val minimal: UiThemeTokens = buildMinimalTokens()

    fun of(style: AppUiStyle): UiThemeTokens = when (style) {
        AppUiStyle.DEFAULT -> default
        AppUiStyle.SHEET -> sheet
        AppUiStyle.IOS -> ios
        AppUiStyle.ONE_UI -> oneUi
        AppUiStyle.HARMONY -> harmony
        AppUiStyle.MINIMAL -> minimal
    }

    val all: List<UiThemeTokens> = listOf(default, sheet, ios, oneUi, harmony, minimal)
}

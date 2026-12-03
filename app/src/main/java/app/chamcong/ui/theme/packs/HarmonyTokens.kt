package app.chamcong.ui.theme.packs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.chamcong.ui.theme.AppUiStyle
import app.chamcong.ui.theme.DayRowChrome
import app.chamcong.ui.theme.HeaderChrome
import app.chamcong.ui.theme.SettingsChrome
import app.chamcong.ui.theme.SummaryChrome
import app.chamcong.ui.theme.UiLayoutContract
import app.chamcong.ui.theme.UiThemeTokens

/**
 * Harmony — geometric toolbar, square tiles, crisp blocks.
 * AdaptiveShell + cover compact header + imePadding stay intact.
 */
fun buildHarmonyTokens(): UiThemeTokens = UiThemeTokens(
    style = AppUiStyle.HARMONY,
    labelEn = "Harmony geometry",
    labelVi = "Harmony hình học",
    blurbEn = "Geometric vivid accent",
    blurbVi = "Hình học, accent rõ",
    pageBg = Color(0xFFD2DAD6),
    surface = Color(0xFFE4EBE7),
    surfaceAlt = Color(0xFFC3CDC8),
    ink = Color(0xFF121614),
    muted = Color(0xFF3C4944),
    line = Color(0xFF7E9088),
    header = Color(0xFF9AABA3),
    sundayWash = Color(0xFFD4C2F2),
    saturdayWash = Color(0xFFE4C39A),
    accent = Color(0xFFE1067B),
    accentOn = Color.White,
    danger = Color(0xFFC2410C),
    chipIdle = Color(0xFFB7C4BE),
    chipActive = Color(0xFFE1067B),
    summaryBar = Color(0xFF3E4E48),
    summaryOn = Color.White,
    settingsPageBg = Color(0xFFC5CFCA),
    settingsCardBg = Color(0xFFE7EEEA),
    cardRadius = 6.dp,
    fieldRadius = 4.dp,
    rowRadius = 4.dp,
    cardElevation = 0.dp,
    settingsHairline = true,
    compact = false,
    layout = UiLayoutContract(
        header = HeaderChrome.HarmonyToolbar,
        settings = SettingsChrome.GeometricBlocks,
        dayRow = DayRowChrome.GeometricCells,
        summary = SummaryChrome.GeometricStrip,
    ),
)

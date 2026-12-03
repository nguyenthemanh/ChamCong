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
 * Minimal — single ink line header, hairline rows, no card chrome.
 * Adaptive honored: Fold Closed/Book/Tabletop + cover compact header + imePadding.
 */
fun buildMinimalTokens(): UiThemeTokens = UiThemeTokens(
    style = AppUiStyle.MINIMAL,
    labelEn = "Ink minimal",
    labelVi = "Tối giản mực",
    blurbEn = "Monochrome hairlines",
    blurbVi = "Đơn sắc, đường mảnh",
    pageBg = Color(0xFFFAFAFA),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF3F3F3),
    ink = Color(0xFF0C0C0C),
    muted = Color(0xFF6E6E6E),
    line = Color(0xFFDCDCDC),
    header = Color(0xFFF5F5F5),
    sundayWash = Color(0xFFF7F7F8),
    saturdayWash = Color(0xFFF9F9F9),
    accent = Color(0xFF121212),
    accentOn = Color(0xFFFAFAFA),
    danger = Color(0xFF3A3A3A),
    chipIdle = Color(0xFFEFEFEF),
    chipActive = Color(0xFF121212),
    summaryBar = Color(0xFF0C0C0C),
    summaryOn = Color(0xFFF5F5F5),
    settingsPageBg = Color(0xFFF7F7F7),
    settingsCardBg = Color(0xFFFFFFFF),
    cardRadius = 0.dp,
    fieldRadius = 2.dp,
    rowRadius = 0.dp,
    cardElevation = 0.dp,
    settingsHairline = true,
    compact = true,
    layout = UiLayoutContract(
        header = HeaderChrome.MinimalLine,
        settings = SettingsChrome.HairlineList,
        dayRow = DayRowChrome.HairlineRows,
        summary = SummaryChrome.MinimalRule,
        austere = true,
    ),
)
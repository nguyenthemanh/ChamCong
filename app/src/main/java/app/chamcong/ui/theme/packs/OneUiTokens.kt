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
 * One UI — hero soft card header, pill actions under title, airy panels.
 * AdaptiveShell + cover compact header + imePadding stay intact.
 */
fun buildOneUiTokens(): UiThemeTokens = UiThemeTokens(
    style = AppUiStyle.ONE_UI,
    labelEn = "One UI soft",
    labelVi = "One UI mềm",
    blurbEn = "Soft large cards",
    blurbVi = "Thẻ lớn mềm",
    pageBg = Color(0xFFD6E2F4),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFC5D6EE),
    ink = Color(0xFF2C313A),
    muted = Color(0xFF4A5568),
    line = Color(0xFF7A92B4),
    header = Color(0xFFB7C9E3),
    sundayWash = Color(0xFFF4B8C8),
    saturdayWash = Color(0xFFA9CEFF),
    accent = Color(0xFF0261BE),
    accentOn = Color.White,
    danger = Color(0xFFC4234E),
    chipIdle = Color(0xFFB9CDE8),
    chipActive = Color(0xFF0261BE),
    summaryBar = Color(0xFF123056),
    summaryOn = Color.White,
    settingsPageBg = Color(0xFFC9D7EE),
    settingsCardBg = Color(0xFFFFFFFF),
    cardRadius = 26.dp,
    fieldRadius = 18.dp,
    rowRadius = 16.dp,
    cardElevation = 1.dp,
    settingsHairline = false,
    compact = false,
    layout = UiLayoutContract(
        header = HeaderChrome.OneUiHeroCard,
        settings = SettingsChrome.LargeSoftPanels,
        dayRow = DayRowChrome.SoftBlocks,
        summary = SummaryChrome.SoftDock,
        airy = true,
    ),
)

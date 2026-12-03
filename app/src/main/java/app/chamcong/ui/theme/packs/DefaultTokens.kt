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
 * Default / classic ChamCong — first-run look.
 * AdaptiveShell + cover compact header + imePadding stay intact.
 */
fun buildDefaultTokens(): UiThemeTokens = UiThemeTokens(
    style = AppUiStyle.DEFAULT,
    labelEn = "Default",
    labelVi = "Mặc định",
    blurbEn = "Classic ChamCong",
    blurbVi = "ChamCong gốc",
    pageBg = Color(0xFFF7F4EE),
    surface = Color(0xFFF7F4EE),
    surfaceAlt = Color(0xFFE8E1D4),
    ink = Color(0xFF1C1B19),
    muted = Color(0xFF5C574F),
    line = Color(0xFFD7D0C4),
    header = Color(0xFFE8E1D4),
    sundayWash = Color(0xFFD7EAF7),
    saturdayWash = Color(0xFFF3E7D8),
    accent = Color(0xFF2F6B4F),
    accentOn = Color.White,
    danger = Color(0xFFA33B2B),
    chipIdle = Color(0xFFEFE9DE),
    chipActive = Color(0xFF2F6B4F),
    summaryBar = Color(0xFF24352C),
    summaryOn = Color.White,
    settingsPageBg = Color(0xFFF2F0EB),
    settingsCardBg = Color(0xFFFFFFFF),
    // Radii / chrome match original ChamCong (pre-theme packs).
    cardRadius = 22.dp,
    fieldRadius = 14.dp,
    rowRadius = 8.dp,
    cardElevation = 0.dp,
    settingsHairline = false,
    compact = false,
    layout = UiLayoutContract(
        header = HeaderChrome.SheetStack,
        settings = SettingsChrome.ClassicDefault,
        dayRow = DayRowChrome.SheetGrid,
        summary = SummaryChrome.BottomBar,
    ),
)

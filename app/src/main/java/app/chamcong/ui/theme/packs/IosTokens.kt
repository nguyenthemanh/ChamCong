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
 * Liquid Glass (iOS 26/27) — specular translucent chrome, large title, grouped insets.
 * AdaptiveShell + cover compact header + imePadding stay intact.
 */
fun buildIosTokens(): UiThemeTokens = UiThemeTokens(
    style = AppUiStyle.IOS,
    labelEn = "Liquid Glass",
    labelVi = "Liquid Glass",
    blurbEn = "iOS 27 glossy glass",
    blurbVi = "Kính bóng iOS 27",
    pageBg = Color(0xFFDDE4F0),
    surface = Color(0xF2FFFFFF),
    surfaceAlt = Color(0xCCE8EEF8),
    ink = Color(0xFF1C1C1E),
    muted = Color(0xFF8E8E93),
    line = Color(0x80B8C0D0),
    header = Color(0xE6F5F7FC),
    sundayWash = Color(0x28FF3B30),
    saturdayWash = Color(0x28007AFF),
    accent = Color(0xFF007AFF),
    accentOn = Color.White,
    danger = Color(0xFFFF3B30),
    chipIdle = Color(0xB3FFFFFF),
    chipActive = Color(0xFF007AFF),
    summaryBar = Color(0xCC1C1C1E),
    summaryOn = Color.White,
    settingsPageBg = Color(0xFFDDE4F0),
    settingsCardBg = Color(0xF2FFFFFF),
    cardRadius = 18.dp,
    fieldRadius = 14.dp,
    rowRadius = 16.dp,
    cardElevation = 0.dp,
    settingsHairline = true,
    compact = false,
    layout = UiLayoutContract(
        header = HeaderChrome.IosLargeTitle,
        settings = SettingsChrome.GroupedInsetGlass,
        dayRow = DayRowChrome.InsetGrouped,
        summary = SummaryChrome.FloatingGlass,
        glass = true,
    ),
)

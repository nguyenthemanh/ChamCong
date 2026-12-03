package app.chamcong.ui.theme

/**
 * Structural chrome — each style must rearrange UI, not only recolor.
 * Device posture (Fold cover / book / tabletop, bar, tablet) stays in AdaptiveLayout.
 * Do NOT reintroduce: cover empty header (displaySmall), missing imePadding, collapsed dual-pane.
 */
enum class HeaderChrome {
    /** Paper timesheet: app name → title → employee card → actions beside. */
    SheetStack,

    /** iOS-like: large title, trailing icon cluster, employee as inset grouped row. */
    IosLargeTitle,

    /** One UI: oversized soft header card, actions as pill row under title. */
    OneUiHeroCard,

    /** Harmony: geometric toolbar strip, title centered, actions as square tiles. */
    HarmonyToolbar,

    /** Minimal: single ink line with title + text actions, no cards. */
    MinimalLine,
}

enum class SettingsChrome {
    /** Original ChamCong folders — Default only. */
    ClassicDefault,
    SoftCards,
    GroupedInsetGlass,
    LargeSoftPanels,
    GeometricBlocks,
    HairlineList,
}

enum class DayRowChrome {
    SheetGrid,
    InsetGrouped,
    SoftBlocks,
    GeometricCells,
    HairlineRows,
}

enum class SummaryChrome {
    BottomBar,
    FloatingGlass,
    SoftDock,
    GeometricStrip,
    MinimalRule,
}

data class UiLayoutContract(
    val header: HeaderChrome,
    val settings: SettingsChrome,
    val dayRow: DayRowChrome,
    val summary: SummaryChrome,
    /** Liquid Glass panels (iOS 26/27 specular translucency). */
    val glass: Boolean = false,
    /** Extra vertical rhythm for soft One UI cards. */
    val airy: Boolean = false,
    /** Hairline / dense Minimal chrome. */
    val austere: Boolean = false,
)

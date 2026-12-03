package app.chamcong.ui.theme

/**
 * App shells (report + settings + function icons).
 * Persisted on [app.chamcong.data.PaySettings.uiStyle].
 * [DEFAULT] is first-run / classic ChamCong.
 */
enum class AppUiStyle(val id: String) {
    /** Classic ChamCong — default on first install. */
    DEFAULT("default"),

    /** Warm paper timesheet shell. */
    SHEET("sheet"),

    /** Liquid Glass (iOS 26/27): glossy translucent chrome. */
    IOS("ios"),

    /** One UI: soft hero cards, pill actions. */
    ONE_UI("one_ui"),

    /** Harmony: geometric toolbar / tiles. */
    HARMONY("harmony"),

    /** Extreme minimal: hairline / ink. */
    MINIMAL("minimal");

    companion object {
        fun fromId(id: String?): AppUiStyle =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: DEFAULT
    }
}

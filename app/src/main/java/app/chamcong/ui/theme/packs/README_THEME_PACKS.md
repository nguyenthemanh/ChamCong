# Theme packs (5 styles × designer + reviewer)

Contract: `UiThemeTokens` in `../UiThemeTokens.kt`.
Replace the placeholder `UiThemes.ios|oneUi|harmony|minimal` (and refine `sheet` if assigned).

## Rules
1. Each pack MUST differ in **layout + interaction** (`UiLayoutContract`), not only colors.
2. No copying another pack’s hex colors, radii, or header/settings/day/summary chrome.
3. Settings / report header / tabs / summary / day rows must rearrange per style.
4. Keep Compose Material3; no new Gradle deps.
5. File naming: `IosTokens.kt`, `OneUiTokens.kt`, `HarmonyTokens.kt`, `MinimalTokens.kt`, `SheetTokens.kt`.
6. Export: `fun buildXxxTokens(): UiThemeTokens` then wire into `UiThemes`.

## Adaptive / device skeleton (mandatory — learn from prior bugs)
Themes only change **look**. They must NOT break posture/layout logic:

- **Bar phone / Fold cover (`DevicePosture.Closed`)**: single column, summary pinned bottom; keep compact header (`titleLarge`, not `displaySmall` lineHeight that left empty top); `imePadding` on setup/settings; hide primary CTA while IME open on FirstSetup.
- **Fold inner book (`DevicePosture.Book`)**: dual pane — theme colors apply to both panes; do not force single-column.
- **Tabletop half-open**: top sheet / bottom controls — denser paddings already exist; don’t inflate vertical chrome.
- **Tablet / Expanded width**: same Book-like dual structure via `AppWidthClass`.
- Never remove `AdaptiveShell` / `LocalAdaptive` branching in `MonthReportScreen`.
- Dialogs/settings must keep `imePadding` + scroll so keyboard doesn’t cover fields on tall narrow bars.

Reviewers: reject any theme change that collapses Fold/tablet into one layout or reintroduces cover empty-header / IME-cover bugs.

## Styles
- SHEET — warm paper timesheet
- IOS — light system gray, continuous corners, system blue accent
- ONE_UI — soft large cards, Samsung-like
- HARMONY — geometric, crisp, vivid accent
- MINIMAL — monochrome hairlines, almost no cards

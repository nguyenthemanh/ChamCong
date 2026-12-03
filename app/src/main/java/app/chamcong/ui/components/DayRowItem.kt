package app.chamcong.ui.components

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import app.chamcong.data.DayRow
import app.chamcong.data.MonthKey
import app.chamcong.data.PaySettings
import app.chamcong.data.SheetLabelFactory
import app.chamcong.data.SheetLabels
import app.chamcong.location.LocationSiteResolver
import app.chamcong.ui.i18n.AppStrings
import app.chamcong.ui.i18n.Strings
import app.chamcong.ui.theme.AppUiStyle
import app.chamcong.ui.theme.DayRowChrome
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.SheetInk
import app.chamcong.ui.theme.SheetLine
import app.chamcong.ui.theme.SheetMuted
import app.chamcong.ui.theme.liquidGlass
import app.chamcong.ui.theme.rememberThemeIcons
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SiteToolbarBg = Color(0xFF2B2B2B)
private val SiteToolbarFg = Color(0xFFF5F5F5)
private val SiteToolbarMuted = Color(0xFF9E9E9E)
private val SiteLocationAccent = Color(0xFF7DD3FC)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DayRowItem(
    row: DayRow,
    sheet: SheetLabels,
    settings: PaySettings,
    onChange: (site: String, hasFlag: Boolean, overtimeMinutes: Int) -> Unit,
    onStartFill: (site: String, fromDay: Int) -> Unit,
    confirmLabel: String,
    cancelLabel: String,
    modifier: Modifier = Modifier,
    monthKey: MonthKey? = null,
    fillHighlighted: Boolean = false,
    /** While choosing fill range, show this site name as a preview on highlighted rows. */
    fillPreviewSite: String? = null,
    fillModeActive: Boolean = false,
    onEditingChange: (Boolean) -> Unit = {},
) {
    // Do not key siteText on row.entry.site — that remounts mid-edit and kills the keyboard.
    var siteText by remember(monthKey, row.day) { mutableStateOf(row.entry.site) }
    var editing by remember(monthKey, row.day) { mutableStateOf(false) }
    var focused by remember(monthKey, row.day) { mutableStateOf(false) }
    var showOtPicker by remember(monthKey, row.day) { mutableStateOf(false) }
    var menuOpen by remember(monthKey, row.day) { mutableStateOf(false) }
    var ignoreFocusLoss by remember(monthKey, row.day) { mutableStateOf(false) }
    var locating by remember(monthKey, row.day) { mutableStateOf(false) }
    val otMinutes = row.entry.effectiveOvertimeMinutes
    val focusRequester = remember(monthKey, row.day) { FocusRequester() }
    val bringIntoViewRequester = remember(monthKey, row.day) { BringIntoViewRequester() }
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ui = Strings.of(settings.language)
    val density = LocalDensity.current

    fun applySite(next: String) {
        siteText = next
        val ot = if (next.isBlank()) 0 else otMinutes
        onChange(next, if (next.isBlank()) false else row.entry.hasFlag, ot)
    }

    fun fillFromLocation() {
        if (locating) return
        locating = true
        menuOpen = true
        scope.launch {
            val result = LocationSiteResolver.resolveSiteName(
                context = context,
                // Sheet region language (e.g. JA → 春日部市).
                language = settings.sheetLanguage,
            )
            locating = false
            result.onSuccess { name ->
                applySite(name)
                menuOpen = false
                Toast.makeText(context, name, Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                val msg = when (e.message) {
                    "need_location_permission" -> ui.siteLocationNeedPermission
                    else -> ui.siteLocationFail
                }
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) {
            menuOpen = true
            fillFromLocation()
        } else {
            Toast.makeText(context, ui.siteLocationNeedPermission, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(row.entry.site, editing) {
        if (!editing) siteText = row.entry.site
    }

    LaunchedEffect(editing) {
        if (!editing) return@LaunchedEffect
        ignoreFocusLoss = true
        // Retry focus: toolbar dismiss / IME can steal the first request.
        repeat(5) { attempt ->
            delay(if (attempt == 0) 16 else 70)
            runCatching { focusRequester.requestFocus() }
        }
        delay(200)
        ignoreFocusLoss = false
    }

    LaunchedEffect(editing) {
        onEditingChange(editing)
    }

    // After IME opens, scroll this row above the keyboard so the user can see input.
    LaunchedEffect(editing, focused) {
        if (!editing || !focused) return@LaunchedEffect
        delay(120)
        runCatching { bringIntoViewRequester.bringIntoView() }
        delay(280)
        runCatching { bringIntoViewRequester.bringIntoView() }
        delay(320)
        runCatching { bringIntoViewRequester.bringIntoView() }
    }

    val theme = LocalUiTheme.current
    val weekendBg by animateColorAsState(
        targetValue = when {
            row.isSunday -> theme.sundayWash
            row.isSaturday -> theme.saturdayWash
            else -> Color.Transparent
        },
        label = "rowBg",
    )
    val bg = if (fillHighlighted) theme.accent.copy(alpha = 0.22f) else weekendBg
    val displaySite = when {
        fillPreviewSite != null && fillHighlighted -> fillPreviewSite
        else -> siteText
    }
    val previewing = fillPreviewSite != null && fillHighlighted && siteText != fillPreviewSite

    fun openMenu() {
        if (fillModeActive) return
        focusManager.clearFocus(force = true)
        editing = false
        menuOpen = true
    }

    fun startEditing() {
        if (fillModeActive) return
        menuOpen = false
        ignoreFocusLoss = true
        editing = true
    }

    val rowShape = when (theme.layout.dayRow) {
        DayRowChrome.InsetGrouped -> RoundedCornerShape(10.dp)
        DayRowChrome.SoftBlocks -> RoundedCornerShape(14.dp)
        DayRowChrome.GeometricCells -> RoundedCornerShape(2.dp)
        DayRowChrome.HairlineRows -> RoundedCornerShape(0.dp)
        DayRowChrome.SheetGrid -> RoundedCornerShape(0.dp)
    }
    val rowPadH = when (theme.layout.dayRow) {
        DayRowChrome.InsetGrouped -> 12.dp
        DayRowChrome.SoftBlocks -> 10.dp
        DayRowChrome.HairlineRows -> 6.dp
        else -> 8.dp
    }
    val rowPadV = when (theme.layout.dayRow) {
        DayRowChrome.SoftBlocks -> 8.dp
        DayRowChrome.InsetGrouped -> 6.dp
        DayRowChrome.HairlineRows -> 3.dp
        else -> 4.dp
    }
    val chromeMod = modifier
        .fillMaxWidth()
        .bringIntoViewRequester(bringIntoViewRequester)
        .then(
            if (theme.layout.dayRow == DayRowChrome.InsetGrouped ||
                theme.layout.dayRow == DayRowChrome.SoftBlocks
            ) {
                Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            } else {
                Modifier
            },
        )
        .then(
            if (theme.layout.dayRow == DayRowChrome.InsetGrouped) {
                Modifier.liquidGlass(
                    shape = rowShape,
                    base = bg.copy(alpha = 0.55f).let {
                        // Keep wash tint under glass.
                        Color(
                            red = (bg.red * 0.35f + 1f * 0.65f).coerceIn(0f, 1f),
                            green = (bg.green * 0.35f + 1f * 0.65f).coerceIn(0f, 1f),
                            blue = (bg.blue * 0.35f + 1f * 0.65f).coerceIn(0f, 1f),
                            alpha = 0.52f,
                        )
                    },
                    elevation = 6.dp,
                )
            } else {
                Modifier
                    .clip(rowShape)
                    .background(bg)
                    .border(
                        width = when (theme.layout.dayRow) {
                            DayRowChrome.HairlineRows -> 0.5.dp
                            DayRowChrome.GeometricCells -> 1.dp
                            DayRowChrome.SoftBlocks -> 0.dp
                            DayRowChrome.SheetGrid -> 0.5.dp
                            DayRowChrome.InsetGrouped -> 0.5.dp
                        },
                        color = when (theme.layout.dayRow) {
                            DayRowChrome.GeometricCells -> theme.line.copy(alpha = 0.9f)
                            else -> SheetLine
                        },
                        shape = rowShape,
                    )
            },
        )
        .padding(horizontal = rowPadH, vertical = rowPadV)

    val weekdayColor = if (row.isSunday) Color(0xFF1E5F8A) else SheetMuted
    val weekdayWeight =
        if (row.isSunday || row.isSaturday) FontWeight.Bold else FontWeight.Normal

    @Composable
    fun SiteSlot(slotModifier: Modifier) {
        Box(modifier = slotModifier) {
            if (editing) {
                BasicTextField(
                    value = siteText,
                    onValueChange = { applySite(it) },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = SheetInk,
                        fontSize = if (theme.layout.dayRow == DayRowChrome.HairlineRows) 13.sp else 15.sp,
                        fontWeight = if (siteText.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                    ),
                    cursorBrush = SolidColor(theme.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged {
                            focused = it.isFocused
                            if (!it.isFocused && !ignoreFocusLoss) editing = false
                        },
                    decorationBox = { inner ->
                        SiteFieldChrome(focused = focused) {
                            if (siteText.isEmpty()) {
                                Text(
                                    text = sheet.sitePlaceholder,
                                    color = SheetMuted.copy(alpha = 0.55f),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            inner()
                        }
                    },
                )
            } else {
                SiteFieldChrome(
                    focused = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { openMenu() },
                            onDoubleClick = { startEditing() },
                            onLongClick = { openMenu() },
                        ),
                ) {
                    Text(
                        text = displaySite.ifBlank { sheet.sitePlaceholder },
                        color = when {
                            previewing -> theme.accent
                            displaySite.isBlank() -> SheetMuted.copy(alpha = 0.55f)
                            else -> SheetInk
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (displaySite.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (menuOpen) {
                // focusable=false: closing the bar must not clear window focus / kill upcoming edit.
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(0, with(density) { (-56).dp.toPx().roundToInt() }),
                    onDismissRequest = { if (!locating) menuOpen = false },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnClickOutside = !locating,
                        dismissOnBackPress = !locating,
                    ),
                ) {
                    SiteActionToolbar(
                        ui = ui,
                        hasText = siteText.isNotBlank(),
                        canPaste = !clipboard.getText()?.text.isNullOrEmpty(),
                        locating = locating,
                        onEdit = { startEditing() },
                        onCopy = {
                            menuOpen = false
                            if (siteText.isNotBlank()) clipboard.setText(AnnotatedString(siteText))
                        },
                        onCut = {
                            menuOpen = false
                            if (siteText.isNotBlank()) {
                                clipboard.setText(AnnotatedString(siteText))
                                applySite("")
                            }
                        },
                        onPaste = {
                            menuOpen = false
                            val pasted = clipboard.getText()?.text?.trim().orEmpty()
                            if (pasted.isNotEmpty()) applySite(pasted)
                        },
                        onClear = {
                            menuOpen = false
                            applySite("")
                        },
                        onFill = {
                            menuOpen = false
                            val value = siteText.trim()
                            if (value.isNotEmpty()) onStartFill(value, row.day)
                        },
                        onCurrentLocation = {
                            if (LocationSiteResolver.hasLocationPermission(context)) {
                                fillFromLocation()
                            } else {
                                menuOpen = false
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    ),
                                )
                            }
                        },
                    )
                }
            }
        }
    }

    @Composable
    fun TrailingActions() {
        if (settings.overtimeEnabled) {
            OtCell(
                minutes = otMinutes,
                enabled = siteText.isNotBlank(),
                onClick = { if (siteText.isNotBlank()) showOtPicker = true },
            )
        }
        if (settings.flagEnabled) {
            FlagChip(
                labelIdle = settings.flagLabelOff,
                labelActive = settings.flagLabelOn,
                enabled = siteText.isNotBlank(),
                active = row.entry.hasFlag && siteText.isNotBlank(),
                onClick = {
                    if (siteText.isNotBlank()) {
                        onChange(siteText, !row.entry.hasFlag, otMinutes)
                    }
                },
            )
        }
    }

    when (theme.layout.dayRow) {
        // One UI: stacked card — date strip on top, site full width below.
        DayRowChrome.SoftBlocks -> Column(
            modifier = chromeMod,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = row.day.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = theme.accent,
                    )
                }
                Text(
                    text = row.weekdayLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = weekdayColor,
                    fontWeight = weekdayWeight,
                    modifier = Modifier.weight(1f),
                )
                TrailingActions()
            }
            SiteSlot(Modifier.fillMaxWidth())
        }
        // iOS: inset card — circular day badge + site column.
        DayRowChrome.InsetGrouped -> Row(
            modifier = chromeMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(theme.header),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = row.day.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = SheetInk,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = row.weekdayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = weekdayColor,
                    fontWeight = weekdayWeight,
                )
                SiteSlot(Modifier.fillMaxWidth())
            }
            TrailingActions()
        }
        // Minimal: tight single line, narrower columns.
        DayRowChrome.HairlineRows -> Row(
            modifier = chromeMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = row.day.toString(),
                modifier = Modifier.width(22.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = SheetInk,
            )
            Text(
                text = row.weekdayLabel,
                modifier = Modifier.width(28.dp),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                color = weekdayColor,
                fontWeight = weekdayWeight,
            )
            SiteSlot(Modifier.weight(1f))
            TrailingActions()
        }
        // Harmony: each column is its own bordered cell.
        DayRowChrome.GeometricCells -> Row(
            modifier = chromeMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Text(
                text = row.day.toString(),
                modifier = Modifier
                    .width(28.dp)
                    .border(0.5.dp, theme.line)
                    .padding(vertical = 4.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = SheetInk,
            )
            Text(
                text = row.weekdayLabel,
                modifier = Modifier
                    .width(36.dp)
                    .border(0.5.dp, theme.line)
                    .padding(vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                color = weekdayColor,
                fontWeight = weekdayWeight,
            )
            SiteSlot(
                Modifier
                    .weight(1f)
                    .border(0.5.dp, theme.line)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
            if (settings.overtimeEnabled || settings.flagEnabled) {
                Row(
                    modifier = Modifier
                        .border(0.5.dp, theme.line)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TrailingActions()
                }
            }
        }
        // Default / Sheet: classic spreadsheet columns.
        DayRowChrome.SheetGrid -> Row(
            modifier = chromeMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = row.day.toString(),
                modifier = Modifier.width(28.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = SheetInk,
            )
            Text(
                text = row.weekdayLabel,
                modifier = Modifier.width(36.dp),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                color = weekdayColor,
                fontWeight = weekdayWeight,
            )
            SiteSlot(Modifier.weight(1f))
            TrailingActions()
        }
    }

    if (showOtPicker && settings.overtimeEnabled) {
        OvertimePickerDialog(
            initialMinutes = otMinutes,
            sheet = sheet,
            title = sheet.colOt,
            confirmLabel = confirmLabel,
            cancelLabel = cancelLabel,
            onConfirm = { mins ->
                showOtPicker = false
                onChange(siteText, row.entry.hasFlag, mins)
            },
            onDismiss = { showOtPicker = false },
        )
    }
}

@Composable
private fun SiteFieldChrome(
    focused: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val theme = LocalUiTheme.current
    val shape = RoundedCornerShape(if (theme.layout.glass) 12.dp else 8.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .then(
                if (theme.layout.glass) {
                    Modifier.liquidGlass(
                        shape = shape,
                        base = if (focused) {
                            Color.White.copy(alpha = 0.55f)
                        } else {
                            Color.White.copy(alpha = 0.28f)
                        },
                        elevation = if (focused) 6.dp else 2.dp,
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .background(if (focused) Color.White.copy(alpha = 0.7f) else Color.Transparent)
                },
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        content()
    }
}

private enum class SiteToolbarStyle {
    /** Original ChamCong dark floating bar + labels. */
    ClassicDark,
    /** Warm paper strip. */
    SheetPaper,
    /** iOS Liquid Glass: glossy circles + labels. */
    IosGlass,
    /** One UI: soft light dock, big pills. */
    OneUiDock,
    /** Harmony: steel geometric squares + labels. */
    HarmonyStrip,
    /** Minimal: hairline ink bar + labels. */
    MinimalLine,
}

@Composable
private fun SiteActionToolbar(
    ui: AppStrings,
    hasText: Boolean,
    canPaste: Boolean,
    locating: Boolean,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onFill: () -> Unit,
    onCurrentLocation: () -> Unit,
) {
    val theme = LocalUiTheme.current
    val icons = rememberThemeIcons()
    val style = when (theme.style) {
        AppUiStyle.DEFAULT -> SiteToolbarStyle.ClassicDark
        AppUiStyle.SHEET -> SiteToolbarStyle.SheetPaper
        AppUiStyle.IOS -> SiteToolbarStyle.IosGlass
        AppUiStyle.ONE_UI -> SiteToolbarStyle.OneUiDock
        AppUiStyle.HARMONY -> SiteToolbarStyle.HarmonyStrip
        AppUiStyle.MINIMAL -> SiteToolbarStyle.MinimalLine
    }
    val actions = listOf(
        SiteTbAction(icons.location, if (locating) ui.siteLocationBusy else ui.siteCurrentLocation, !locating, true, locating, onCurrentLocation),
        SiteTbAction(icons.edit, ui.siteEdit, true, false, false, onEdit),
        SiteTbAction(icons.copy, ui.siteCopy, hasText, false, false, onCopy),
        SiteTbAction(icons.paste, ui.sitePaste, canPaste, false, false, onPaste),
        SiteTbAction(icons.fillDown, ui.siteFill, hasText, false, false, onFill),
        SiteTbAction(icons.cut, ui.siteCut, hasText, false, false, onCut),
        SiteTbAction(icons.backspace, ui.siteClear, hasText, false, false, onClear),
    )

    when (style) {
        SiteToolbarStyle.ClassicDark -> {
            Surface(
                color = SiteToolbarBg,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 10.dp,
                tonalElevation = 0.dp,
            ) {
                SiteToolbarRow(
                    actions = actions,
                    barStyle = style,
                    accent = SiteLocationAccent,
                    fg = SiteToolbarFg,
                    muted = SiteToolbarMuted,
                    showLabels = true,
                    iconOnlyCircle = false,
                    squareTiles = false,
                    softPill = false,
                )
            }
        }
        SiteToolbarStyle.SheetPaper -> {
            Surface(
                color = theme.header,
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, theme.line),
            ) {
                SiteToolbarRow(
                    actions = actions,
                    barStyle = style,
                    accent = theme.accent,
                    fg = theme.ink,
                    muted = theme.muted,
                    showLabels = true,
                    iconOnlyCircle = false,
                    squareTiles = false,
                    softPill = false,
                )
            }
        }
        SiteToolbarStyle.IosGlass -> {
            val barShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier.liquidGlass(
                    shape = barShape,
                    base = theme.surface.copy(alpha = 0.48f),
                    elevation = 16.dp,
                ),
            ) {
                SiteToolbarRow(
                    actions = actions,
                    barStyle = style,
                    accent = theme.accent,
                    fg = theme.ink,
                    muted = theme.muted,
                    showLabels = true,
                    iconOnlyCircle = true,
                    squareTiles = false,
                    softPill = false,
                )
            }
        }
        SiteToolbarStyle.OneUiDock -> {
            Surface(
                color = theme.surface,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp,
            ) {
                SiteToolbarRow(
                    actions = actions,
                    barStyle = style,
                    accent = theme.accent,
                    fg = theme.ink,
                    muted = theme.muted,
                    showLabels = true,
                    iconOnlyCircle = false,
                    squareTiles = false,
                    softPill = true,
                )
            }
        }
        SiteToolbarStyle.HarmonyStrip -> {
            Surface(
                color = theme.summaryBar,
                shape = RoundedCornerShape(4.dp),
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, theme.accent.copy(alpha = 0.45f)),
            ) {
                SiteToolbarRow(
                    actions = actions,
                    barStyle = style,
                    accent = theme.accent,
                    fg = theme.summaryOn,
                    muted = theme.summaryOn.copy(alpha = 0.45f),
                    showLabels = true,
                    iconOnlyCircle = false,
                    squareTiles = true,
                    softPill = false,
                )
            }
        }
        SiteToolbarStyle.MinimalLine -> {
            Row(
                Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, theme.line)
                    .background(theme.pageBg)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.forEach { a ->
                    SiteToolbarAction(
                        action = a,
                        accentColor = theme.ink,
                        fg = theme.ink,
                        muted = theme.muted,
                        showLabel = true,
                        iconOnlyCircle = false,
                        squareTile = false,
                        softPill = false,
                        compact = true,
                    )
                }
            }
        }
    }
}

private data class SiteTbAction(
    val icon: ImageVector,
    val label: String,
    val enabled: Boolean,
    val accent: Boolean,
    val loading: Boolean,
    val onClick: () -> Unit,
)

@Composable
private fun SiteToolbarRow(
    actions: List<SiteTbAction>,
    barStyle: SiteToolbarStyle,
    accent: Color,
    fg: Color,
    muted: Color,
    showLabels: Boolean,
    iconOnlyCircle: Boolean,
    squareTiles: Boolean,
    softPill: Boolean,
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(
                horizontal = if (softPill || iconOnlyCircle) 10.dp else 8.dp,
                vertical = if (softPill) 10.dp else if (iconOnlyCircle) 8.dp else 8.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(
            when {
                softPill -> 6.dp
                iconOnlyCircle -> 4.dp
                squareTiles -> 4.dp
                else -> 2.dp
            },
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { a ->
            SiteToolbarAction(
                action = a,
                accentColor = accent,
                fg = fg,
                muted = muted,
                showLabel = showLabels,
                iconOnlyCircle = iconOnlyCircle,
                squareTile = squareTiles,
                softPill = softPill,
                compact = barStyle == SiteToolbarStyle.MinimalLine,
            )
        }
    }
}

@Composable
private fun SiteToolbarAction(
    action: SiteTbAction,
    accentColor: Color,
    fg: Color,
    muted: Color,
    showLabel: Boolean,
    iconOnlyCircle: Boolean,
    squareTile: Boolean,
    softPill: Boolean,
    compact: Boolean = false,
) {
    val tint = when {
        !action.enabled && !action.loading -> muted
        action.accent || action.loading -> accentColor
        else -> fg
    }
    val shape = when {
        iconOnlyCircle -> CircleShape
        squareTile -> RoundedCornerShape(4.dp)
        softPill -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(10.dp)
    }
    val minW = when {
        showLabel && (iconOnlyCircle || squareTile || softPill) -> 56.dp
        showLabel -> 64.dp
        compact || iconOnlyCircle || squareTile -> 40.dp
        softPill -> 56.dp
        else -> 48.dp
    }
    Column(
        modifier = Modifier
            .widthIn(min = minW)
            .clip(shape)
            .then(
                when {
                    iconOnlyCircle -> Modifier
                        .background(accentColor.copy(alpha = if (action.accent) 0.14f else 0.08f))
                    squareTile -> Modifier
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, accentColor.copy(alpha = 0.4f), shape)
                    softPill -> Modifier.background(accentColor.copy(alpha = if (action.accent) 0.18f else 0.08f))
                    else -> Modifier
                },
            )
            .clickable(enabled = action.enabled && !action.loading, onClick = action.onClick)
            .padding(
                horizontal = 8.dp,
                vertical = if (showLabel) 6.dp else if (iconOnlyCircle || squareTile) 8.dp else 6.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (showLabel) 4.dp else 0.dp),
    ) {
        Box(
            modifier = Modifier.size(if (compact) 18.dp else 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (action.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = accentColor,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = action.icon,
                    contentDescription = action.label,
                    tint = tint,
                    modifier = Modifier.size(if (compact) 18.dp else 22.dp),
                )
            }
        }
        if (showLabel) {
            Text(
                text = action.label,
                color = tint,
                fontSize = if (softPill || compact) 9.sp else 10.sp,
                lineHeight = 11.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun OtCell(
    minutes: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalUiTheme.current
    val hasOt = minutes > 0
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> theme.chipIdle.copy(alpha = 0.5f)
            hasOt -> theme.accent.copy(alpha = 0.16f)
            else -> theme.chipIdle
        },
        label = "otBg",
    )
    val shape = RoundedCornerShape(if (theme.layout.glass) 12.dp else 8.dp)
    Box(
        modifier = Modifier
            .width(54.dp)
            .height(32.dp)
            .then(
                if (theme.layout.glass) {
                    Modifier.liquidGlass(
                        shape = shape,
                        base = if (hasOt) theme.accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.35f),
                        elevation = 4.dp,
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .background(bg)
                        .border(
                            width = 1.dp,
                            color = if (hasOt) theme.accent.copy(alpha = 0.4f) else SheetLine,
                            shape = shape,
                        )
                },
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (hasOt) SheetLabelFactory.formatHhMm(minutes) else "—:—",
            color = when {
                !enabled -> SheetMuted.copy(alpha = 0.4f)
                hasOt -> theme.accent
                else -> SheetMuted
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (hasOt) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FlagChip(
    labelIdle: String,
    labelActive: String,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalUiTheme.current
    val bg by animateColorAsState(
        targetValue = if (active) theme.chipActive else theme.chipIdle,
        label = "chipBg",
    )
    val glass = theme.layout.glass
    val fg = when {
        glass && active -> Color.White
        active -> theme.accentOn
        else -> SheetMuted.copy(alpha = if (enabled) 1f else 0.45f)
    }
    val shape = RoundedCornerShape(if (glass) 14.dp else 10.dp)

    Box(
        modifier = Modifier
            .then(
                if (glass) {
                    Modifier.liquidGlass(
                        shape = shape,
                        base = if (active) theme.accent.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.35f),
                        elevation = if (active) 6.dp else 3.dp,
                    )
                } else {
                    Modifier.clip(shape).background(bg)
                },
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (active) labelActive else labelIdle,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

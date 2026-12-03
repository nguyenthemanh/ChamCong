package app.chamcong.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.input.pointer.positionChange
import kotlin.math.abs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.delay
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.chamcong.AppLocale
import app.chamcong.WhatsNew
import app.chamcong.data.DayRow
import app.chamcong.data.MonthKey
import app.chamcong.data.PaySettings
import app.chamcong.data.SheetLabelFactory
import app.chamcong.data.SheetLabels
import app.chamcong.data.daysInFillRange
import app.chamcong.ui.components.DayRowItem
import app.chamcong.ui.components.FirstSetupScreen
import app.chamcong.ui.components.MonthTabs
import app.chamcong.ui.components.SettingsDialog
import app.chamcong.ui.components.ShareDialog
import app.chamcong.ui.components.SummaryFooter
import app.chamcong.ui.components.SummaryVariant
import app.chamcong.ui.components.VerticalMonthWheel
import app.chamcong.ui.components.WhatsNewDialog
import app.chamcong.ui.i18n.AppStrings
import app.chamcong.ui.i18n.Strings
import app.chamcong.ui.theme.AccentGreen
import app.chamcong.ui.theme.AppUiStyle
import app.chamcong.ui.theme.ChamCongTheme
import app.chamcong.ui.theme.ChipIdle
import app.chamcong.ui.theme.DayRowChrome
import app.chamcong.ui.theme.HeaderChrome
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.SheetInk
import app.chamcong.ui.theme.SheetLine
import app.chamcong.ui.theme.SheetMuted
import app.chamcong.ui.theme.rememberThemeIcons
import app.chamcong.ui.theme.liquidGlass
import app.chamcong.ui.theme.liquidGlassCapsule
import app.chamcong.ui.theme.liquidPageBrush
import app.chamcong.ui.theme.themeHeaderBar
import app.chamcong.ui.theme.themePanel
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Settings
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun MonthReportScreen(
    viewModel: ReportViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Theme wraps all postures (cover / book / tabletop / tablet) — visual only.
    ChamCongTheme(style = state.settings.uiStyle) {
        MonthReportScreenContent(viewModel = viewModel, state = state)
    }
}

@Composable
private fun MonthReportScreenContent(
    viewModel: ReportViewModel,
    state: ReportUiState,
) {
    val cloud by viewModel.cloudAccount.collectAsStateWithLifecycle()
    val ui = Strings.of(state.settings.language)
    val sheet = SheetLabelFactory.of(state.settings.sheetLanguage)
    val context = LocalContext.current
    val appNameWithLang = ui.appTitle
    val adaptive = LocalAdaptive.current
    val theme = LocalUiTheme.current

    SideEffect {
        (context as? Activity)?.title = appNameWithLang
    }

    LaunchedEffect(state.setupReady, state.settings.language, state.settings.uiStyle) {
        if (state.setupReady) {
            AppLocale.apply(context, state.settings.language, state.settings.uiStyle)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.shareEvents.collectLatest { event ->
            when (event) {
                is ShareEvent.Ready -> {
                    event.note?.let {
                        Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                    }
                    context.startActivity(event.intent)
                }
                is ShareEvent.Failed -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (!state.setupReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(theme.pageBg),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (!state.setupDone) {
        FirstSetupScreen(
            initial = state.settings,
            onFinish = viewModel::completeFirstSetup,
        )
        return
    }

    var whatsNew by remember { mutableStateOf<WhatsNew.Pending?>(null) }
    LaunchedEffect(state.setupDone, state.settings.language) {
        if (!state.setupDone) return@LaunchedEffect
        whatsNew = WhatsNew.consumeIfUpgraded(context, state.settings.language)
    }

    whatsNew?.let { pending ->
        WhatsNewDialog(
            title = ui.whatsNewTitle.format(pending.versionName),
            bullets = pending.bullets,
            confirmLabel = ui.whatsNewOk,
            onDismiss = {
                WhatsNew.markSeen(context)
                whatsNew = null
            },
        )
    }

    val onSaveToast = {
        viewModel.keepAndSync()
        Toast.makeText(context, ui.saved, Toast.LENGTH_SHORT).show()
    }

    when (adaptive.posture) {
        DevicePosture.Closed -> CoverScreenLayout(
            state = state,
            ui = ui,
            sheet = sheet,
            appNameWithLang = appNameWithLang,
            onSave = onSaveToast,
            onCreateMonth = viewModel::createNewMonth,
            onShare = { viewModel.openShare(true) },
            onSettings = { viewModel.openSettings(true) },
            onSelectMonth = viewModel::selectMonth,
            onPrev = viewModel::prevMonth,
            onNext = viewModel::nextMonth,
            onDeleteMonth = viewModel::deleteMonth,
            onDayChange = viewModel::updateDay,
            onFillSiteRange = viewModel::fillSiteRange,
        )
        DevicePosture.Book -> UnfoldedBookLayout(
            state = state,
            ui = ui,
            sheet = sheet,
            appNameWithLang = appNameWithLang,
            pad = adaptive.horizontalPadding,
            onSave = onSaveToast,
            onCreateMonth = viewModel::createNewMonth,
            onShare = { viewModel.openShare(true) },
            onSettings = { viewModel.openSettings(true) },
            onSelectMonth = viewModel::selectMonth,
            onPrev = viewModel::prevMonth,
            onNext = viewModel::nextMonth,
            onDeleteMonth = viewModel::deleteMonth,
            onDayChange = viewModel::updateDay,
            onFillSiteRange = viewModel::fillSiteRange,
        )
        DevicePosture.Tabletop -> TabletopLayout(
            state = state,
            ui = ui,
            sheet = sheet,
            appNameWithLang = appNameWithLang,
            onSave = onSaveToast,
            onCreateMonth = viewModel::createNewMonth,
            onShare = { viewModel.openShare(true) },
            onSettings = { viewModel.openSettings(true) },
            onSelectMonth = viewModel::selectMonth,
            onPrev = viewModel::prevMonth,
            onNext = viewModel::nextMonth,
            onDeleteMonth = viewModel::deleteMonth,
            onDayChange = viewModel::updateDay,
            onFillSiteRange = viewModel::fillSiteRange,
        )
    }

    if (state.showSettings) {
        SettingsDialog(
            settings = state.settings,
            cloud = cloud,
            onDismiss = { viewModel.openSettings(false) },
            onSave = viewModel::saveSettings,
            onClearAllData = viewModel::clearAllData,
            onGoogleSignIn = viewModel::signInGoogle,
            onGoogleSignOut = viewModel::signOutGoogle,
            onGoogleSyncNow = viewModel::syncGoogleNow,
        )
    }

    if (state.showShare || state.exporting) {
        ShareDialog(
            strings = ui,
            exporting = state.exporting,
            onDismiss = { viewModel.openShare(false) },
            onShare = viewModel::share,
        )
    }
}

/** Outer cover / closed phone: single column, summary pinned at bottom. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CoverScreenLayout(
    state: ReportUiState,
    ui: AppStrings,
    sheet: SheetLabels,
    appNameWithLang: String,
    onSave: () -> Unit,
    onCreateMonth: () -> Unit,
    onShare: () -> Unit,
    onSettings: () -> Unit,
    onSelectMonth: (MonthKey) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDeleteMonth: (MonthKey) -> Unit,
    onDayChange: (Int, String, Boolean, Int) -> Unit,
    onFillSiteRange: (String, Int, Int) -> Unit,
) {
    // Cover is short: hide summary while IME is up so day rows can rise above the keyboard.
    val imeVisible = WindowInsets.isImeVisible
    val theme = LocalUiTheme.current
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (theme.layout.glass) {
                    Modifier.background(liquidPageBrush(theme.pageBg))
                } else {
                    Modifier.background(theme.pageBg)
                },
            ),
        containerColor = if (theme.layout.glass) Color.Transparent else theme.pageBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!imeVisible) {
                Column(Modifier.navigationBarsPadding()) {
                    SummaryFooter(
                        summary = state.summary,
                        sheet = sheet,
                        settings = state.settings,
                    )
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .imePadding(),
        ) {
            ReportHeader(
                appName = appNameWithLang,
                title = state.settings.resolvedSheetTitle(),
                yearMonth = sheet.monthLabel(state.selectedMonth),
                employeeName = state.settings.employeeName,
                employeeKana = state.settings.employeeNameKana,
                namePrefix = sheet.namePrefix,
                saveLabel = ui.save,
                newMonthLabel = ui.newMonth,
                shareLabel = ui.share,
                settingsLabel = ui.settings,
                mode = HeaderMode.Cover,
                onSave = onSave,
                onCreateMonth = onCreateMonth,
                onShare = onShare,
                onSettings = onSettings,
            )
            MonthTabs(
                months = state.months,
                selected = state.selectedMonth,
                sheet = sheet,
                onSelect = onSelectMonth,
                onPrev = onPrev,
                onNext = onNext,
                prevLabel = ui.prevMonth,
                nextLabel = ui.nextMonth,
                deleteLabel = ui.deleteMonth,
                deleteTitle = ui.deleteMonthConfirmTitle,
                deleteBody = ui.deleteMonthConfirmBody,
                deleteConfirm = ui.deleteMonthConfirm,
                cancelLabel = ui.cancel,
                onDeleteMonth = onDeleteMonth,
                compact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 2.dp),
            )
            DaysPane(
                rows = state.rows,
                sheet = sheet,
                settings = state.settings,
                exporting = state.exporting,
                onDayChange = onDayChange,
                onFillSiteRange = onFillSiteRange,
                monthKey = state.selectedMonth,
                modifier = Modifier.weight(1f),
                applyImePadding = false,
            )
        }
    }
}

/**
 * Inner unfolded (book): compact left rail + wide day sheet.
 * Not a scaled cover — rail is narrow and fully filled (no empty green hole).
 */
@Composable
private fun UnfoldedBookLayout(
    state: ReportUiState,
    ui: AppStrings,
    sheet: SheetLabels,
    appNameWithLang: String,
    pad: androidx.compose.ui.unit.Dp,
    onSave: () -> Unit,
    onCreateMonth: () -> Unit,
    onShare: () -> Unit,
    onSettings: () -> Unit,
    onSelectMonth: (MonthKey) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDeleteMonth: (MonthKey) -> Unit,
    onDayChange: (Int, String, Boolean, Int) -> Unit,
    onFillSiteRange: (String, Int, Int) -> Unit,
) {
    val bookTheme = LocalUiTheme.current
    Row(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (bookTheme.layout.glass) {
                    Modifier.background(liquidPageBrush(bookTheme.pageBg))
                } else {
                    Modifier.background(bookTheme.pageBg)
                },
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = pad, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Column(
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(ChipIdle)
                .border(1.dp, SheetLine, RoundedCornerShape(18.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val railIcons = rememberThemeIcons()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ui.appTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalUiTheme.current.accent,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                    IconButton(onClick = onShare, modifier = Modifier.height(36.dp)) {
                        Icon(railIcons.share, ui.share, tint = SheetInk)
                    }
                    IconButton(onClick = onSettings, modifier = Modifier.height(36.dp)) {
                        Icon(railIcons.settings, ui.settings, tint = SheetInk)
                    }
                }
            }
            Text(
                text = state.settings.resolvedSheetTitle(),
                style = MaterialTheme.typography.titleMedium,
                color = SheetInk,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = sheet.monthLabel(state.selectedMonth),
                style = MaterialTheme.typography.bodyMedium,
                color = SheetMuted,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "${sheet.namePrefix}${state.settings.employeeName}",
                style = MaterialTheme.typography.bodyMedium,
                color = SheetInk,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (state.settings.employeeNameKana.isNotBlank()) {
                Text(
                    text = state.settings.employeeNameKana,
                    style = MaterialTheme.typography.bodySmall,
                    color = SheetMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            TextButton(
                onClick = onCreateMonth,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(railIcons.addMonth, null, tint = LocalUiTheme.current.accent, modifier = Modifier.padding(end = 4.dp))
                Text(ui.newMonth, color = LocalUiTheme.current.accent, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            TextButton(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    railIcons.save,
                    contentDescription = null,
                    tint = LocalUiTheme.current.accent,
                    modifier = Modifier.padding(end = 6.dp),
                )
                Text(ui.save, color = LocalUiTheme.current.accent, fontWeight = FontWeight.Bold)
            }

            VerticalMonthWheel(
                months = state.months,
                selected = state.selectedMonth,
                sheet = sheet,
                onSelect = onSelectMonth,
                deleteLabel = ui.deleteMonth,
                deleteTitle = ui.deleteMonthConfirmTitle,
                deleteBody = ui.deleteMonthConfirmBody,
                deleteConfirm = ui.deleteMonthConfirm,
                cancelLabel = ui.cancel,
                onDeleteMonth = onDeleteMonth,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.weight(1f, fill = true))

            SummaryFooter(
                summary = state.summary,
                sheet = sheet,
                settings = state.settings,
                variant = SummaryVariant.Panel,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        BookPaneDivider(Modifier.padding(horizontal = 10.dp))

        DaysPane(
            rows = state.rows,
            sheet = sheet,
            settings = state.settings,
            exporting = state.exporting,
            onDayChange = onDayChange,
            onFillSiteRange = onFillSiteRange,
            monthKey = state.selectedMonth,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

/** Half-open tabletop: sheet on top half, controls + summary below hinge. */
@Composable
private fun TabletopLayout(
    state: ReportUiState,
    ui: AppStrings,
    sheet: SheetLabels,
    appNameWithLang: String,
    onSave: () -> Unit,
    onCreateMonth: () -> Unit,
    onShare: () -> Unit,
    onSettings: () -> Unit,
    onSelectMonth: (MonthKey) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDeleteMonth: (MonthKey) -> Unit,
    onDayChange: (Int, String, Boolean, Int) -> Unit,
    onFillSiteRange: (String, Int, Int) -> Unit,
) {
    val tableTheme = LocalUiTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (tableTheme.layout.glass) {
                    Modifier.background(liquidPageBrush(tableTheme.pageBg))
                } else {
                    Modifier.background(tableTheme.pageBg)
                },
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        DaysPane(
            rows = state.rows,
            sheet = sheet,
            settings = state.settings,
            exporting = state.exporting,
            onDayChange = onDayChange,
            onFillSiteRange = onFillSiteRange,
            monthKey = state.selectedMonth,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        )
        FoldHingeSpacer()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalUiTheme.current.header.copy(alpha = 0.4f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ReportHeader(
                appName = appNameWithLang,
                title = state.settings.resolvedSheetTitle(),
                yearMonth = sheet.monthLabel(state.selectedMonth),
                employeeName = state.settings.employeeName,
                employeeKana = state.settings.employeeNameKana,
                namePrefix = sheet.namePrefix,
                saveLabel = ui.save,
                newMonthLabel = ui.newMonth,
                shareLabel = ui.share,
                settingsLabel = ui.settings,
                mode = HeaderMode.Tabletop,
                onSave = onSave,
                onCreateMonth = onCreateMonth,
                onShare = onShare,
                onSettings = onSettings,
            )
            VerticalMonthWheel(
                months = state.months,
                selected = state.selectedMonth,
                sheet = sheet,
                onSelect = onSelectMonth,
                deleteLabel = ui.deleteMonth,
                deleteTitle = ui.deleteMonthConfirmTitle,
                deleteBody = ui.deleteMonthConfirmBody,
                deleteConfirm = ui.deleteMonthConfirm,
                cancelLabel = ui.cancel,
                onDeleteMonth = onDeleteMonth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
            )
            SummaryFooter(
                summary = state.summary,
                sheet = sheet,
                settings = state.settings,
            )
        }
    }
}

private data class FillDragSession(
    val site: String,
    /** Original cell day — kept while stretching from a single cell. */
    val anchorDay: Int,
    val fromDay: Int,
    val toDay: Int,
) {
    val lo: Int get() = minOf(fromDay, toDay)
    val hi: Int get() = maxOf(fromDay, toDay)

    /** First stretch from the start cell: range always includes the anchor. */
    fun stretchFromAnchor(day: Int): FillDragSession =
        copy(fromDay = minOf(anchorDay, day), toDay = maxOf(anchorDay, day))

    /** Top ↑ handle: move the upper end only. */
    fun moveTopTo(day: Int): FillDragSession {
        val newLo = day.coerceAtMost(hi)
        return copy(fromDay = newLo, toDay = hi)
    }

    /** Bottom ↓ handle: move the lower end only. */
    fun moveBottomTo(day: Int): FillDragSession {
        val newHi = day.coerceAtLeast(lo)
        return copy(fromDay = lo, toDay = newHi)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DaysPane(
    rows: List<DayRow>,
    sheet: SheetLabels,
    settings: PaySettings,
    exporting: Boolean,
    onDayChange: (Int, String, Boolean, Int) -> Unit,
    onFillSiteRange: (String, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    monthKey: MonthKey? = null,
    applyImePadding: Boolean = true,
) {
    val month = monthKey
    val ui = Strings.of(settings.language)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val edgePx = with(density) { 56.dp.toPx() }
    val scrollStep = with(density) { 28.dp.toPx() }
    var fill by remember(month) { mutableStateOf<FillDragSession?>(null) }
    var editingDay by remember(month) { mutableStateOf<Int?>(null) }
    val fillRange = fill?.let { daysInFillRange(it.fromDay, it.toDay).toSet() }.orEmpty()
    val imeVisible = WindowInsets.isImeVisible
    val imeBottomPx = WindowInsets.ime.getBottom(density)

    BackHandler(enabled = fill != null) { fill = null }

    // Keep the editing day above the keyboard after IME / layout settles.
    LaunchedEffect(editingDay, imeVisible, imeBottomPx) {
        val day = editingDay ?: return@LaunchedEffect
        if (!imeVisible) return@LaunchedEffect
        val index = rows.indexOfFirst { it.day == day }
        if (index < 0) return@LaunchedEffect
        delay(60)
        runCatching { listState.scrollToItem(index) }
        delay(220)
        runCatching { listState.scrollToItem(index) }
        // Nudge a bit more so the field sits clearly above the IME edge.
        delay(80)
        runCatching { listState.animateScrollBy(with(density) { 48.dp.toPx() }) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyImePadding) Modifier.imePadding() else Modifier),
    ) {
        TableHeader(
            sheet = sheet,
            flagColumn = settings.flagLabelOff,
            showFlag = settings.flagEnabled,
            showOt = settings.overtimeEnabled,
        )
        if (fill != null) {
            val fillTheme = LocalUiTheme.current
            val fillShape = RoundedCornerShape(if (fillTheme.layout.glass) 14.dp else 8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .then(
                        if (fillTheme.layout.glass) {
                            Modifier.liquidGlass(
                                shape = fillShape,
                                base = fillTheme.accent.copy(alpha = 0.28f),
                                elevation = 6.dp,
                            )
                        } else {
                            Modifier
                                .clip(fillShape)
                                .background(fillTheme.accent.copy(alpha = 0.14f))
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                    Text(
                        text = ui.siteFillHint,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = SheetInk,
                    )
                TextButton(
                    onClick = {
                        val session = fill ?: return@TextButton
                        onFillSiteRange(session.site, session.fromDay, session.toDay)
                        fill = null
                    },
                ) {
                    Text(
                        text = ui.siteFillDone,
                        color = LocalUiTheme.current.accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = fill == null,
                contentPadding = PaddingValues(bottom = if (imeVisible) 96.dp else 28.dp),
            ) {
                items(
                    items = rows,
                    key = { row ->
                        if (month != null) "${month.year}-${month.month}-${row.day}" else "d-${row.day}"
                    },
                ) { row ->
                    DayRowItem(
                        row = row,
                        sheet = sheet,
                        settings = settings,
                        monthKey = month,
                        confirmLabel = ui.save,
                        cancelLabel = ui.cancel,
                        onChange = { site, flag, ot -> onDayChange(row.day, site, flag, ot) },
                        onStartFill = { site, fromDay ->
                            fill = FillDragSession(
                                site = site,
                                anchorDay = fromDay,
                                fromDay = fromDay,
                                toDay = fromDay,
                            )
                        },
                        fillHighlighted = row.day in fillRange,
                        fillPreviewSite = if (row.day in fillRange) fill?.site else null,
                        fillModeActive = fill != null,
                        onEditingChange = { editing ->
                            editingDay = if (editing) row.day else editingDay?.takeIf { it != row.day }
                        },
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
            fill?.let { session ->
                FillArrowOverlay(
                    session = session,
                    rows = rows,
                    listState = listState,
                    edgePx = edgePx,
                    scrollStep = scrollStep,
                    onSessionChange = { next -> fill = next },
                    onScrollBy = { delta -> scope.launch { listState.scrollBy(delta) } },
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(2f),
                )
            }
            if (exporting) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

private enum class FillHandleKind { Top, Bottom, Anchor }

/**
 * ↑ ở đỉnh / ↓ ở đáy vùng chọn (bản trước).
 * Một ô: pad ↕ kéo từ ngày neo; nhiều ô: mỗi mũi tên chỉnh một đầu.
 */
@Composable
private fun FillArrowOverlay(
    session: FillDragSession,
    rows: List<DayRow>,
    listState: LazyListState,
    edgePx: Float,
    scrollStep: Float,
    onSessionChange: (FillDragSession) -> Unit,
    onScrollBy: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val padPx = with(density) { 48.dp.toPx() }
    val hitSlop = with(density) { 28.dp.toPx() }
    val siteCenterX = with(density) { (8 + 28 + 6 + 36 + 6 + 90).dp.toPx() }
    val siteLeft = with(density) { (8 + 28 + 6 + 36 + 6).dp.toPx() }
    val lo = session.lo
    val hi = session.hi
    val single = lo == hi
    val topInfo = dayItemInfo(listState, rows, lo)
    val bottomInfo = dayItemInfo(listState, rows, hi)
    val topHandleY = topInfo?.first
    val bottomHandleY = bottomInfo?.second
    val anchorHandleY = topInfo?.let { (it.first + it.second) / 2f }
    val latestSession = rememberUpdatedState(session)
    val latestChange = rememberUpdatedState(onSessionChange)

    fun nearHandle(downY: Float, downX: Float, handleY: Float?): Boolean {
        if (handleY == null) return false
        return abs(downY - handleY) <= hitSlop + padPx / 2f &&
            abs(downX - siteCenterX) <= hitSlop + padPx / 2f
    }

    Box(
        modifier = modifier.pointerInput(session.anchorDay, session.site) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val cur = latestSession.value
                val curLo = cur.lo
                val curHi = cur.hi
                val curSingle = curLo == curHi
                val curTopY = dayItemInfo(listState, rows, curLo)?.first
                val curBottomY = dayItemInfo(listState, rows, curHi)?.second
                val curAnchorY = dayItemInfo(listState, rows, curLo)
                    ?.let { (it.first + it.second) / 2f }

                val nearTop = nearHandle(down.position.y, down.position.x, curTopY)
                val nearBot = nearHandle(down.position.y, down.position.x, curBottomY)
                val kind = when {
                    curSingle && nearHandle(down.position.y, down.position.x, curAnchorY) ->
                        FillHandleKind.Anchor
                    !curSingle && nearTop && nearBot -> {
                        val dTop = abs(down.position.y - (curTopY ?: 0f))
                        val dBot = abs(down.position.y - (curBottomY ?: 0f))
                        if (dTop <= dBot) FillHandleKind.Top else FillHandleKind.Bottom
                    }
                    !curSingle && nearTop -> FillHandleKind.Top
                    !curSingle && nearBot -> FillHandleKind.Bottom
                    else -> null
                }
                if (kind == null) {
                    do {
                        val ev = awaitPointerEvent()
                    } while (ev.changes.any { it.pressed })
                    return@awaitEachGesture
                }
                down.consume()

                val startLo = curLo
                val startHi = curHi

                fun applyDay(day: Int) {
                    val base = latestSession.value
                    val next = when (kind) {
                        FillHandleKind.Anchor -> base.stretchFromAnchor(day)
                        FillHandleKind.Top ->
                            base.copy(fromDay = day.coerceAtMost(startHi), toDay = startHi)
                        FillHandleKind.Bottom ->
                            base.copy(fromDay = startLo, toDay = day.coerceAtLeast(startLo))
                    }
                    latestChange.value(next)
                }

                dayAtListY(listState, rows, down.position.y)?.let(::applyDay)
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull() ?: break
                    if (change.positionChange() != androidx.compose.ui.geometry.Offset.Zero) {
                        change.consume()
                    }
                    val y = change.position.y
                    val viewportEnd = listState.layoutInfo.viewportEndOffset.toFloat()
                    if (y < edgePx) onScrollBy(-scrollStep)
                    if (y > viewportEnd - edgePx) onScrollBy(scrollStep)
                    dayAtListY(listState, rows, y)?.let(::applyDay)
                    if (!change.pressed) break
                }
            }
        },
    ) {
        if (topInfo != null && bottomInfo != null) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(siteLeft.roundToInt(), topInfo.first.roundToInt()) }
                    .fillMaxWidth()
                    .padding(end = 140.dp)
                    .height(
                        with(density) {
                            (bottomInfo.second - topInfo.first).coerceAtLeast(1f).toDp()
                        },
                    )
                    .border(2.dp, LocalUiTheme.current.accent, RoundedCornerShape(6.dp)),
            )
        }
        if (single) {
            if (anchorHandleY != null) {
                FillHandlePad(
                    x = siteCenterX,
                    y = anchorHandleY,
                    sizePx = padPx,
                    upAndDown = true,
                )
            }
        } else {
            if (topHandleY != null) {
                FillHandlePad(
                    x = siteCenterX,
                    y = topHandleY,
                    sizePx = padPx,
                    upAndDown = false,
                    up = true,
                )
            }
            if (bottomHandleY != null) {
                FillHandlePad(
                    x = siteCenterX,
                    y = bottomHandleY,
                    sizePx = padPx,
                    upAndDown = false,
                    up = false,
                )
            }
        }
    }
}

@Composable
private fun FillHandlePad(
    x: Float,
    y: Float,
    sizePx: Float,
    upAndDown: Boolean,
    up: Boolean = true,
) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (x - sizePx / 2f).roundToInt(),
                    (y - sizePx / 2f).roundToInt(),
                )
            }
            .size(with(density) { sizePx.toDp() })
            .clip(CircleShape)
            .background(LocalUiTheme.current.accent)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val scrollIcons = rememberThemeIcons()
        if (upAndDown) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    scrollIcons.scrollUp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Icon(
                    scrollIcons.scrollDown,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            Icon(
                imageVector = if (up) scrollIcons.scrollUp else scrollIcons.scrollDown,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

private fun dayItemInfo(
    listState: LazyListState,
    rows: List<DayRow>,
    day: Int,
): Pair<Float, Float>? {
    val index = rows.indexOfFirst { it.day == day }
    if (index < 0) return null
    val item = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return null
    return item.offset.toFloat() to (item.offset + item.size).toFloat()
}

private fun dayAtListY(
    listState: LazyListState,
    rows: List<DayRow>,
    y: Float,
): Int? {
    val item = listState.layoutInfo.visibleItemsInfo.firstOrNull { visible ->
        y >= visible.offset && y < visible.offset + visible.size
    } ?: return null
    if (item.index !in rows.indices) return null
    return rows[item.index].day
}

private enum class HeaderMode { Cover, Book, Tabletop }

@Composable
private fun ReportHeader(
    appName: String,
    title: String,
    yearMonth: String,
    employeeName: String,
    employeeKana: String,
    namePrefix: String,
    saveLabel: String,
    newMonthLabel: String,
    shareLabel: String,
    settingsLabel: String,
    mode: HeaderMode,
    onSave: () -> Unit,
    onCreateMonth: () -> Unit,
    onShare: () -> Unit,
    onSettings: () -> Unit,
) {
    val theme = LocalUiTheme.current
    // Cover density always wins over theme airiness — prior Fold cover empty-header fix.
    val cover = mode == HeaderMode.Cover
    val dense = cover || mode == HeaderMode.Tabletop
    val vPad = when {
        cover -> 4.dp
        mode == HeaderMode.Tabletop -> 4.dp
        theme.layout.airy -> 10.dp
        theme.layout.austere -> 4.dp
        else -> 8.dp
    }
    // Never use displaySmall lineHeight on cover — left empty band on Fold outer.
    val titleSize = when {
        cover -> 20.sp
        mode == HeaderMode.Tabletop -> 20.sp
        theme.layout.header == HeaderChrome.IosLargeTitle -> 28.sp
        theme.layout.header == HeaderChrome.OneUiHeroCard -> 26.sp
        else -> 24.sp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .themeHeaderBar()
            .padding(horizontal = if (theme.layout.austere) 8.dp else 12.dp, vertical = vPad),
    ) {
        when (theme.layout.header) {
            HeaderChrome.IosLargeTitle -> {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        appName,
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.muted,
                    )
                    if (mode != HeaderMode.Book) {
                        ActionRow(
                            saveLabel, newMonthLabel, shareLabel, settingsLabel,
                            stacked = false, compact = cover || dense,
                            iconCluster = true,
                            onSave = onSave, onCreateMonth = onCreateMonth,
                            onShare = onShare, onSettings = onSettings,
                        )
                    }
                }
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.ink,
                    fontSize = if (cover) 20.sp else titleSize,
                    lineHeight = if (cover) 24.sp else (titleSize.value + 2).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = if (cover) 2.dp else 6.dp),
                )
                if (!cover) {
                    Text(yearMonth, color = theme.muted, fontSize = 13.sp, lineHeight = 16.sp)
                }
                if (mode != HeaderMode.Book) {
                    Spacer(Modifier.height(if (cover) 4.dp else 8.dp))
                    EmployeeCard(namePrefix, employeeName, employeeKana, dense, glass = true)
                }
            }

            HeaderChrome.OneUiHeroCard -> {
                Text(appName, color = theme.accent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.ink,
                    fontSize = if (cover) 20.sp else titleSize,
                    lineHeight = if (cover) 24.sp else (titleSize.value + 2).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!cover) {
                    Text(yearMonth, color = theme.muted, fontSize = 13.sp)
                }
                if (mode != HeaderMode.Book) {
                    Spacer(Modifier.height(6.dp))
                    ActionRow(
                        saveLabel, newMonthLabel, shareLabel, settingsLabel,
                        stacked = false, compact = cover,
                        pillRow = true,
                        onSave = onSave, onCreateMonth = onCreateMonth,
                        onShare = onShare, onSettings = onSettings,
                    )
                    Spacer(Modifier.height(6.dp))
                    EmployeeCard(namePrefix, employeeName, employeeKana, dense)
                }
            }

            HeaderChrome.HarmonyToolbar -> {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        title,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        color = theme.ink,
                        fontSize = if (cover) 18.sp else 22.sp,
                        lineHeight = if (cover) 22.sp else 26.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!cover) {
                    Text(
                        "$appName · $yearMonth",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = theme.muted,
                        fontSize = 12.sp,
                    )
                }
                if (mode != HeaderMode.Book) {
                    Spacer(Modifier.height(4.dp))
                    ActionRow(
                        saveLabel, newMonthLabel, shareLabel, settingsLabel,
                        stacked = false, compact = cover,
                        squareTiles = true,
                        onSave = onSave, onCreateMonth = onCreateMonth,
                        onShare = onShare, onSettings = onSettings,
                    )
                    Spacer(Modifier.height(4.dp))
                    EmployeeCard(namePrefix, employeeName, employeeKana, dense)
                }
            }

            HeaderChrome.MinimalLine -> {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            title,
                            color = theme.ink,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (cover) 18.sp else 20.sp,
                            lineHeight = if (cover) 22.sp else 24.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!cover) {
                            Text("$yearMonth  ·  $employeeName", color = theme.muted, fontSize = 11.sp)
                        } else {
                            Text(employeeName, color = theme.muted, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    if (mode != HeaderMode.Book) {
                        ActionRow(
                            saveLabel, newMonthLabel, shareLabel, settingsLabel,
                            stacked = false, compact = true,
                            textOnly = true,
                            onSave = onSave, onCreateMonth = onCreateMonth,
                            onShare = onShare, onSettings = onSettings,
                        )
                    }
                }
            }

            HeaderChrome.SheetStack -> {
                // Classic / Default / Sheet stack — keep original ChamCong arrangement.
                val classic = theme.style == AppUiStyle.DEFAULT
                Text(
                    appName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (classic) AccentGreen else theme.accent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = if (cover) 0.dp else 4.dp),
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            color = SheetInk,
                            fontSize = if (cover) 20.sp else titleSize,
                            lineHeight = if (cover) 24.sp else (titleSize.value + 4).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!cover) {
                            Text(
                                yearMonth,
                                style = MaterialTheme.typography.titleMedium,
                                color = SheetMuted,
                                fontSize = if (mode == HeaderMode.Tabletop) 13.sp else 15.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                    if (mode != HeaderMode.Book) {
                        Spacer(Modifier.width(4.dp))
                        ActionRow(
                            saveLabel, newMonthLabel, shareLabel, settingsLabel,
                            stacked = false, compact = cover,
                            classicDefault = classic,
                            onSave = onSave, onCreateMonth = onCreateMonth,
                            onShare = onShare, onSettings = onSettings,
                        )
                    }
                }
                if (mode != HeaderMode.Book) {
                    Spacer(Modifier.height(if (cover) 4.dp else if (mode == HeaderMode.Tabletop) 4.dp else 8.dp))
                    EmployeeCard(namePrefix, employeeName, employeeKana, dense)
                }
            }
        }
    }
}

@Composable
private fun EmployeeCard(
    namePrefix: String,
    employeeName: String,
    employeeKana: String,
    dense: Boolean,
    glass: Boolean = false,
) {
    val theme = LocalUiTheme.current
    val shape = when (theme.layout.header) {
        HeaderChrome.MinimalLine -> RoundedCornerShape(0.dp)
        HeaderChrome.HarmonyToolbar -> RoundedCornerShape(4.dp)
        HeaderChrome.IosLargeTitle -> RoundedCornerShape(12.dp)
        HeaderChrome.OneUiHeroCard -> theme.cardShape
        else -> RoundedCornerShape(10.dp)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (glass || theme.layout.glass) {
                    Modifier.liquidGlass(
                        shape = shape,
                        base = theme.surface.copy(alpha = 0.5f),
                        elevation = 8.dp,
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .then(
                            if (theme.layout.austere) {
                                Modifier.border(0.5.dp, theme.line, shape)
                            } else {
                                Modifier
                                    .background(theme.header)
                                    .border(1.dp, theme.line, shape)
                            },
                        )
                },
            )
            .padding(horizontal = 12.dp, vertical = if (dense) 6.dp else 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$namePrefix$employeeName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = theme.ink,
                fontSize = if (dense) 14.sp else 16.sp,
            )
            if (employeeKana.isNotBlank()) {
                Text(
                    employeeKana,
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.muted,
                )
            }
        }
    }
}

@Composable
private fun ActionRow(
    saveLabel: String,
    newMonthLabel: String,
    shareLabel: String,
    settingsLabel: String,
    stacked: Boolean,
    compact: Boolean = false,
    iconCluster: Boolean = false,
    pillRow: Boolean = false,
    squareTiles: Boolean = false,
    textOnly: Boolean = false,
    /** Original ChamCong action chrome (Default theme). */
    classicDefault: Boolean = false,
    onSave: () -> Unit,
    onCreateMonth: () -> Unit,
    onShare: () -> Unit,
    onSettings: () -> Unit,
) {
    val theme = LocalUiTheme.current
    val icons = rememberThemeIcons()
    val btnMod = if (compact) Modifier.height(36.dp) else Modifier

    when {
        stacked -> {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(onClick = onCreateMonth, modifier = Modifier.fillMaxWidth()) {
                    Icon(icons.addMonth, null, tint = theme.accent, modifier = Modifier.padding(end = 4.dp))
                    Text(newMonthLabel, color = theme.accent, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                    Icon(icons.save, null, tint = theme.accent, modifier = Modifier.padding(end = 6.dp))
                    Text(saveLabel, color = theme.accent, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onShare) {
                        Icon(icons.share, shareLabel, tint = theme.ink)
                    }
                    IconButton(onClick = onSettings) {
                        Icon(icons.settings, settingsLabel, tint = theme.ink)
                    }
                }
            }
        }

        // Liquid Glass: glossy capsules for + / Save / Share / Settings.
        iconCluster -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val glassBtn = Modifier
                    .then(btnMod)
                    .liquidGlassCapsule(
                        shape = RoundedCornerShape(14.dp),
                        tint = Color.White.copy(alpha = 0.42f),
                        elevation = 6.dp,
                    )
                Box(
                    modifier = glassBtn
                        .clickable(onClick = onCreateMonth)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icons.addMonth, newMonthLabel, tint = theme.accent, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = glassBtn
                        .clickable(onClick = onSave)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(saveLabel, color = theme.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Box(
                    modifier = glassBtn
                        .clickable(onClick = onShare)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icons.share, shareLabel, tint = theme.accent, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = glassBtn
                        .clickable(onClick = onSettings)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icons.settings, settingsLabel, tint = theme.accent, modifier = Modifier.size(20.dp))
                }
            }
        }

        // One UI: full-width soft pill buttons under title.
        pillRow -> {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(newMonthLabel, onCreateMonth, false),
                    Triple(saveLabel, onSave, true),
                    Triple(shareLabel, onShare, false),
                    Triple(settingsLabel, onSettings, false),
                ).forEach { (label, action, primary) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compact) 34.dp else 40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (primary) theme.accent else theme.chipIdle)
                            .clickable(onClick = action),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (label == newMonthLabel) "+" else label.take(4),
                            color = if (primary) theme.accentOn else theme.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.sp else 12.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Harmony: square geometric tiles.
        squareTiles -> {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    "+" to onCreateMonth,
                    saveLabel.take(2) to onSave,
                    "↗" to onShare,
                    "⚙" to onSettings,
                ).forEach { (label, action) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compact) 32.dp else 36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(theme.surfaceAlt)
                            .border(1.dp, theme.accent.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                            .clickable(onClick = action),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, color = theme.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Minimal: plain text actions, no icons.
        textOnly -> {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "+",
                    color = theme.ink,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onCreateMonth),
                )
                Text(
                    saveLabel,
                    color = theme.ink,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onSave),
                )
                Text(
                    shareLabel.take(3),
                    color = theme.muted,
                    modifier = Modifier.clickable(onClick = onShare),
                )
                Text(
                    "···",
                    color = theme.muted,
                    modifier = Modifier.clickable(onClick = onSettings),
                )
            }
        }

        else -> {
            val accent = if (classicDefault) AccentGreen else theme.accent
            val saveIcon = if (classicDefault) Icons.Outlined.CheckCircle else icons.save
            val shareIcon = if (classicDefault) Icons.AutoMirrored.Outlined.Send else icons.share
            val settingsIcon = if (classicDefault) Icons.Outlined.Settings else icons.settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 2.dp),
            ) {
                TextButton(
                    onClick = onCreateMonth,
                    modifier = btnMod,
                    contentPadding = if (compact) {
                        PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    } else {
                        ButtonDefaults.TextButtonContentPadding
                    },
                ) {
                    Text(
                        "+ $newMonthLabel",
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        fontSize = if (compact) 12.sp else TextUnit.Unspecified,
                    )
                }
                TextButton(
                    onClick = onSave,
                    modifier = btnMod,
                    contentPadding = if (compact) {
                        PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    } else {
                        ButtonDefaults.TextButtonContentPadding
                    },
                ) {
                    Icon(
                        saveIcon,
                        null,
                        tint = accent,
                        modifier = Modifier.padding(end = if (compact) 2.dp else 4.dp).then(
                            if (compact) Modifier.height(16.dp) else Modifier,
                        ),
                    )
                    Text(
                        saveLabel,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else TextUnit.Unspecified,
                    )
                }
                IconButton(onClick = onShare, modifier = btnMod) {
                    Icon(shareIcon, shareLabel, tint = if (classicDefault) SheetInk else theme.ink)
                }
                IconButton(onClick = onSettings, modifier = btnMod) {
                    Icon(settingsIcon, settingsLabel, tint = if (classicDefault) SheetInk else theme.ink)
                }
            }
        }
    }
}

@Composable
private fun TableHeader(
    sheet: SheetLabels,
    flagColumn: String,
    showFlag: Boolean,
    showOt: Boolean,
) {
    val theme = LocalUiTheme.current
    // Card-list themes don't use a spreadsheet header — avoid looking like Sheet grid.
    when (theme.layout.dayRow) {
        DayRowChrome.InsetGrouped, DayRowChrome.SoftBlocks -> {
            Text(
                text = "${sheet.colDay} · ${sheet.colSite}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = theme.muted,
                fontWeight = FontWeight.SemiBold,
            )
            return
        }
        DayRowChrome.HairlineRows -> {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .border(0.5.dp, theme.line),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(sheet.colDay, Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = theme.ink)
                Text(sheet.colWeekday, Modifier.width(28.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = theme.muted)
                Text(sheet.colSite, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = theme.ink)
                if (showOt) Text(sheet.colOt, Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = theme.ink)
                if (showFlag) Text(flagColumn, Modifier.width(56.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = theme.ink)
            }
            return
        }
        DayRowChrome.GeometricCells -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .border(1.dp, theme.accent.copy(alpha = 0.35f))
                    .background(theme.header)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                HeaderCell(sheet.colDay, 28.dp, theme)
                HeaderCell(sheet.colWeekday, 36.dp, theme)
                Text(sheet.colSite, Modifier.weight(1f).padding(horizontal = 4.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = theme.ink)
                if (showOt) HeaderCell(sheet.colOt, 54.dp, theme)
                if (showFlag) HeaderCell(flagColumn, 72.dp, theme)
            }
            return
        }
        DayRowChrome.SheetGrid -> Unit
    }
    // Classic spreadsheet header (Default / Sheet).
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
            .background(theme.header)
            .border(0.5.dp, SheetLine)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(sheet.colDay, Modifier.width(28.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(sheet.colWeekday, Modifier.width(36.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(sheet.colSite, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        if (showOt) {
            Text(sheet.colOt, Modifier.width(54.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        if (showFlag) {
            Text(flagColumn, Modifier.width(72.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
    HorizontalDivider(color = SheetLine, thickness = 1.dp, modifier = Modifier.padding(horizontal = 10.dp))
}

@Composable
private fun HeaderCell(text: String, width: androidx.compose.ui.unit.Dp, theme: app.chamcong.ui.theme.UiThemeTokens) {
    Text(
        text,
        modifier = Modifier
            .width(width)
            .border(0.5.dp, theme.line)
            .padding(vertical = 2.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = theme.ink,
    )
}

package app.chamcong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chamcong.data.MonthKey
import app.chamcong.data.SheetLabels
import app.chamcong.ui.theme.AccentRed
import app.chamcong.ui.theme.DayRowChrome
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.liquidGlassCapsule
import app.chamcong.ui.theme.SheetInk
import app.chamcong.ui.theme.SheetLine
import app.chamcong.ui.theme.rememberThemeIcons

@Composable
fun MonthTabs(
    months: List<MonthKey>,
    selected: MonthKey,
    sheet: SheetLabels,
    onSelect: (MonthKey) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    prevLabel: String = "Prev",
    nextLabel: String = "Next",
    deleteLabel: String = "Delete",
    deleteTitle: String = "Delete?",
    deleteBody: String = "%1\$s",
    deleteConfirm: String = "Delete",
    cancelLabel: String = "Cancel",
    onDeleteMonth: ((MonthKey) -> Unit)? = null,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var pendingDelete by remember { mutableStateOf<MonthKey?>(null) }
    val canDelete = onDeleteMonth != null
    val ordered = remember(months) { months.distinct().sorted() }
    val highlight = if (ordered.contains(selected)) selected else ordered.lastOrNull()
    val listState = rememberLazyListState()
    val chipPadV = if (compact) 2.dp else 4.dp
    val chipPadH = if (compact) 8.dp else 10.dp
    val theme = LocalUiTheme.current
    val icons = rememberThemeIcons()

    // Cuộn tới tab đang chọn — không animate mạnh để tránh nháy khi xóa
    LaunchedEffect(highlight, ordered) {
        val idx = ordered.indexOf(highlight)
        if (idx >= 0) {
            listState.scrollToItem(idx)
        }
    }

    Row(
        modifier = modifier
            .padding(horizontal = 4.dp)
            .then(if (compact) Modifier.height(36.dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (compact) {
            Icon(
                imageVector = icons.prev,
                contentDescription = prevLabel,
                tint = SheetInk,
                modifier = Modifier
                    .size(32.dp)
                    .clickable(onClick = onPrev)
                    .padding(4.dp),
            )
        } else {
            IconButton(onClick = onPrev) {
                Icon(
                    imageVector = icons.prev,
                    contentDescription = prevLabel,
                    tint = SheetInk,
                )
            }
        }
        LazyRow(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(
                items = ordered,
                key = { m -> "${m.year}-${m.month}" },
            ) { month ->
                val active = month == highlight
                // Tab chrome follows day-row contract (same family of interaction).
                val tabShape = when (theme.layout.dayRow) {
                    DayRowChrome.InsetGrouped -> RoundedCornerShape(percent = 50)
                    DayRowChrome.SoftBlocks -> RoundedCornerShape(18.dp)
                    DayRowChrome.GeometricCells -> RoundedCornerShape(4.dp)
                    DayRowChrome.HairlineRows -> RoundedCornerShape(0.dp)
                    DayRowChrome.SheetGrid -> RoundedCornerShape(if (compact) 10.dp else 12.dp)
                }
                val tabBg = when {
                    theme.layout.dayRow == DayRowChrome.HairlineRows && active -> Color.Transparent
                    active -> theme.chipActive
                    else -> theme.chipIdle
                }
                val tabFg = when {
                    theme.layout.dayRow == DayRowChrome.HairlineRows && active -> theme.ink
                    active -> theme.accentOn
                    else -> theme.ink
                }
                Row(
                    modifier = Modifier
                        .then(
                            if (theme.layout.dayRow == DayRowChrome.InsetGrouped) {
                                Modifier.liquidGlassCapsule(
                                    shape = tabShape,
                                    tint = if (active) {
                                        theme.accent.copy(alpha = 0.55f)
                                    } else {
                                        Color.White.copy(alpha = 0.4f)
                                    },
                                    elevation = if (active) 8.dp else 3.dp,
                                )
                            } else {
                                Modifier
                                    .clip(tabShape)
                                    .background(tabBg)
                                    .border(
                                        width = when {
                                            theme.layout.dayRow == DayRowChrome.HairlineRows && active -> 0.dp
                                            active && theme.layout.dayRow != DayRowChrome.HairlineRows -> 0.dp
                                            else -> 1.dp
                                        },
                                        color = if (theme.layout.dayRow == DayRowChrome.HairlineRows && active) {
                                            theme.ink
                                        } else {
                                            SheetLine
                                        },
                                        shape = tabShape,
                                    )
                                    .then(
                                        if (theme.layout.dayRow == DayRowChrome.HairlineRows && active) {
                                            Modifier.border(width = 0.dp, color = Color.Transparent)
                                                .padding(bottom = 2.dp)
                                                .border(width = 1.5.dp, color = theme.ink)
                                        } else {
                                            Modifier
                                        },
                                    )
                            },
                        )
                        .padding(
                            start = chipPadH,
                            end = if (canDelete && active) 2.dp else chipPadH,
                            top = chipPadV,
                            bottom = chipPadV,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val glassTab = theme.layout.dayRow == DayRowChrome.InsetGrouped
                    val fg = when {
                        glassTab && active -> Color.White
                        glassTab -> theme.ink
                        else -> tabFg
                    }
                    Text(
                        text = sheet.tabLabel(month),
                        modifier = Modifier
                            .clickable { onSelect(month) }
                            .padding(vertical = if (compact) 0.dp else 4.dp, horizontal = 2.dp),
                        color = fg,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    )
                    if (canDelete && active) {
                        Icon(
                            imageVector = icons.close,
                            contentDescription = deleteLabel,
                            tint = fg.copy(alpha = 0.95f),
                            modifier = Modifier
                                .size(if (compact) 18.dp else 22.dp)
                                .clickable { pendingDelete = month }
                                .padding(2.dp),
                        )
                    }
                }
            }
        }
        if (compact) {
            Icon(
                imageVector = icons.next,
                contentDescription = nextLabel,
                tint = SheetInk,
                modifier = Modifier
                    .size(32.dp)
                    .clickable(onClick = onNext)
                    .padding(4.dp),
            )
        } else {
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = icons.next,
                    contentDescription = nextLabel,
                    tint = SheetInk,
                )
            }
        }
    }

    val toDelete = pendingDelete
    if (toDelete != null && onDeleteMonth != null) {
        DeleteMonthDialog(
            month = toDelete,
            sheet = sheet,
            title = deleteTitle,
            body = deleteBody,
            confirm = deleteConfirm,
            cancel = cancelLabel,
            onConfirm = {
                val target = toDelete
                pendingDelete = null
                onDeleteMonth(target)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

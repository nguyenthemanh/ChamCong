from pathlib import Path

path = Path(r"C:\Users\Dell\Projects\ChamCong\app\src\main\java\app\chamcong\ui\MonthReportScreen.kt")
text = path.read_text(encoding="utf-8")
start = text.index("        if (fill != null) {\n            Surface(")
end = text.index("private enum class HeaderMode")
new_mid = r'''        if (fill != null) {
            Surface(
                color = AccentGreen.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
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
                            color = AccentGreen,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                userScrollEnabled = fill == null,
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
                            fill = FillDragSession(site = site, fromDay = fromDay, toDay = fromDay)
                        },
                        fillHighlighted = row.day in fillRange,
                        fillModeActive = fill != null,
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
                    onExtendTo = { day -> fill = session.copy(toDay = day) },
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

@Composable
private fun FillArrowOverlay(
    session: FillDragSession,
    rows: List<DayRow>,
    listState: LazyListState,
    edgePx: Float,
    scrollStep: Float,
    onExtendTo: (Int) -> Unit,
    onScrollBy: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val handlePx = with(density) { 44.dp.toPx() }
    val siteCenterX = with(density) { 120.dp.toPx() }
    val range = daysInFillRange(session.fromDay, session.toDay)
    val lo = range.first()
    val hi = range.last()
    val topInfo = dayItemInfo(listState, rows, lo)
    val bottomInfo = dayItemInfo(listState, rows, hi)

    Box(modifier = modifier) {
        if (topInfo != null && bottomInfo != null) {
            val top = topInfo.first
            val bottom = bottomInfo.second
            Box(
                modifier = Modifier
                    .offset { IntOffset(with(density) { 70.dp.roundToPx() }, top.roundToInt()) }
                    .width(200.dp)
                    .height(with(density) { (bottom - top).coerceAtLeast(1f).toDp() })
                    .border(2.dp, AccentGreen.copy(alpha = 0.85f), RoundedCornerShape(6.dp)),
            )
        }
        if (topInfo != null) {
            FillArrowHandle(
                up = true,
                x = siteCenterX,
                y = topInfo.first - handlePx / 2f,
                sizePx = handlePx,
                onDragY = { absY, viewportH ->
                    if (absY < edgePx) onScrollBy(-scrollStep)
                    if (absY > viewportH - edgePx) onScrollBy(scrollStep)
                    dayAtListY(listState, rows, absY)?.let(onExtendTo)
                },
            )
        }
        if (bottomInfo != null) {
            FillArrowHandle(
                up = false,
                x = siteCenterX,
                y = bottomInfo.second - handlePx / 2f,
                sizePx = handlePx,
                onDragY = { absY, viewportH ->
                    if (absY < edgePx) onScrollBy(-scrollStep)
                    if (absY > viewportH - edgePx) onScrollBy(scrollStep)
                    dayAtListY(listState, rows, absY)?.let(onExtendTo)
                },
            )
        }
        val midDay = range[range.size / 2]
        dayItemInfo(listState, rows, midDay)?.let { (top, bottom) ->
            FillArrowPad(
                x = siteCenterX,
                y = (top + bottom) / 2f - handlePx / 2f,
                sizePx = handlePx,
                onDragY = { absY, viewportH ->
                    if (absY < edgePx) onScrollBy(-scrollStep)
                    if (absY > viewportH - edgePx) onScrollBy(scrollStep)
                    dayAtListY(listState, rows, absY)?.let(onExtendTo)
                },
            )
        }
    }
}

@Composable
private fun FillArrowHandle(
    up: Boolean,
    x: Float,
    y: Float,
    sizePx: Float,
    onDragY: (absY: Float, viewportH: Float) -> Unit,
) {
    var dragY by remember(up) { mutableFloatStateOf(y) }
    LaunchedEffect(y) { dragY = y }
    Box(
        modifier = Modifier
            .offset { IntOffset((x - sizePx / 2f).roundToInt(), dragY.roundToInt()) }
            .size(with(LocalDensity.current) { sizePx.toDp() })
            .clip(CircleShape)
            .background(AccentGreen)
            .border(2.dp, Color.White, CircleShape)
            .pointerInput(up) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    dragY += dragAmount.y
                    onDragY(dragY + sizePx / 2f, size.height.toFloat())
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (up) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun FillArrowPad(
    x: Float,
    y: Float,
    sizePx: Float,
    onDragY: (absY: Float, viewportH: Float) -> Unit,
) {
    var dragY by remember { mutableFloatStateOf(y) }
    LaunchedEffect(y) { dragY = y }
    val pad = sizePx * 1.15f
    Box(
        modifier = Modifier
            .offset { IntOffset((x - pad / 2f).roundToInt(), dragY.roundToInt()) }
            .size(with(LocalDensity.current) { pad.toDp() })
            .clip(CircleShape)
            .background(AccentGreen.copy(alpha = 0.92f))
            .border(2.dp, Color.White, CircleShape)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    dragY += dragAmount.y
                    onDragY(dragY + pad / 2f, size.height.toFloat())
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.KeyboardArrowUp, null, tint = Color.White, modifier = Modifier.size(18.dp))
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = Color.White, modifier = Modifier.size(18.dp))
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

'''
path.write_text(text[:start] + new_mid + text[end:], encoding="utf-8")
print("patched", start, end)

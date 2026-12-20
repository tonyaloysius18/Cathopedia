package com.ynotlabs.cathopedia.ui.screens.common

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.datetime.LocalDate
import kotlin.math.abs

private val ItemHeight = 42.dp
private const val VisibleItems = 5

/** "05/09/1994": the app's numeric date format (day first). */
fun LocalDate.toDdMmYyyy(): String =
    "${day.toString().padStart(2, '0')}/${(month.ordinal + 1).toString().padStart(2, '0')}/$year"

private fun isLeap(y: Int) = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0
private fun daysIn(month: Int, year: Int) = when (month) {
    2 -> if (isLeap(year)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

/**
 * An iPhone-style date dialog: three scrolling wheels, Day · Month · Year, that snap to the
 * centre row. With [showYear] false only day and month are shown (a leap year is used, so
 * 29 February can be picked). Dates after [maxDate] are pulled back to it.
 */
@Composable
fun WheelDateDialog(
    initial: LocalDate,
    minYear: Int,
    maxDate: LocalDate,
    monthName: (Int) -> String,
    title: String?,
    confirmLabel: String,
    cancelLabel: String,
    showYear: Boolean = true,
    headline: (LocalDate) -> String = { it.toDdMmYyyy() },
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
) {
    var day by remember { mutableIntStateOf(initial.day) }
    var month by remember { mutableIntStateOf(initial.month.ordinal + 1) }
    var year by remember { mutableIntStateOf(if (showYear) initial.year else 2024) }

    val maxDay = daysIn(month, year)
    if (day > maxDay) day = maxDay
    if (showYear && LocalDate(year, month, day) > maxDate) {
        year = maxDate.year; month = maxDate.month.ordinal + 1; day = maxDate.day
    }
    val selected = LocalDate(year, month, day)

    WheelDialog(title, headline(selected), confirmLabel, cancelLabel, onDismiss, onConfirm = { onConfirm(selected) }) {
        WheelColumn(
            count = maxDay,
            selectedIndex = day - 1,
            label = { (it + 1).toString().padStart(2, '0') },
            onSelect = { day = it + 1 },
            modifier = Modifier.weight(0.8f),
        )
        WheelColumn(
            count = 12,
            selectedIndex = month - 1,
            label = { monthName(it + 1) },
            onSelect = { month = it + 1 },
            modifier = Modifier.weight(1.6f),
        )
        if (showYear) {
            WheelColumn(
                count = maxDate.year - minYear + 1,
                selectedIndex = year - minYear,
                label = { (minYear + it).toString() },
                onSelect = { year = minYear + it },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** The same dialog for a time of day: Hours · Minutes, on a 24-hour clock. */
@Composable
fun WheelTimeDialog(
    hour: Int,
    minute: Int,
    title: String?,
    confirmLabel: String,
    cancelLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    var h by remember { mutableIntStateOf(hour) }
    var m by remember { mutableIntStateOf(minute) }
    WheelDialog(title, "${twoDigits(h)}:${twoDigits(m)}", confirmLabel, cancelLabel, onDismiss, onConfirm = { onConfirm(h, m) }) {
        WheelColumn(count = 24, selectedIndex = h, label = ::twoDigits, onSelect = { h = it }, modifier = Modifier.weight(1f))
        WheelColumn(count = 60, selectedIndex = m, label = ::twoDigits, onSelect = { m = it }, modifier = Modifier.weight(1f))
    }
}

private fun twoDigits(n: Int) = n.toString().padStart(2, '0')

/** The dialog around the wheels: title, the chosen value, the wheels, and the buttons. */
@Composable
private fun WheelDialog(
    title: String?,
    headline: String,
    confirmLabel: String,
    cancelLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    wheels: @Composable RowScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(Modifier.padding(top = 22.dp, bottom = 8.dp)) {
                if (title != null) {
                    Text(
                        title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    headline,
                    fontFamily = FontFamily.Serif,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
                Spacer(Modifier.height(16.dp))

                Box(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(ItemHeight * VisibleItems),
                    contentAlignment = Alignment.Center,
                ) {
                    // The selection band behind the centre row.
                    Box(
                        Modifier.fillMaxWidth().height(ItemHeight)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        wheels()
                    }
                    // Soft fades at the top and bottom, as on iOS.
                    val bg = MaterialTheme.colorScheme.surfaceContainerHigh
                    Column(Modifier.fillMaxWidth().height(ItemHeight * VisibleItems)) {
                        Box(Modifier.fillMaxWidth().height(ItemHeight * 1.6f).background(Brush.verticalGradient(listOf(bg, bg.copy(alpha = 0f)))))
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.fillMaxWidth().height(ItemHeight * 1.6f).background(Brush.verticalGradient(listOf(bg.copy(alpha = 0f), bg))))
                    }
                }

                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text(cancelLabel) }
                    TextButton(onClick = onConfirm) { Text(confirmLabel, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
private fun WheelColumn(
    count: Int,
    selectedIndex: Int,
    label: (Int) -> String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex.coerceIn(0, count - 1))
    val haptics = LocalHapticFeedback.current
    val currentOnSelect by rememberUpdatedState(onSelect)
    val centre by remember { derivedStateOf { state.centreIndex() } }

    // Report the centre row as it settles, with a light tick for each row passed.
    LaunchedEffect(state) {
        snapshotFlow { state.centreIndex() }.distinctUntilChanged().drop(1).collect {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }.distinctUntilChanged().collect { scrolling ->
            if (!scrolling) state.centreIndex()?.let { currentOnSelect(it.coerceIn(0, count - 1)) }
        }
    }
    // When the value is changed from outside (31 → 30 on a shorter month), move the wheel to it.
    LaunchedEffect(selectedIndex, count) {
        if (!state.isScrollInProgress && state.centreIndex() != selectedIndex) {
            state.animateScrollToItem(selectedIndex.coerceIn(0, count - 1))
        }
    }

    LazyColumn(
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Center),
        contentPadding = PaddingValues(vertical = ItemHeight * (VisibleItems / 2)),
        modifier = modifier.height(ItemHeight * VisibleItems),
    ) {
        items(count) { i ->
            val isCentre = i == centre
            Box(
                Modifier.fillMaxWidth().height(ItemHeight).graphicsLayer {
                    val info = state.layoutInfo
                    val item = info.visibleItemsInfo.firstOrNull { it.index == i }
                    val dist = if (item == null) 2f else {
                        val vpCentre = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                        abs(item.offset + item.size / 2f - vpCentre) / item.size
                    }
                    val k = (dist / 2.5f).coerceIn(0f, 1f)
                    alpha = 1f - 0.75f * k
                    scaleX = 1f - 0.12f * k
                    scaleY = 1f - 0.12f * k
                    rotationX = (if (item != null && item.offset + item.size / 2f < (info.viewportStartOffset + info.viewportEndOffset) / 2f) 1 else -1) * 28f * k
                },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label(i),
                    fontSize = 20.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    fontWeight = if (isCentre) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isCentre) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun LazyListState.centreIndex(): Int? {
    val info = layoutInfo
    val vpCentre = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - vpCentre) }?.index
}

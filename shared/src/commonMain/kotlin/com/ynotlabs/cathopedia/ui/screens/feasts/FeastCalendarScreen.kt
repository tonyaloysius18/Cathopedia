package com.ynotlabs.cathopedia.ui.screens.feasts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.resources.painterResource
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.ui.Portraits
import com.ynotlabs.cathopedia.resources.symbol_advent_wreath
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.layout.fillMaxHeight
import com.ynotlabs.cathopedia.ui.theme.imageFade
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.liturgical.FeastCalendar
import com.ynotlabs.cathopedia.liturgical.FeastCalendarEntry
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.liturgical.OrdoProfile
import com.ynotlabs.cathopedia.liturgical.OrdoRank
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.liturgical_feasts_icon
import com.ynotlabs.cathopedia.resources.explore_feasts
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.themedPainter

/**
 * The feasts of a whole year, month by month, for every year the Ordo covers (2025–2040).
 * Dates follow the calendar chosen in Celebrate Mass, so they agree with the daily readings.
 */
@Composable
fun FeastCalendarScreen(
    language: String,
    profile: OrdoProfile,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    val t = LocalScreenText.current
    val today = remember { LiturgicalCalendar.today() }
    var year by rememberSaveable { mutableStateOf(today.year.coerceIn(FeastCalendar.years)) }
    var withMemorials by rememberSaveable { mutableStateOf(false) }

    // Keep the old year on screen until the new one is ready, so switching never flashes a
    // spinner or collapses the list; years already seen come straight from the cache.
    var entries by remember { mutableStateOf<List<FeastCalendarEntry>?>(null) }
    LaunchedEffect(year, withMemorials, profile, language) {
        entries = FeastCalendar.year(year, profile, language, withMemorials)
    }
    val months = remember(entries) { entries.orEmpty().groupBy { it.date.month.ordinal + 1 } }
    // The upcoming feast always comes from this year, whichever year is on screen.
    var next by remember { mutableStateOf<FeastCalendarEntry?>(null) }
    LaunchedEffect(profile, language) {
        next = FeastCalendar.year(today.year, profile, language, includeMemorials = false).firstOrNull { it.date >= today }
    }

    val listState = rememberLazyListState()
    // Always open at the top; a new year starts at the top too.
    LaunchedEffect(year) { listState.scrollToItem(0) }

    val bg = MaterialTheme.colorScheme.background
    Column(Modifier.fillMaxSize().background(bg)) {
        val side = Modifier.padding(horizontal = 20.dp)
        // Fixed: the header art, the year and the filters stay put; only the feasts below scroll.
        FeastCalendarHero(onBack = onBack, backLabel = s.back)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = side.fillMaxWidth()) {
            YearPicker(year = year, onYear = { year = it })
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterPill(t["screen.feastcal.major"], selected = !withMemorials) { withMemorials = false }
                FilterPill(t["screen.feastcal.memorials"], selected = withMemorials) { withMemorials = true }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                // Only the current year shows the upcoming feast; it folds away smoothly for other
                // years instead of vanishing, so the list does not jump.
                val upcoming = next
                UpcomingFeastSlot(upcoming, visible = year == today.year, isToday = upcoming?.date == today, modifier = side)
            }

            val loaded = entries
            if (loaded == null) {
                item {
                    Box(side.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                items(months.keys.sorted(), key = { "month-$it" }) { month ->
                    Box(side) { MonthCard(
                        monthName = t["screen.saints.month.$month"],
                        entries = months.getValue(month),
                        today = today,
                    ) }
                }
                item {
                    val calendarName = t["screen.mass.calendar.${profile.name.lowercase()}"]
                    Text(
                        t["screen.feastcal.note"].replace("{calendar}", calendarName),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        textAlign = TextAlign.Center,
                        modifier = side.fillMaxWidth().padding(horizontal = 8.dp),
                    )
                }
            }
        }

            // Rows soften as they slide under the fixed filters.
            Box(
                Modifier.fillMaxWidth().height(14.dp).background(Brush.verticalGradient(listOf(bg, bg.copy(alpha = 0f)))),
            )
        }
    }
}

/**
 * The header, after Home's: the Liturgical Feasts artwork in the top-right corner, faded into
 * the background behind the back button and the title.
 */
@Composable
private fun FeastCalendarHero(onBack: () -> Unit, backLabel: String) {
    val t = LocalScreenText.current
    val bg = MaterialTheme.colorScheme.background
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.matchParentSize()) {
            Image(
                painter = themedPainter(Res.drawable.explore_feasts),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.TopEnd,
                modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(0.62f).fillMaxHeight(),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        0f to bg, 0.42f to bg.imageFade(0.96f), 0.70f to bg.imageFade(0.40f), 1f to Color.Transparent,
                    ),
                ),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Transparent, bg.imageFade(0.16f), bg)),
                ),
            )
        }
        Column(Modifier.statusBarsPadding().padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CathopediaBackButton(onClick = onBack, contentDescription = backLabel)
                Spacer(Modifier.width(12.dp))
                Text(
                    t["screen.feastcal.title"],
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                t["screen.feastcal.subtitle"],
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                modifier = Modifier.fillMaxWidth(0.62f).padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun YearPicker(year: Int, onYear: (Int) -> Unit) {
    val gold = MaterialTheme.colorScheme.primary
    Row(verticalAlignment = Alignment.CenterVertically) {
        YearArrow(Icons.AutoMirrored.Filled.KeyboardArrowLeft, enabled = year > FeastCalendar.years.first) { onYear(year - 1) }
        var picking by remember { mutableStateOf(false) }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(min = 140.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClickLabel = LocalScreenText.current["screen.feastcal.pick_year"]) { picking = true }
                .padding(horizontal = 10.dp, vertical = 2.dp),
        ) {
            Text(
                year.toString(),
                color = gold,
                fontFamily = FontFamily.Serif,
                fontSize = 34.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (picking) YearPickerDialog(selected = year, onDismiss = { picking = false }) { onYear(it); picking = false }
        YearArrow(Icons.AutoMirrored.Filled.KeyboardArrowRight, enabled = year < FeastCalendar.years.last) { onYear(year + 1) }
    }
}

/** Every year the Ordo covers, four to a row; the chosen year is filled gold. */
@Composable
private fun YearPickerDialog(selected: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val gold = MaterialTheme.colorScheme.primary
    val thisYear = remember { LiturgicalCalendar.today().year }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(2.dp, gold.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                LocalScreenText.current["screen.feastcal.pick_year"],
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
            )
            Spacer(Modifier.height(14.dp))
            FeastCalendar.years.toList().chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                    row.forEach { y ->
                        val isSelected = y == selected
                        Text(
                            y.toString(),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected || y == thisYear) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .width(64.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) gold else Color.Transparent)
                                .border(if (y == thisYear) 2.dp else 1.dp, if (y == thisYear) gold else CardBorder, RoundedCornerShape(50))
                                .clickable(role = Role.Button) { onPick(y) }
                                .padding(vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YearArrow(icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, onClick: () -> Unit) {
    val gold = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(2.dp, gold.copy(alpha = if (enabled) 0.7f else 0.25f), CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = gold.copy(alpha = if (enabled) 1f else 0.3f), modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val gold = MaterialTheme.colorScheme.primary
    Text(
        label,
        color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(if (selected) 2.dp else 1.dp, if (selected) gold else CardBorder, RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    )
}

@Composable
private fun UpcomingFeastSlot(entry: FeastCalendarEntry?, visible: Boolean, isToday: Boolean, modifier: Modifier) {
    AnimatedVisibility(
        visible = visible && entry != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        if (entry != null) Box(modifier) { NextFeastCard(entry, isToday = isToday) }
    }
}

@Composable
private fun NextFeastCard(entry: FeastCalendarEntry, isToday: Boolean) {
    val t = LocalScreenText.current
    val gold = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(24.dp)
    // The card's own colour, so the painting can fade into it the way the Explore cards do.
    val cardColor = gold.copy(alpha = 0.10f).compositeOver(MaterialTheme.colorScheme.background)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(shape)
            .background(cardColor)
            .border(2.dp, gold.copy(alpha = 0.7f), shape),
    ) {
        Image(
            painter = feastArt(entry.key),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.62f),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to cardColor,
                    0.40f to cardColor,
                    0.58f to cardColor.imageFade(0.82f),
                    0.78f to cardColor.imageFade(0.30f),
                    1f to Color.Transparent,
                ),
            ),
        )
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(56.dp)) {
                Text(t["screen.feastcal.wd.${entry.date.dayOfWeek.ordinal + 1}"], color = gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(entry.date.day.toString(), color = MaterialTheme.colorScheme.onBackground, fontFamily = FontFamily.Serif, fontSize = 28.sp)
                Text(t["screen.saints.month.${entry.date.month.ordinal + 1}"], color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.fillMaxWidth(0.62f)) {
                Text(
                    (if (isToday) t["screen.mass.today"] else t["screen.feastcal.upcoming"]).uppercase(),
                    color = gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Text(entry.name, color = MaterialTheme.colorScheme.onBackground, fontFamily = FontFamily.Serif, fontSize = 19.sp, lineHeight = 24.sp, maxLines = 3)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                    ColorDot(entry.color, size = 10)
                    rankLabel(entry)?.let {
                        Spacer(Modifier.width(6.dp))
                        Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthCard(monthName: String, entries: List<FeastCalendarEntry>, today: kotlinx.datetime.LocalDate) {
    val gold = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(2.dp, CardBorder, RoundedCornerShape(24.dp)),
    ) {
        Text(
            monthName.replaceFirstChar { it.uppercase() },
            color = gold,
            fontFamily = FontFamily.Serif,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(gold.copy(alpha = 0.08f))
                .padding(vertical = 10.dp),
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
        Column(Modifier.padding(vertical = 6.dp)) {
            entries.forEach { FeastRow(it, isToday = it.date == today, isPast = it.date < today) }
        }
    }
}

@Composable
private fun FeastRow(entry: FeastCalendarEntry, isToday: Boolean, isPast: Boolean) {
    val t = LocalScreenText.current
    val gold = MaterialTheme.colorScheme.primary
    val alpha = if (isPast) 0.55f else 1f
    val major = entry.rank >= OrdoRank.FEAST
    val rank = rankLabel(entry)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isToday) gold.copy(alpha = 0.14f) else Color.Transparent)
            .heightIn(min = 44.dp)
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = listOfNotNull(entry.date.toString(), entry.name, rank).joinToString(", ")
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            t["screen.feastcal.wd.${entry.date.dayOfWeek.ordinal + 1}"],
            color = gold.copy(alpha = alpha),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.width(44.dp),
        )
        Text(
            entry.date.day.toString(),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.width(24.dp),
        )
        Spacer(Modifier.width(12.dp))
        ColorDot(entry.color, size = 10, alpha = alpha)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha),
                fontFamily = if (major) FontFamily.Serif else FontFamily.Default,
                fontSize = if (major) 16.sp else 14.sp,
                lineHeight = if (major) 21.sp else 19.sp,
                fontWeight = if (entry.isSolemnity) FontWeight.SemiBold else FontWeight.Normal,
            )
            rank?.let {
                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun rankLabel(entry: FeastCalendarEntry): String? {
    val t = LocalScreenText.current
    return when {
        entry.isSolemnity -> t["screen.mass.rank.solemnity"]
        entry.rank == OrdoRank.FEAST || entry.rank == OrdoRank.FEAST_OF_THE_LORD -> t["screen.mass.rank.feast"]
        entry.rank == OrdoRank.MEMORIAL -> t["screen.mass.rank.memorial"]
        entry.rank == OrdoRank.OPTIONAL_MEMORIAL -> t["screen.mass.rank.optional_memorial"]
        else -> null // Ash Wednesday, Good Friday, Palm Sunday… need no rank.
    }
}

/** The Liturgical Feasts painting of this celebration; the Advent wreath or the feasts medallion otherwise. */
@Composable
private fun feastArt(key: String): Painter {
    val art = FeastCalendar.feastSlug(key)?.let { Portraits.forEntity(ContentType.FEAST, it) }
    return when {
        art != null -> painterResource(art)
        key.startsWith("Advent") -> painterResource(Res.drawable.symbol_advent_wreath)
        else -> themedPainter(Res.drawable.liturgical_feasts_icon)
    }
}

/** The liturgical colour of the day, as the vestment swatches use it. */
@Composable
private fun ColorDot(color: String, size: Int, alpha: Float = 1f) {
    val fill = when (color) {
        "red" -> Color(0xFFA2060B)
        "green" -> Color(0xFF1F7A2E)
        "purple" -> Color(0xFF6A1B74)
        "rose" -> Color(0xFFE15661)
        "gold" -> Color(0xFFD18D1D)
        else -> Color(0xFFF3EEE4)
    }
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(fill.copy(alpha = alpha))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f * alpha), CircleShape),
    )
}

package com.ynotlabs.cathopedia.ui.screens.prayers

import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold

/** Re-schedules notifications; reports whether the phone allows them. */
typealias RefreshReminders = (onResult: (Boolean) -> Unit) -> Unit

/** A reminder's setting as shown on screen, put back to off when the phone refuses notifications. */
class PrayerReminderState(
    private val repository: CathopediaRepository,
    private val reminder: PrayerReminder,
    private val refresh: RefreshReminders,
    /** Tells the reader the new hour, or null once the reminder is off. */
    private val announce: (Int?) -> Unit,
) {
    var hour by mutableStateOf(reminder.hour(repository))
        private set
    var denied by mutableStateOf(false)
        private set

    val defaultHour: Int get() = reminder.defaultHour
    val hours: List<Int> get() = reminder.hours

    fun change(to: Int?) {
        hour = to
        denied = false
        reminder.set(repository, to)
        refresh { granted ->
            if (to != null && !granted) {
                denied = true
                hour = null
                reminder.set(repository, null)
            } else {
                announce(to)
            }
        }
    }

    /** The first time, turns the reminder on; a reader who turned it off before is left in peace. */
    fun turnOnIfUndecided() {
        if (reminder.isUndecided(repository)) change(defaultHour) else update()
    }

    /** After the list of things to be reminded of changed. */
    fun update() {
        if (hour != null) refresh {}
    }
}

@Composable
fun rememberPrayerReminder(repository: CathopediaRepository, reminder: PrayerReminder, refresh: RefreshReminders): PrayerReminderState {
    val toast = LocalToast.current
    val t = LocalScreenText.current
    return remember(repository, reminder, t) {
        PrayerReminderState(repository, reminder, refresh) { hour -> toast.show(t.reminderToast(hour)) }
    }
}

/** "Reminder set for 07:00", or that it was turned off. */
fun ScreenText.reminderToast(hour: Int?): String =
    if (hour == null) this["screen.toast.reminder_off"] else this["screen.toast.reminder_on"].replace("{time}", hourLabel(hour))

private fun hourLabel(hour: Int) = "${hour.toString().padStart(2, '0')}:00"

/** A switch for the daily reminder and, while it is on, the hours to choose from. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerReminderRow(
    state: PrayerReminderState,
    modifier: Modifier = Modifier,
    label: String = LocalScreenText.current["screen.plans.reminder"],
    description: String? = null,
) {
    val t = LocalScreenText.current
    val hour = state.hour
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp)
                .toggleable(value = hour != null, role = Role.Switch) { on ->
                    state.change(if (on) state.defaultHour else null)
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                Text(label, color = ArticleCream, fontSize = 16.sp)
                if (description != null) Text(description, color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Switch(
                checked = hour != null,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(checkedTrackColor = ArticleGold, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
            )
        }
        if (hour != null) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.hours.forEach { choice ->
                    FilterChip(
                        selected = choice == hour,
                        onClick = { state.change(choice) },
                        label = { Text(hourLabel(choice)) },
                        colors = FilterChipDefaults.filterChipColors(
                            labelColor = ArticleCream,
                            selectedContainerColor = ArticleGold,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
        }
        if (state.denied) {
            Text(t["screen.plans.reminder_denied"], color = ArticleGold, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

package com.ynotlabs.cathopedia.ui.screens.settings

import androidx.compose.material3.HorizontalDivider
import com.ynotlabs.cathopedia.ui.screens.prayers.rememberPrayerReminder
import com.ynotlabs.cathopedia.ui.screens.prayers.RefreshReminders
import com.ynotlabs.cathopedia.ui.screens.prayers.PrayerReminderRow
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.data.CathopediaRepository
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import com.ynotlabs.cathopedia.ui.theme.imageFade
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.back_arrow
import com.ynotlabs.cathopedia.resources.info
import com.ynotlabs.cathopedia.resources.ic_notification
import com.ynotlabs.cathopedia.resources.settings_header_bg
import com.ynotlabs.cathopedia.ui.theme.themedPainter

@Composable
fun NotificationsScreen(
    repository: CathopediaRepository,
    onRemindersChanged: RefreshReminders,
    enabled: Boolean,
    permissionDenied: Boolean,
    onToggle: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        NotificationsHeader(onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 34.dp),
        ) {
            Spacer(Modifier.height(14.dp))

            FeastToggleCard(
                enabled = enabled,
                onToggle = onToggle,
            )

            Spacer(Modifier.height(14.dp))

            DailyRemindersCard(repository, onRemindersChanged)

            Spacer(Modifier.height(14.dp))

            if (permissionDenied) {
                NotificationsInfoCard(text = s.notificationsPermissionDenied)
                Spacer(Modifier.height(10.dp))
            }

            NotificationsInfoCard(text = s.notificationsInfoText)
        }
    }
}

@Composable
private fun NotificationsHeader(
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp),
    ) {
        Image(
            painter = themedPainter(Res.drawable.settings_header_bg),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxWidth(0.62f)
                .height(170.dp)
                .padding(top = 22.dp),
            contentScale = ContentScale.Fit,
            alignment = Alignment.TopEnd,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background.imageFade(0.92f),
                            MaterialTheme.colorScheme.background.imageFade(0.24f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.imageFade(0.10f),
                            MaterialTheme.colorScheme.background.imageFade(0.95f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 12.dp),
        ) {
            CathopediaBackButton(
                onClick = onBack,
                contentDescription = s.back,
            )

            Spacer(Modifier.weight(1f))

            Text(
                text = s.notificationsTitle,
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = FontFamily.Serif,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = s.notificationsSubtitle,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
                fontSize = 14.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun FeastToggleCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val s = LocalStrings.current
    val shape = RoundedCornerShape(20.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 2.dp,
            color = CardBorder,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The same medallion as the Notifications row in Settings.
            Image(
                painter = themedPainter(Res.drawable.ic_notification),
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                contentScale = ContentScale.Fit,
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.notificationsFeastToggleLabel,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = s.notificationsFeastToggleDescription,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                )
            }

            Spacer(Modifier.width(10.dp))

            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

/** A switch and hours for each daily reminder: the readings, the prayers of the day, the Rosary and great days. */
@Composable
private fun DailyRemindersCard(repository: CathopediaRepository, onRemindersChanged: RefreshReminders) {
    val t = LocalScreenText.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(width = 2.dp, color = CardBorder),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = t["screen.reminders.title"],
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = t["screen.reminders.intro"],
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
            )
            PrayerReminder.DAILY.forEach { reminder ->
                val key = "screen.reminders.${reminder.name.lowercase()}"
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.35f))
                PrayerReminderRow(
                    state = rememberPrayerReminder(repository, reminder, onRemindersChanged),
                    label = t["$key.label"],
                    description = t["$key.desc"],
                )
            }
        }
    }
}

@Composable
private fun NotificationsInfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        border = BorderStroke(
            width = 2.dp,
            color = CardBorder,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = themedPainter(Res.drawable.info),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                contentScale = ContentScale.Fit,
            )

            Spacer(Modifier.width(12.dp))

            Text(
                text = text,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

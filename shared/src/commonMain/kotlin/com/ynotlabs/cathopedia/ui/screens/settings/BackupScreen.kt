package com.ynotlabs.cathopedia.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.backup.Backup
import com.ynotlabs.cathopedia.backup.rememberBackupFilePicker
import com.ynotlabs.cathopedia.db.CathopediaDatabase
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCalloutCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleIntroCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import kotlinx.coroutines.launch

@Composable
fun BackupScreen(database: CathopediaDatabase, onRestored: () -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val backup = remember(database) { Backup(database) }
    val files = rememberBackupFilePicker()
    val scope = rememberCoroutineScope()
    /** The string key of the last outcome. */
    var outcome by remember { mutableStateOf<String?>(null) }

    ArticleScaffold(
        title = t["screen.backup.title"],
        subtitle = t["screen.backup.subtitle"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
    ) {
        item(key = "intro") { ArticleIntroCard(t["screen.backup.intro"], Modifier.padding(top = 12.dp)) }
        outcome?.let { key ->
            item(key = "outcome") {
                ArticleCalloutCard(
                    title = null,
                    body = t["screen.backup.$key"],
                    emphasised = true,
                    modifier = Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        item(key = "export") {
            Column(Modifier.padding(top = 20.dp)) {
                Button(
                    onClick = {
                        outcome = null
                        scope.launch {
                            files.save("Cathopedia-${LiturgicalCalendar.today()}.json", backup.export()) { saved ->
                                outcome = if (saved) "saved" else "failed"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArticleGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) { Text(t["screen.backup.export"], fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                Note(t["screen.backup.private"])
            }
        }
        item(key = "import") {
            Column(Modifier.padding(top = 22.dp)) {
                OutlinedButton(
                    onClick = {
                        outcome = null
                        files.open { text ->
                            scope.launch {
                                val restored = text != null && backup.restore(text)
                                outcome = if (restored) "restored" else "invalid"
                                if (restored) onRestored()
                            }
                        }
                    },
                    border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) { Text(t["screen.backup.import"], color = ArticleGold, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                Note(t["screen.backup.merge"])
            }
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
    )
}

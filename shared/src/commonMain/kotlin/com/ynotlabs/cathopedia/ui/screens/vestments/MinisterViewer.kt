package com.ynotlabs.cathopedia.ui.screens.vestments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.components.isReduceMotionEnabled
import com.ynotlabs.cathopedia.ui.screens.common.fullScreenDialogProperties
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.io.encoding.Base64
import kotlin.math.roundToInt

/** The page's CSS colours, taken from the app theme so the viewer follows light, dark and the day's colour. */
private fun String.themed(colors: Map<String, Color>): String =
    colors.entries.fold(this) { page, (token, color) -> page.replace(token, color.css()) }

private fun Color.css(): String =
    "rgba(${(red * 255).roundToInt()},${(green * 255).roundToInt()},${(blue * 255).roundToInt()},$alpha)"

@OptIn(ExperimentalResourceApi::class)
@Composable
internal fun MinisterViewer(minister: Minister, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val reducedMotion = isReduceMotionEnabled()
    val asset = "files/vestments/${minister.id}"
    val hint = strings.vestmentText("Drag to rotate · Pinch to zoom")

    val scheme = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val colors = mapOf(
        "THEME_PAGE" to scheme.background,
        "THEME_GLOW" to if (isDark) scheme.surfaceContainerHighest else scheme.surfaceDim,
        "THEME_BAR" to scheme.surfaceContainerHigh,
        "THEME_BORDER" to CardBorder,
        "THEME_ON_ACCENT" to scheme.onPrimary,
        "THEME_ACCENT" to scheme.primary,
        "THEME_SHADOW" to Color.Black.copy(alpha = if (isDark) 0.6f else 0.28f),
    )

    Dialog(onDismissRequest = onDismiss, properties = fullScreenDialogProperties()) {
        Column(
            Modifier.fillMaxSize().background(scheme.background).safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CathopediaBackButton(onClick = onDismiss, contentDescription = strings.close)
                Column(Modifier.weight(1f).padding(start = 10.dp, end = 6.dp)) {
                    Text(
                        minister.name,
                        modifier = Modifier.semantics { heading() },
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onBackground,
                        fontSize = 25.sp,
                    )
                    Text(minister.title, color = scheme.secondary, fontSize = 14.sp)
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                key(asset, reducedMotion, colors) {
                    val document by produceState<String?>(null) {
                        value = withContext(Dispatchers.Default) {
                            val template = Res.readBytes("files/vestments/viewer.html").decodeToString()
                            val model = Res.readBytes("$asset.glb")
                            val preview = Res.readBytes("drawable/vested_${minister.id}.webp")
                            template.themed(colors)
                                .replace("/*AUTO*/true", (!reducedMotion).toString())
                                .replace("POSTER_DATA", Base64.encode(preview))
                                .replace("MODEL_DATA", Base64.encode(model))
                        }
                    }
                    val html = document
                    if (html == null) {
                        CircularProgressIndicator(color = scheme.primary)
                    } else {
                        FigureSurface(html, scheme.background, Modifier.fillMaxSize())
                    }
                }
            }
            Text(
                hint,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 10.dp),
            )
        }
    }
}

@Composable
internal expect fun FigureSurface(html: String, background: Color, modifier: Modifier)


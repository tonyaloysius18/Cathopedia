package com.ynotlabs.cathopedia.ui.navigation

import com.ynotlabs.cathopedia.ui.tour.TourTarget
import com.ynotlabs.cathopedia.ui.tour.tourTarget
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.Strings
import com.ynotlabs.cathopedia.ui.theme.LocalIsDarkTheme
import androidx.compose.ui.layout.ContentScale
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.nav_explore
import com.ynotlabs.cathopedia.resources.bible_icon
import com.ynotlabs.cathopedia.resources.nav_home
import com.ynotlabs.cathopedia.resources.nav_prayers
import com.ynotlabs.cathopedia.resources.nav_search
import com.ynotlabs.cathopedia.resources.nav_settings
import org.jetbrains.compose.resources.DrawableResource
import com.ynotlabs.cathopedia.ui.theme.themedPainter

/** Inset of the icon row inside the pill; the centre notch is placed with the same value. */
private val BarSidePadding = 12.dp

@Composable
fun BottomNavBar(
    selected: Tab?,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = Tab.entries
    val count = items.size
    val selectedIndex = if (selected != null) items.indexOf(selected) else -1

    val isLightMode = !LocalIsDarkTheme.current
    val accentColor = MaterialTheme.colorScheme.primary
    // The selected tab stays gold in every season; only the rest of the theme follows the day's Mass.
    val selectionColor = accentColor
    val barBackgroundColor = if (isLightMode) {
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.97f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
    }
    // Keep the raised icon bubble optically continuous with the translucent pill.
    // The gold rim and halo still communicate selection without an opaque green patch.
    val activeCircleColor = barBackgroundColor
    val rimColor = accentColor.copy(alpha = if (isLightMode) 0.42f else 0.55f)
    // When nothing is selected, we bias towards the center or maintain previous?
    // Let's hide the bubble if selectedIndex is -1.
    val hasSelection = selectedIndex != -1

    // The Holy Bible is a fixed centre coin: it always sits raised in its own notch,
    // whichever tab is open. The other tabs show selection in place (glow + full opacity).
    val raisedIndex = items.indexOf(Tab.BIBLE).coerceAtLeast(0)
    val bias = if (count <= 1) 0f else (-1f + 2f * raisedIndex / (count - 1))
    val bubbleAlpha = 1f
    // The centre halo burns a little brighter while the Bible itself is open.
    val haloStrength by animateFloatAsState(
        targetValue = if (selected == Tab.BIBLE) 1f else 0.7f,
        animationSpec = tween(durationMillis = 200),
        label = "bibleHalo",
    )

    val barPulse = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        if (hasSelection) {
            barPulse.snapTo(1f)
            barPulse.animateTo(1.02f, animationSpec = tween(durationMillis = 80))
            barPulse.animateTo(targetValue = 1f, animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f))
        }
    }

    val animatedIndexFloat = (bias + 1f) / 2f * (count - 1)
    val sidePaddingPx = with(LocalDensity.current) { BarSidePadding.toPx() }

    Box(
        modifier = modifier
            .height(96.dp)
            .graphicsLayer {
                scaleX = barPulse.value
                scaleY = barPulse.value
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(96.dp)) {
            val width = size.width
            val height = size.height
            val cornerRadius = 28.dp.toPx()

            val barHeightPx = 56.dp.toPx()
            val barTopY = height - barHeightPx

            val centerX = sidePaddingPx + (width - 2 * sidePaddingPx) * (animatedIndexFloat + 0.5f) / count

            val dipWidth = 52.dp.toPx()
            val dipDepth = 40.dp.toPx() * bubbleAlpha

            val bubbleRadius = 24.dp.toPx()
            val bubbleCenterY = barTopY + 8.dp.toPx()

            val path = Path().apply {
                val dipStart = centerX - dipWidth
                val dipEnd = centerX + dipWidth

                moveTo(0f, height - cornerRadius)
                quadraticTo(0f, height, cornerRadius, height)
                lineTo(width - cornerRadius, height)
                quadraticTo(width, height, width, height - cornerRadius)

                lineTo(width, barTopY + cornerRadius)
                if (dipEnd < width - cornerRadius) {
                    quadraticTo(width, barTopY, width - cornerRadius, barTopY)
                    lineTo(dipEnd, barTopY)
                } else {
                    lineTo(width, barTopY)
                    lineTo(dipEnd, barTopY)
                }

                cubicTo(
                    x1 = dipEnd - (dipWidth * 0.42f), y1 = barTopY,
                    x2 = centerX + (dipWidth * 0.52f), y2 = barTopY + dipDepth,
                    x3 = centerX, y3 = barTopY + dipDepth,
                )
                cubicTo(
                    x1 = centerX - (dipWidth * 0.52f), y1 = barTopY + dipDepth,
                    x2 = dipStart + (dipWidth * 0.42f), y2 = barTopY,
                    x3 = dipStart, y3 = barTopY,
                )

                if (dipStart > cornerRadius) {
                    lineTo(cornerRadius, barTopY)
                    quadraticTo(0f, barTopY, 0f, barTopY + cornerRadius)
                } else {
                    lineTo(0f, barTopY)
                    lineTo(0f, barTopY + cornerRadius)
                }
                close()
            }

            val shadowPath = Path().apply {
                addPath(path)
                addOval(
                    Rect(
                        centerX - bubbleRadius - 6.dp.toPx(), bubbleCenterY - bubbleRadius - 6.dp.toPx(),
                        centerX + bubbleRadius + 6.dp.toPx(), bubbleCenterY + bubbleRadius + 6.dp.toPx(),
                    ),
                )
            }

            drawPillShadow(
                path = shadowPath,
                radius = 14.dp.toPx(),
                dy = 4.dp.toPx(),
                isLightMode = isLightMode,
            )

            // Gold ambience around the ENTIRE sliding pill shape.
            // Multiple wide translucent strokes create a soft outer glow
            // without changing the original geometry of the bar.
            // Soft outer gold ambience around the complete pill.
            drawPath(
                path = path,
                color = accentColor.copy(alpha = 0.04f),
                style = Stroke(width = 12.dp.toPx()),
            )
            drawPath(
                path = path,
                color = accentColor.copy(alpha = 0.07f),
                style = Stroke(width = 7.dp.toPx()),
            )

            // Base fill.
            drawPath(path = path, color = barBackgroundColor)

            // Diffuse gold illumination INSIDE the entire pill.
            // This gives the full bar a warm glow rather than only outlining it.
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isLightMode) 0.05f else 0.11f),
                        accentColor.copy(alpha = if (isLightMode) 0.02f else 0.045f),
                        accentColor.copy(alpha = if (isLightMode) 0.04f else 0.08f),
                    ),
                ),
            )

            // Very soft vertical sheen across the pill surface.
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isLightMode) 0.025f else 0.06f),
                        Color.Transparent,
                        accentColor.copy(alpha = if (isLightMode) 0.015f else 0.03f),
                    ),
                ),
            )

            // Strong selected-item halo. Drawing it here (in the full 96dp
            // canvas) keeps the glow from being constrained by the icon row.
            if (bubbleAlpha > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            selectionColor.copy(alpha = 0.64f * haloStrength),
                            selectionColor.copy(alpha = 0.34f * haloStrength),
                            selectionColor.copy(alpha = 0.13f * haloStrength),
                            Color.Transparent,
                        ),
                        center = Offset(centerX, bubbleCenterY),
                        radius = 39.dp.toPx(),
                    ),
                    radius = 39.dp.toPx(),
                    center = Offset(centerX, bubbleCenterY),
                )

                // A second tighter glow makes the active bubble visibly luminous.
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            selectionColor.copy(alpha = 0.52f * haloStrength),
                            selectionColor.copy(alpha = 0.16f * haloStrength),
                            Color.Transparent,
                        ),
                        center = Offset(centerX, bubbleCenterY),
                        radius = 29.dp.toPx(),
                    ),
                    radius = 29.dp.toPx(),
                    center = Offset(centerX, bubbleCenterY),
                )
            }

            // Original pill outline/shape remains unchanged.
            drawPath(
                path = path,
                color = rimColor,
                style = Stroke(width = 1.2.dp.toPx()),
            )

            if (bubbleAlpha > 0f) {
                drawCircle(
                    color = activeCircleColor.copy(alpha = bubbleAlpha),
                    radius = bubbleRadius,
                    center = Offset(centerX, bubbleCenterY),
                )

                // Bright gold rim around the raised active circle.
                drawCircle(
                    color = selectionColor.copy(alpha = 0.82f * bubbleAlpha),
                    radius = bubbleRadius + 1.5.dp.toPx(),
                    center = Offset(centerX, bubbleCenterY),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = BarSidePadding).height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, tab ->
                val isRaised = index == raisedIndex
                val isSelected = index == selectedIndex
                val selectedness by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
                    label = "tabSelected",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(tab) },
                    contentAlignment = Alignment.Center,
                ) {
                    val density = LocalDensity.current
                    val verticalOffset = with(density) {
                        if (isRaised) (-20).dp.toPx() else ((-3).dp * selectedness).toPx()
                    }

                    // The four flat icons are a little smaller than the raised Bible coin so
                    // there is clear space between neighbours, even on a narrow phone.
                    val iconSize = if (isRaised) 44.dp else 36.dp

                    if (!isRaised && selectedness > 0f) {
                        // In-place selection glow for the four flat tabs.
                        Canvas(Modifier.size(58.dp).graphicsLayer { translationY = verticalOffset }) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        selectionColor.copy(alpha = 0.50f * selectedness),
                                        selectionColor.copy(alpha = 0.16f * selectedness),
                                        Color.Transparent,
                                    ),
                                    center = center,
                                    radius = size.minDimension / 2f,
                                ),
                                radius = size.minDimension / 2f,
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer {
                            translationY = verticalOffset
                            val scale = if (isRaised) 1f else 1f + 0.06f * selectedness
                            scaleX = scale
                            scaleY = scale
                            alpha = if (isRaised) 1f else 0.74f + 0.26f * selectedness
                        }.tourTarget(TourTarget.of(tab)),
                    ) {
                        Image(
                            painter = themedPainter(bottomNavIcon(tab)),
                            contentDescription = tabLabel(tab, LocalStrings.current),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(iconSize),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingSearchButton(
    onClick: () -> Unit,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val isLightMode = !LocalIsDarkTheme.current
    val accentColor = MaterialTheme.colorScheme.primary
    // The selected tab stays gold in every season; only the rest of the theme follows the day's Mass.
    val selectionColor = accentColor
    val barBackgroundColor = if (isLightMode) {
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.97f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
    }
    val rimColor = accentColor.copy(alpha = if (isLightMode) 0.42f else 0.55f)

    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .tourTarget(TourTarget.SEARCH_BUTTON)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(barBackgroundColor)
            .border(2.dp, if (isSelected) selectionColor else rimColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            // Halo for selected search button
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            selectionColor.copy(alpha = 0.45f),
                            selectionColor.copy(alpha = 0.15f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.width / 1.2f,
                    ),
                    radius = size.width / 1.2f,
                    center = center,
                )
            }
        }

        Image(
            painter = themedPainter(Res.drawable.nav_search),
            contentDescription = s.searchDesc,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(44.dp),
            alpha = if (isSelected) 1f else 0.82f
        )
    }
}

/** The tab's name in the UI language, for screen readers. */
@Composable
private fun tabLabel(tab: Tab, s: Strings): String = when (tab) {
    Tab.HOME -> s.navHome
    Tab.EXPLORE -> s.navExplore
    Tab.BIBLE -> LocalScreenText.current["screen.bible.title"]
    Tab.PRAYERS -> s.navPrayers
    Tab.SETTINGS -> s.navSettings
}

private fun bottomNavIcon(tab: Tab): DrawableResource =
    when (tab.name.lowercase()) {
        "home" -> Res.drawable.nav_home
        "explore" -> Res.drawable.nav_explore
        "bible" -> Res.drawable.bible_icon
        "prayers" -> Res.drawable.nav_prayers
        "search" -> Res.drawable.nav_search
        "settings" -> Res.drawable.nav_settings
        else -> Res.drawable.nav_home
    }

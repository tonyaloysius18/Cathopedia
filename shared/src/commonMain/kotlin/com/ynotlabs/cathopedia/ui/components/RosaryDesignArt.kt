package com.ynotlabs.cathopedia.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.ynotlabs.cathopedia.resources.*
import com.ynotlabs.cathopedia.rosary.BeadKind
import com.ynotlabs.cathopedia.rosary.HailMaryBead
import com.ynotlabs.cathopedia.rosary.OurFatherBead
import com.ynotlabs.cathopedia.rosary.RosaryBead
import com.ynotlabs.cathopedia.rosary.RosaryCrucifix
import com.ynotlabs.cathopedia.rosary.RosaryDesign
import com.ynotlabs.cathopedia.rosary.RosaryMetal
import com.ynotlabs.cathopedia.ui.theme.rosaryColors
import org.jetbrains.compose.resources.DrawableResource

/** The Rosary the user has designed; every drawn bead and chain follows it. */
val LocalRosaryDesign = compositionLocalOf { RosaryDesign() }

/** The chain's colour; silver is the original tone, which depends on where it is drawn. */
@Composable
fun rosaryChainColor(silver: Color = rosaryColors().chain): Color = LocalRosaryDesign.current.chain.chainColor(silver)

fun RosaryMetal.chainColor(silver: Color): Color = when (this) {
    RosaryMetal.SILVER -> silver
    RosaryMetal.GOLD -> Color(0xFFD9AE45)
    RosaryMetal.ROSE_GOLD -> Color(0xFFDB9580)
}

/** The art for [bead]. New art comes from tools/build_rosary_beads.py. */
internal fun RosaryDesign.spriteFor(bead: RosaryBead): DrawableResource = when (bead.kind) {
    BeadKind.CROSS -> crucifix.sprite()
    BeadKind.CENTERPIECE -> medal.medalSprite()
    BeadKind.OUR_FATHER -> ourFather.sprite()
    BeadKind.HAIL_MARY -> hailMary.sprites().let { it[(bead.spriteVariant - 1) % it.size] }
}

/** Painted beads come in three patterns, so that neighbours differ. */
internal fun HailMaryBead.sprites(): List<DrawableResource> = when (this) {
    HailMaryBead.BLUE_PORCELAIN ->
        listOf(Res.drawable.rosary_bead_hm_01, Res.drawable.rosary_bead_hm_02, Res.drawable.rosary_bead_hm_03)
    HailMaryBead.ROSE_PORCELAIN ->
        listOf(Res.drawable.rosary_hm_rose_1, Res.drawable.rosary_hm_rose_2, Res.drawable.rosary_hm_rose_3)
    HailMaryBead.GREEN_PORCELAIN ->
        listOf(Res.drawable.rosary_hm_green_1, Res.drawable.rosary_hm_green_2, Res.drawable.rosary_hm_green_3)
    HailMaryBead.PEARL -> listOf(Res.drawable.rosary_hm_pearl)
    HailMaryBead.OLIVE_WOOD -> listOf(Res.drawable.rosary_hm_olive_wood)
    HailMaryBead.RUBY -> listOf(Res.drawable.rosary_hm_ruby)
    HailMaryBead.EMERALD -> listOf(Res.drawable.rosary_hm_emerald)
    HailMaryBead.AMETHYST -> listOf(Res.drawable.rosary_hm_amethyst)
    HailMaryBead.AMBER -> listOf(Res.drawable.rosary_hm_amber)
    HailMaryBead.ONYX -> listOf(Res.drawable.rosary_hm_onyx)
}

internal fun OurFatherBead.sprite(): DrawableResource = when (this) {
    OurFatherBead.SAPPHIRE -> Res.drawable.rosary_bead_of_01
    OurFatherBead.PEARL -> Res.drawable.rosary_of_pearl
    OurFatherBead.OLIVE_WOOD -> Res.drawable.rosary_of_olive_wood
    OurFatherBead.RUBY -> Res.drawable.rosary_of_ruby
    OurFatherBead.EMERALD -> Res.drawable.rosary_of_emerald
    OurFatherBead.AMETHYST -> Res.drawable.rosary_of_amethyst
    OurFatherBead.AMBER -> Res.drawable.rosary_of_amber
    OurFatherBead.ONYX -> Res.drawable.rosary_of_onyx
}

/** The blue crucifix is cut out of the landing artwork: see [beadPainter]. */
internal fun RosaryCrucifix.sprite(): DrawableResource = when (this) {
    RosaryCrucifix.BLUE_ENAMEL -> Res.drawable.rosary_landing_single_decade_marian
    RosaryCrucifix.GOLD -> Res.drawable.rosary_cross_pearl
    RosaryCrucifix.SILVER -> Res.drawable.rosary_cross_silver
    RosaryCrucifix.ROSE_GOLD -> Res.drawable.rosary_cross_rose_gold
}

internal fun RosaryMetal.medalSprite(): DrawableResource = when (this) {
    RosaryMetal.GOLD -> Res.drawable.rosary_centerpiece_medal
    RosaryMetal.SILVER -> Res.drawable.rosary_medal_silver
    RosaryMetal.ROSE_GOLD -> Res.drawable.rosary_medal_rose_gold
}

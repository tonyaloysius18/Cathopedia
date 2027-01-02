package com.ynotlabs.cathopedia.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import com.ynotlabs.cathopedia.resources.*
import com.ynotlabs.cathopedia.rosary.BeadKind
import com.ynotlabs.cathopedia.rosary.HailMaryBead
import com.ynotlabs.cathopedia.rosary.OurFatherBead
import com.ynotlabs.cathopedia.rosary.RosaryBead
import com.ynotlabs.cathopedia.rosary.RosaryChain
import com.ynotlabs.cathopedia.rosary.RosaryCrucifix
import com.ynotlabs.cathopedia.rosary.RosaryDesign
import com.ynotlabs.cathopedia.rosary.RosaryMedal
import com.ynotlabs.cathopedia.ui.theme.rosaryColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.imageResource

/** The Rosary the user has designed; every drawn bead and chain follows it. */
val LocalRosaryDesign = compositionLocalOf { RosaryDesign() }

/** How the chain between the beads is drawn: in [color], or with a photographed [strip] of chain or cord. */
class ChainLook(val color: Color, val strip: ImageBitmap? = null)

/** The look of [chain]; silver is the original tone, which depends on where it is drawn. */
@Composable
fun rosaryChainLook(
    silver: Color = rosaryColors().chain,
    chain: RosaryChain = LocalRosaryDesign.current.chain,
): ChainLook {
    val strip = chain.strip()?.let { imageResource(it) }
    val color = when (chain) {
        RosaryChain.GOLD -> Color(0xFFD9AE45)
        RosaryChain.ROSE_GOLD -> Color(0xFFDB9580)
        else -> silver
    }
    return remember(strip, color) { ChainLook(color, strip) }
}

private fun RosaryChain.strip(): DrawableResource? = when (this) {
    RosaryChain.GOLD, RosaryChain.SILVER, RosaryChain.ROSE_GOLD -> null
    RosaryChain.GOLD_LINKS -> Res.drawable.rosary_chain_gold_links
    RosaryChain.FIGURE_EIGHT -> Res.drawable.rosary_chain_figure_eight
    RosaryChain.BRONZE -> Res.drawable.rosary_chain_bronze
    RosaryChain.BLACK -> Res.drawable.rosary_chain_black
    RosaryChain.BROWN_CORD -> Res.drawable.rosary_chain_brown_cord
    RosaryChain.BLUE_CORD -> Res.drawable.rosary_chain_blue_cord
}

/** The art for [bead]. New art comes from tools/build_rosary_beads.py and cut_rosary_sheets.py. */
internal fun RosaryDesign.spriteFor(bead: RosaryBead): DrawableResource = when (bead.kind) {
    BeadKind.CROSS -> crucifix.sprite()
    BeadKind.CENTERPIECE -> medal.sprite()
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
    HailMaryBead.LAPIS -> listOf(Res.drawable.rosary_hm_lapis)
    HailMaryBead.TURQUOISE -> listOf(Res.drawable.rosary_hm_turquoise)
    HailMaryBead.ROSE_QUARTZ -> listOf(Res.drawable.rosary_hm_rose_quartz)
    HailMaryBead.TIGER_EYE -> listOf(Res.drawable.rosary_hm_tiger_eye)
    HailMaryBead.MALACHITE -> listOf(Res.drawable.rosary_hm_malachite)
    HailMaryBead.CRYSTAL -> listOf(Res.drawable.rosary_hm_crystal)
    HailMaryBead.MURANO -> listOf(Res.drawable.rosary_hm_murano)
    HailMaryBead.CLOISONNE -> listOf(Res.drawable.rosary_hm_cloisonne)
    HailMaryBead.ROSEWOOD -> listOf(Res.drawable.rosary_hm_rosewood)
    HailMaryBead.SILVER_FILIGREE -> listOf(Res.drawable.rosary_hm_silver_filigree)
    HailMaryBead.GOLD_FILIGREE -> listOf(Res.drawable.rosary_hm_gold_filigree)
    HailMaryBead.CORD -> listOf(Res.drawable.rosary_hm_cord)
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
    OurFatherBead.LAPIS -> Res.drawable.rosary_of_lapis
    OurFatherBead.TURQUOISE -> Res.drawable.rosary_of_turquoise
    OurFatherBead.ROSE_QUARTZ -> Res.drawable.rosary_of_rose_quartz
    OurFatherBead.TIGER_EYE -> Res.drawable.rosary_of_tiger_eye
    OurFatherBead.MALACHITE -> Res.drawable.rosary_of_malachite
    OurFatherBead.CRYSTAL -> Res.drawable.rosary_of_crystal
    OurFatherBead.MURANO -> Res.drawable.rosary_of_murano
    OurFatherBead.CLOISONNE -> Res.drawable.rosary_of_cloisonne
    OurFatherBead.ROSEWOOD -> Res.drawable.rosary_of_rosewood
    OurFatherBead.SILVER_FILIGREE -> Res.drawable.rosary_of_silver_filigree
    OurFatherBead.GOLD_FILIGREE -> Res.drawable.rosary_of_gold_filigree
    OurFatherBead.CORD -> Res.drawable.rosary_of_cord
}

/** The blue crucifix is cut out of the landing artwork: see [beadPainter]. */
internal fun RosaryCrucifix.sprite(): DrawableResource = when (this) {
    RosaryCrucifix.BLUE_ENAMEL -> Res.drawable.rosary_landing_single_decade_marian
    RosaryCrucifix.GOLD -> Res.drawable.rosary_cross_pearl
    RosaryCrucifix.SILVER -> Res.drawable.rosary_cross_silver
    RosaryCrucifix.ROSE_GOLD -> Res.drawable.rosary_cross_rose_gold
    RosaryCrucifix.OLIVE_WOOD -> Res.drawable.rosary_cross_olive_wood
    RosaryCrucifix.EBONY -> Res.drawable.rosary_cross_ebony
    RosaryCrucifix.MOTHER_OF_PEARL -> Res.drawable.rosary_cross_mother_of_pearl
    RosaryCrucifix.BAROQUE -> Res.drawable.rosary_cross_baroque
    RosaryCrucifix.SILVER_FILIGREE -> Res.drawable.rosary_cross_silver_filigree
    RosaryCrucifix.BENEDICT -> Res.drawable.rosary_cross_benedict
    RosaryCrucifix.SAN_DAMIANO -> Res.drawable.rosary_cross_san_damiano
    RosaryCrucifix.TAU -> Res.drawable.rosary_cross_tau
    RosaryCrucifix.CELTIC -> Res.drawable.rosary_cross_celtic
    RosaryCrucifix.SAINT_THOMAS -> Res.drawable.rosary_cross_saint_thomas
    RosaryCrucifix.BYZANTINE -> Res.drawable.rosary_cross_byzantine
    RosaryCrucifix.JERUSALEM -> Res.drawable.rosary_cross_jerusalem
}

internal fun RosaryMedal.sprite(): DrawableResource = when (this) {
    RosaryMedal.GOLD -> Res.drawable.rosary_centerpiece_medal
    RosaryMedal.SILVER -> Res.drawable.rosary_medal_silver
    RosaryMedal.ROSE_GOLD -> Res.drawable.rosary_medal_rose_gold
    RosaryMedal.BENEDICT -> Res.drawable.rosary_medal_benedict
    RosaryMedal.SACRED_HEART -> Res.drawable.rosary_medal_sacred_heart
    RosaryMedal.IMMACULATE_HEART -> Res.drawable.rosary_medal_immaculate_heart
    RosaryMedal.GUADALUPE -> Res.drawable.rosary_medal_guadalupe
    RosaryMedal.LOURDES -> Res.drawable.rosary_medal_lourdes
    RosaryMedal.FATIMA -> Res.drawable.rosary_medal_fatima
    RosaryMedal.MOUNT_CARMEL -> Res.drawable.rosary_medal_mount_carmel
    RosaryMedal.PERPETUAL_HELP -> Res.drawable.rosary_medal_perpetual_help
    RosaryMedal.CZESTOCHOWA -> Res.drawable.rosary_medal_czestochowa
    RosaryMedal.VELANKANNI -> Res.drawable.rosary_medal_velankanni
    RosaryMedal.HOLY_FAMILY -> Res.drawable.rosary_medal_holy_family
    RosaryMedal.HOLY_SPIRIT -> Res.drawable.rosary_medal_holy_spirit
    RosaryMedal.EUCHARIST -> Res.drawable.rosary_medal_eucharist
    RosaryMedal.INFANT_OF_PRAGUE -> Res.drawable.rosary_medal_infant_of_prague
    RosaryMedal.SAINT_JOSEPH -> Res.drawable.rosary_medal_saint_joseph
    RosaryMedal.SAINT_MICHAEL -> Res.drawable.rosary_medal_saint_michael
    RosaryMedal.SAINT_ANTHONY -> Res.drawable.rosary_medal_saint_anthony
    RosaryMedal.SAINT_FRANCIS -> Res.drawable.rosary_medal_saint_francis
    RosaryMedal.SAINT_THERESE -> Res.drawable.rosary_medal_saint_therese
}

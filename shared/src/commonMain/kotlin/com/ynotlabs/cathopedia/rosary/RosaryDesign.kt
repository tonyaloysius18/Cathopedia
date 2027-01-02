package com.ynotlabs.cathopedia.rosary

/** The ten small beads of each decade. [tag] names the material in saved settings and in the string keys. */
enum class HailMaryBead(val tag: String) {
    BLUE_PORCELAIN("blue_porcelain"),
    ROSE_PORCELAIN("rose_porcelain"),
    GREEN_PORCELAIN("green_porcelain"),
    PEARL("pearl"),
    OLIVE_WOOD("olive_wood"),
    RUBY("ruby"),
    EMERALD("emerald"),
    AMETHYST("amethyst"),
    AMBER("amber"),
    ONYX("onyx"),
}

/** The large beads. */
enum class OurFatherBead(val tag: String) {
    SAPPHIRE("sapphire"),
    PEARL("pearl"),
    OLIVE_WOOD("olive_wood"),
    RUBY("ruby"),
    EMERALD("emerald"),
    AMETHYST("amethyst"),
    AMBER("amber"),
    ONYX("onyx"),
}

enum class RosaryCrucifix(val tag: String) {
    BLUE_ENAMEL("blue_enamel"),
    GOLD("gold"),
    SILVER("silver"),
    ROSE_GOLD("rose_gold"),
}

/** The finish of the medal and of the chain. */
enum class RosaryMetal(val tag: String) {
    GOLD("gold"),
    SILVER("silver"),
    ROSE_GOLD("rose_gold"),
}

/** How the user's own Rosary looks. The defaults are the app's original Marian blue beads. */
data class RosaryDesign(
    val hailMary: HailMaryBead = HailMaryBead.BLUE_PORCELAIN,
    val ourFather: OurFatherBead = OurFatherBead.SAPPHIRE,
    val crucifix: RosaryCrucifix = RosaryCrucifix.BLUE_ENAMEL,
    val medal: RosaryMetal = RosaryMetal.GOLD,
    val chain: RosaryMetal = RosaryMetal.SILVER,
) {
    fun encode(): String = listOf(hailMary.tag, ourFather.tag, crucifix.tag, medal.tag, chain.tag).joinToString(",")

    companion object {
        /** A part saved by another version of the app that this one does not know falls back to the original. */
        fun decode(saved: String?): RosaryDesign {
            val tags = saved?.split(",").orEmpty()
            val original = RosaryDesign()
            return RosaryDesign(
                hailMary = HailMaryBead.entries.firstOrNull { it.tag == tags.getOrNull(0) } ?: original.hailMary,
                ourFather = OurFatherBead.entries.firstOrNull { it.tag == tags.getOrNull(1) } ?: original.ourFather,
                crucifix = RosaryCrucifix.entries.firstOrNull { it.tag == tags.getOrNull(2) } ?: original.crucifix,
                medal = RosaryMetal.entries.firstOrNull { it.tag == tags.getOrNull(3) } ?: original.medal,
                chain = RosaryMetal.entries.firstOrNull { it.tag == tags.getOrNull(4) } ?: original.chain,
            )
        }
    }
}

/** Complete designs to start from; [nameKey] is a string key. */
enum class RosaryPreset(val nameKey: String, val design: RosaryDesign) {
    MARIAN("rosary.design.preset.marian", RosaryDesign()),
    OLIVE(
        "rosary.design.material.olive_wood",
        RosaryDesign(HailMaryBead.OLIVE_WOOD, OurFatherBead.OLIVE_WOOD, RosaryCrucifix.GOLD, RosaryMetal.GOLD, RosaryMetal.GOLD),
    ),
    ROSE(
        "rosary.design.preset.rose",
        RosaryDesign(HailMaryBead.ROSE_PORCELAIN, OurFatherBead.RUBY, RosaryCrucifix.ROSE_GOLD, RosaryMetal.ROSE_GOLD, RosaryMetal.ROSE_GOLD),
    ),
    PEARL(
        "rosary.design.material.pearl",
        RosaryDesign(HailMaryBead.PEARL, OurFatherBead.PEARL, RosaryCrucifix.GOLD, RosaryMetal.GOLD, RosaryMetal.GOLD),
    ),
    EMERALD(
        "rosary.design.material.emerald",
        RosaryDesign(HailMaryBead.GREEN_PORCELAIN, OurFatherBead.EMERALD, RosaryCrucifix.GOLD, RosaryMetal.GOLD, RosaryMetal.GOLD),
    ),
    NIGHT(
        "rosary.design.preset.night",
        RosaryDesign(HailMaryBead.ONYX, OurFatherBead.AMETHYST, RosaryCrucifix.SILVER, RosaryMetal.SILVER, RosaryMetal.SILVER),
    ),
}

/**
 * The languages a Rosary is prayed in. Null stands for the app's own language, so a later change of
 * the app language is followed.
 *
 * [decades] is empty when the whole Rosary is in [main]; otherwise it holds one choice for each of the
 * five decades, and [main] is used for the opening and closing prayers.
 */
data class RosaryLanguages(
    val main: String? = null,
    val decades: List<String?> = emptyList(),
) {
    val perDecade: Boolean get() = decades.size == DECADES

    fun forDecade(decade: Int?, appLanguage: String): String {
        val chosen = if (perDecade && decade != null) decades.getOrNull(decade - 1) else main
        return chosen ?: appLanguage
    }

    /** Turning the decades on starts each of them in [main]; turning them off forgets them. */
    fun withPerDecade(on: Boolean): RosaryLanguages =
        copy(decades = if (on) List(DECADES) { main } else emptyList())

    fun withDecade(decade: Int, language: String?): RosaryLanguages =
        copy(decades = decades.mapIndexed { index, old -> if (index == decade - 1) language else old })

    fun encode(): String = (listOf(main) + decades).joinToString(",") { it.orEmpty() }

    companion object {
        const val DECADES = 5

        fun decode(saved: String?, known: Collection<String>): RosaryLanguages {
            val codes = saved?.split(",").orEmpty().map { code -> code.takeIf { it in known } }
            return RosaryLanguages(
                main = codes.firstOrNull(),
                decades = codes.drop(1).takeIf { it.size == DECADES }.orEmpty(),
            )
        }
    }
}

/** A single decade with its medal, large bead and crucifix: big enough to judge a design by. */
internal const val ROSARY_PREVIEW_ASPECT = 0.6f

internal val rosaryPreviewLayout: List<RosaryBead> = buildList {
    add(previewBead(0, BeadKind.CROSS, 0.5f, 0.895f, 0.15f))
    add(previewBead(1, BeadKind.OUR_FATHER, 0.5f, 0.742f, 0.09f))
    add(previewBead(2, BeadKind.CENTERPIECE, 0.5f, 0.60f, 0.12f))
    repeat(10) { i ->
        val angle = (90.0 + 36 + i * 32) * kotlin.math.PI / 180
        add(
            previewBead(
                3 + i,
                BeadKind.HAIL_MARY,
                x = 0.5f + 0.37f * kotlin.math.cos(angle).toFloat(),
                y = 0.325f + 0.265f * kotlin.math.sin(angle).toFloat(),
                radius = 0.088f,
            ),
        )
    }
}

/** Which beads of [rosaryPreviewLayout] the chain joins. */
internal val rosaryPreviewLinks: List<Pair<Int, Int>> = (0 until 12).map { it to it + 1 } + (12 to 2)

private fun previewBead(index: Int, kind: BeadKind, x: Float, y: Float, radius: Float) =
    RosaryBead(index, kind, decade = null, indexInDecade = null, spriteVariant = index % 3 + 1, x = x, y = y, radius = radius)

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
    LAPIS("lapis"),
    TURQUOISE("turquoise"),
    ROSE_QUARTZ("rose_quartz"),
    TIGER_EYE("tiger_eye"),
    MALACHITE("malachite"),
    CRYSTAL("crystal"),
    MURANO("murano"),
    CLOISONNE("cloisonne"),
    ROSEWOOD("rosewood"),
    SILVER_FILIGREE("silver_filigree"),
    GOLD_FILIGREE("gold_filigree"),
    CORD("cord"),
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
    LAPIS("lapis"),
    TURQUOISE("turquoise"),
    ROSE_QUARTZ("rose_quartz"),
    TIGER_EYE("tiger_eye"),
    MALACHITE("malachite"),
    CRYSTAL("crystal"),
    MURANO("murano"),
    CLOISONNE("cloisonne"),
    ROSEWOOD("rosewood"),
    SILVER_FILIGREE("silver_filigree"),
    GOLD_FILIGREE("gold_filigree"),
    CORD("cord"),
}

/** [nameTag] is the last part of the string key, where the saved [tag] alone does not say enough. */
enum class RosaryCrucifix(val tag: String, val nameTag: String = tag) {
    BLUE_ENAMEL("blue_enamel"),
    GOLD("gold"),
    SILVER("silver"),
    ROSE_GOLD("rose_gold"),
    OLIVE_WOOD("olive_wood"),
    EBONY("ebony"),
    MOTHER_OF_PEARL("mother_of_pearl"),
    BAROQUE("baroque"),
    SILVER_FILIGREE("silver_filigree"),
    BENEDICT("benedict", "cross_benedict"),
    SAN_DAMIANO("san_damiano", "cross_san_damiano"),
    TAU("tau", "cross_tau"),
    CELTIC("celtic", "cross_celtic"),
    SAINT_THOMAS("saint_thomas", "cross_saint_thomas"),
    BYZANTINE("byzantine", "cross_byzantine"),
    JERUSALEM("jerusalem", "cross_jerusalem"),
}

/** The medal that joins the pendant to the decades. The three metals are the Miraculous Medal. */
enum class RosaryMedal(val tag: String, val nameTag: String = tag) {
    GOLD("gold", "miraculous_gold"),
    SILVER("silver", "miraculous_silver"),
    ROSE_GOLD("rose_gold", "miraculous_rose_gold"),
    BENEDICT("benedict", "medal_benedict"),
    SACRED_HEART("sacred_heart"),
    IMMACULATE_HEART("immaculate_heart"),
    GUADALUPE("guadalupe"),
    LOURDES("lourdes"),
    FATIMA("fatima"),
    MOUNT_CARMEL("mount_carmel"),
    PERPETUAL_HELP("perpetual_help"),
    CZESTOCHOWA("czestochowa"),
    VELANKANNI("velankanni"),
    HOLY_FAMILY("holy_family"),
    HOLY_SPIRIT("holy_spirit"),
    EUCHARIST("eucharist"),
    INFANT_OF_PRAGUE("infant_of_prague"),
    SAINT_JOSEPH("saint_joseph"),
    SAINT_MICHAEL("saint_michael"),
    SAINT_ANTHONY("saint_anthony"),
    SAINT_FRANCIS("saint_francis"),
    SAINT_THERESE("saint_therese"),
}

enum class RosaryChain(val tag: String) {
    GOLD("gold"),
    SILVER("silver"),
    ROSE_GOLD("rose_gold"),
    GOLD_LINKS("gold_links"),
    FIGURE_EIGHT("figure_eight"),
    BRONZE("bronze"),
    BLACK("black"),
    BROWN_CORD("brown_cord"),
    BLUE_CORD("blue_cord"),
}

/** How the user's own Rosary looks. The defaults are the app's original Marian blue beads. */
data class RosaryDesign(
    val hailMary: HailMaryBead = HailMaryBead.BLUE_PORCELAIN,
    val ourFather: OurFatherBead = OurFatherBead.SAPPHIRE,
    val crucifix: RosaryCrucifix = RosaryCrucifix.BLUE_ENAMEL,
    val medal: RosaryMedal = RosaryMedal.GOLD,
    val chain: RosaryChain = RosaryChain.SILVER,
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
                medal = RosaryMedal.entries.firstOrNull { it.tag == tags.getOrNull(3) } ?: original.medal,
                chain = RosaryChain.entries.firstOrNull { it.tag == tags.getOrNull(4) } ?: original.chain,
            )
        }
    }
}

/** Complete designs to start from; [nameKey] is a string key. */
enum class RosaryPreset(val nameKey: String, val design: RosaryDesign) {
    MARIAN("rosary.design.preset.marian", RosaryDesign()),
    OLIVE(
        "rosary.design.material.olive_wood",
        RosaryDesign(HailMaryBead.OLIVE_WOOD, OurFatherBead.OLIVE_WOOD, RosaryCrucifix.OLIVE_WOOD, RosaryMedal.GOLD, RosaryChain.GOLD),
    ),
    ROSE(
        "rosary.design.preset.rose",
        RosaryDesign(HailMaryBead.ROSE_PORCELAIN, OurFatherBead.RUBY, RosaryCrucifix.ROSE_GOLD, RosaryMedal.ROSE_GOLD, RosaryChain.ROSE_GOLD),
    ),
    BENEDICTINE(
        "rosary.design.preset.benedictine",
        RosaryDesign(HailMaryBead.ONYX, OurFatherBead.ONYX, RosaryCrucifix.BENEDICT, RosaryMedal.BENEDICT, RosaryChain.BLACK),
    ),
    FRANCISCAN(
        "rosary.design.preset.franciscan",
        RosaryDesign(HailMaryBead.CORD, OurFatherBead.CORD, RosaryCrucifix.TAU, RosaryMedal.SAINT_FRANCIS, RosaryChain.BROWN_CORD),
    ),
    CARMELITE(
        "rosary.design.preset.carmelite",
        RosaryDesign(HailMaryBead.TIGER_EYE, OurFatherBead.TIGER_EYE, RosaryCrucifix.EBONY, RosaryMedal.MOUNT_CARMEL, RosaryChain.FIGURE_EIGHT),
    ),
    SACRED_HEART(
        "rosary.design.material.sacred_heart",
        RosaryDesign(HailMaryBead.RUBY, OurFatherBead.RUBY, RosaryCrucifix.BAROQUE, RosaryMedal.SACRED_HEART, RosaryChain.GOLD_LINKS),
    ),
    LOURDES(
        "rosary.design.material.lourdes",
        RosaryDesign(HailMaryBead.CLOISONNE, OurFatherBead.CLOISONNE, RosaryCrucifix.MOTHER_OF_PEARL, RosaryMedal.LOURDES, RosaryChain.GOLD_LINKS),
    ),
    FATIMA(
        "rosary.design.material.fatima",
        RosaryDesign(HailMaryBead.PEARL, OurFatherBead.CRYSTAL, RosaryCrucifix.MOTHER_OF_PEARL, RosaryMedal.FATIMA, RosaryChain.GOLD_LINKS),
    ),
    GUADALUPE(
        "rosary.design.material.guadalupe",
        RosaryDesign(HailMaryBead.TURQUOISE, OurFatherBead.TURQUOISE, RosaryCrucifix.BAROQUE, RosaryMedal.GUADALUPE, RosaryChain.GOLD_LINKS),
    ),
    VELANKANNI(
        "rosary.design.material.velankanni",
        RosaryDesign(HailMaryBead.LAPIS, OurFatherBead.LAPIS, RosaryCrucifix.SAINT_THOMAS, RosaryMedal.VELANKANNI, RosaryChain.GOLD_LINKS),
    ),
    CZESTOCHOWA(
        "rosary.design.material.czestochowa",
        RosaryDesign(HailMaryBead.AMBER, OurFatherBead.AMBER, RosaryCrucifix.EBONY, RosaryMedal.CZESTOCHOWA, RosaryChain.BRONZE),
    ),
    HOLY_LAND(
        "rosary.design.preset.holy_land",
        RosaryDesign(HailMaryBead.OLIVE_WOOD, OurFatherBead.OLIVE_WOOD, RosaryCrucifix.JERUSALEM, RosaryMedal.HOLY_FAMILY, RosaryChain.BROWN_CORD),
    ),
    CELTIC(
        "rosary.design.preset.celtic",
        RosaryDesign(HailMaryBead.MALACHITE, OurFatherBead.MALACHITE, RosaryCrucifix.CELTIC, RosaryMedal.HOLY_SPIRIT, RosaryChain.BRONZE),
    ),
    EASTERN(
        "rosary.design.preset.eastern",
        RosaryDesign(HailMaryBead.GOLD_FILIGREE, OurFatherBead.LAPIS, RosaryCrucifix.BYZANTINE, RosaryMedal.PERPETUAL_HELP, RosaryChain.BLUE_CORD),
    ),
    VENETIAN(
        "rosary.design.preset.venetian",
        RosaryDesign(HailMaryBead.MURANO, OurFatherBead.MURANO, RosaryCrucifix.BAROQUE, RosaryMedal.GOLD, RosaryChain.GOLD_LINKS),
    ),
    PEARL(
        "rosary.design.material.pearl",
        RosaryDesign(HailMaryBead.PEARL, OurFatherBead.PEARL, RosaryCrucifix.GOLD, RosaryMedal.GOLD, RosaryChain.GOLD),
    ),
    EMERALD(
        "rosary.design.material.emerald",
        RosaryDesign(HailMaryBead.GREEN_PORCELAIN, OurFatherBead.EMERALD, RosaryCrucifix.GOLD, RosaryMedal.GOLD, RosaryChain.GOLD),
    ),
    NIGHT(
        "rosary.design.preset.night",
        RosaryDesign(HailMaryBead.ONYX, OurFatherBead.AMETHYST, RosaryCrucifix.SILVER, RosaryMedal.SILVER, RosaryChain.SILVER),
    ),
}

/** One card of the design carousel; [nameKey] is null for the user's own design. */
data class RosaryDesignPage(val design: RosaryDesign, val nameKey: String?)

/**
 * The user's own design, if there is one, and then the ready-made ones. The original beads hold the
 * first place until there is an own design and then move to the end, so no other card changes its place.
 */
fun rosaryDesignPages(own: RosaryDesign?): List<RosaryDesignPage> {
    val ready = RosaryPreset.entries.map { RosaryDesignPage(it.design, it.nameKey) }
    return if (own == null) ready else listOf(RosaryDesignPage(own, null)) + ready.drop(1) + ready.first()
}

/** The own design that was saved, or the one in use when it is not a ready-made one. */
fun ownRosaryDesign(saved: String?, inUse: RosaryDesign): RosaryDesign? =
    if (!saved.isNullOrEmpty()) RosaryDesign.decode(saved)
    else inUse.takeIf { design -> RosaryPreset.entries.none { it.design == design } }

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

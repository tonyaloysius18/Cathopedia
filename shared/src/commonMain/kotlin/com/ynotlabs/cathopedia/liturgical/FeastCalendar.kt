package com.ynotlabs.cathopedia.liturgical

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** One row of the feast calendar: a celebration on its date in a given year. */
data class FeastCalendarEntry(
    val date: LocalDate,
    val key: String,
    val name: String,
    val rank: OrdoRank,
    /** LitCal colour of the day, e.g. "white", "red", "purple"; the first listed. */
    val color: String,
    /** True for solemnities proper (Christmas, Easter…), not other privileged days such as Ash Wednesday. */
    val isSolemnity: Boolean,
)

/**
 * The Church's feasts for a whole year, read from the Ordo (2025–2040) so dates follow the same
 * calendar as the Mass readings: movable feasts, transfers (e.g. Ascension on Sunday) and the
 * national calendar chosen in Celebrate Mass.
 *
 * "Major" means solemnities, feasts and the great days of Lent and the Triduum. Ordinary
 * Sundays, the other Sundays of Advent, Lent and Easter, the weekdays of Holy Week and the Easter
 * octave are left out, as a printed feast calendar would. Memorials can be added.
 */
object FeastCalendar {
    val years: IntRange = OrdoCalendar.firstYear..OrdoCalendar.lastYear

    /** Days of grade 7 that are solemnities in their own right. */
    private val solemnityKeys = setOf(
        "Christmas", "Epiphany", "Easter", "Ascension", "Pentecost", "Trinity", "CorpusChristi",
    )

    /** Days of grade 5–7 that are kept even though they are not feasts of saints or mysteries. */
    private val keptSundays = setOf(
        "Advent1", "Advent3", "PalmSun", "Easter2", "HolyFamily", "BaptismLord",
    )

    private val skipped = Regex(
        "^(OrdSunday\\d+|Christmas2|Advent[24]|Lent\\d|Easter[3-7]|" +
            "(Mon|Tue|Wed)HolyWeek|(Mon|Tue|Wed|Thu|Fri|Sat)OctaveEaster|HolyThursChrism)$",
    )

    /**
     * The Liturgical Feasts hub entry (content/feasts/<slug>.json) whose painting shows this
     * celebration, or null when the hub has none.
     */
    fun feastSlug(key: String): String? = feastSlugs[key]

    private val feastSlugs = mapOf(
        "MaryMotherOfGod" to "mary-mother-of-god",
        "Epiphany" to "epiphany",
        "BaptismLord" to "baptism-of-the-lord",
        "ConversionStPaul" to "conversion-of-saint-paul",
        "Presentation" to "presentation-of-the-lord",
        "ChairStPeter" to "chair-of-saint-peter",
        "AshWednesday" to "ash-wednesday",
        "StJoseph" to "joseph-spouse-of-mary",
        "Annunciation" to "annunciation",
        "PalmSun" to "palm-sunday",
        "HolyThurs" to "corpus-christi",
        "GoodFri" to "good-friday",
        "EasterVigil" to "easter",
        "Easter" to "easter",
        "StMarkEvangelist" to "mark-the-evangelist",
        "StsPhilipJames" to "philip-and-james",
        "StMatthiasAp" to "matthias",
        "Visitation" to "visitation",
        "Ascension" to "ascension",
        "Pentecost" to "pentecost",
        "Trinity" to "trinity-sunday",
        "CorpusChristi" to "corpus-christi",
        "SacredHeart" to "sacred-heart",
        "NativityJohnBaptist" to "nativity-of-john-the-baptist",
        "StsPeterPaulAp" to "sts-peter-and-paul",
        "StThomasAp" to "thomas-the-apostle",
        "InStThomasAp" to "thomas-the-apostle",
        "StJamesAp" to "james-the-greater",
        "StMaryMagdalene" to "mary-magdalene",
        "Transfiguration" to "transfiguration",
        "StLawrenceDeacon" to "lawrence",
        "Assumption" to "assumption-of-mary",
        "StBartholomewAp" to "bartholomew",
        "NativityVirginMary" to "nativity-of-mary",
        "ExaltationCross" to "exaltation-of-the-holy-cross",
        "StMatthewEvangelist" to "matthew",
        "StsArchangels" to "archangels",
        "StLukeEvangelist" to "luke-the-evangelist",
        "StSimonStJudeAp" to "simon-and-jude",
        "AllSaints" to "all-saints",
        "AllSouls" to "all-souls",
        "DedicationLateran" to "dedication-of-the-lateran-basilica",
        "DedicationStsPeterPaul" to "dedication-of-sts-peter-and-paul-basilicas",
        "ChristKing" to "christ-the-king",
        "StAndrewAp" to "andrew",
        "ImmaculateConception" to "immaculate-conception",
        "Christmas" to "christmas",
        "StStephenProtomartyr" to "stephen",
        "StJohnEvangelist" to "john",
        "HolyInnocents" to "holy-innocents",
        "HolyFamily" to "holy-family",
    )

    fun isMajor(key: String, rank: OrdoRank): Boolean = when {
        // India's own saints (calendar_in) are listed with the great feasts whenever they are kept.
        key.startsWith("In") && rank >= OrdoRank.COMMEMORATION -> true
        rank < OrdoRank.FEAST -> false
        key in keptSundays -> true
        skipped.matches(key) -> false
        else -> true
    }

    suspend fun year(
        year: Int,
        profile: OrdoProfile,
        language: String,
        includeMemorials: Boolean,
    ): List<FeastCalendarEntry> {
        if (year !in years) return emptyList()
        val cacheKey = "$year|$profile|$language|$includeMemorials"
        cache[cacheKey]?.let { return it }
        val entries = mutableListOf<FeastCalendarEntry>()
        var date = LocalDate(year, 1, 1)
        while (date.year == year) {
            val day = OrdoCalendar.day(date, profile, language)
            day?.celebrations?.forEach { c ->
                // The Saturday memorial of Our Lady falls on almost every free Saturday; it would crowd the list.
                val keep = isMajor(c.key, c.rank) ||
                    (includeMemorials && !c.key.startsWith("SatMemBVM") &&
                        (c.rank == OrdoRank.MEMORIAL || c.rank == OrdoRank.OPTIONAL_MEMORIAL))
                if (keep) {
                    entries += FeastCalendarEntry(
                        date = date,
                        key = c.key,
                        name = c.name,
                        rank = c.rank,
                        color = c.colors.firstOrNull() ?: "white",
                        isSolemnity = c.rank == OrdoRank.SOLEMNITY || c.key in solemnityKeys,
                    )
                }
            }
            date = date.plus(DatePeriod(days = 1))
        }
        // Highest rank first within a day (e.g. Holy Thursday before a displaced memorial).
        return entries.sortedWith(compareBy<FeastCalendarEntry> { it.date }.thenByDescending { it.rank.ordinal })
            .also { cache[cacheKey] = it }
    }

    // A year is ~50–250 rows; keeping the ones already built makes flipping back and forth instant.
    private val cache = mutableMapOf<String, List<FeastCalendarEntry>>()
}

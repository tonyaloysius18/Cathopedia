package com.ynotlabs.cathopedia.pilgrimage

import com.ynotlabs.cathopedia.model.ContentType
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** A page of the app attached to a pilgrimage. [name] is kept as shown when it was picked. */
@Serializable
data class PilgrimLink(val kind: String, val id: String, val name: String) {
    /** The holy place it opens, or null for a prayer. */
    val place: ContentType? get() = PLACE_TYPES.find { it.tag == kind }

    companion object {
        const val PRAYER = "prayer"
        const val STATIONS = "stations"
        const val CONFESSION = "confession"
        val PLACE_TYPES = listOf(ContentType.CHURCH, ContentType.APPARITION, ContentType.MIRACLE)
        private val KINDS = PLACE_TYPES.map { it.tag } + PRAYER + STATIONS + CONFESSION

        fun isKnown(kind: String) = kind in KINDS
    }
}

/** One thing on the programme of day [day], counted from 1. [time] is "HH:MM". */
@Serializable
data class PilgrimStop(
    val id: String,
    val day: Int,
    val title: String,
    val time: String? = null,
    val note: String = "",
    val link: PilgrimLink? = null,
)

@Serializable
data class PackingItem(val id: String, val name: String, val packed: Boolean = false)

/** A pilgrimage and its programme. Days are counted from the start, so moving the dates moves the whole programme. */
@Serializable
data class Pilgrimage(
    val id: String,
    val name: String,
    val start: LocalDate,
    val days: Int,
    /** The holy place in the app it goes to, if it is one. */
    val place: PilgrimLink? = null,
    /** Where to look for a Mass when [place] does not say it: the town the reader typed. */
    val town: String = "",
    val stops: List<PilgrimStop> = emptyList(),
    val packing: List<PackingItem> = emptyList(),
    /** The reader's own notes. Never part of a shared copy. */
    val notes: String = "",
    /** The novena being prayed to prepare for it, as a prayer slug. */
    val novena: String? = null,
    /** The pilgrimage group this plan is shared with, when its owner made one (see groups/Groups.kt). */
    val groupId: String? = null,
) {
    val end: LocalDate get() = dateOf(days)

    fun dateOf(day: Int): LocalDate = start.plus(DatePeriod(days = day - 1))

    /** Which day it is on [date]: below 1 before it begins, above [days] once it is over. */
    fun dayOn(date: LocalDate): Int = (date.toEpochDays() - start.toEpochDays()).toInt() + 1

    fun isOver(today: LocalDate): Boolean = today > end

    /** The programme of [day]: timed stops in order, then the others as they were added. */
    fun programme(day: Int): List<PilgrimStop> = stops.filter { it.day == day }.sortedBy { it.time ?: "99" }

    /** New dates. Stops on days that no longer exist move to the last day rather than being lost. */
    fun withDates(start: LocalDate, days: Int): Pilgrimage {
        val length = days.coerceIn(1, MAX_DAYS)
        return copy(start = start, days = length, stops = stops.map { if (it.day > length) it.copy(day = length) else it })
    }

    fun withStop(stop: PilgrimStop): Pilgrimage =
        copy(stops = if (stops.any { it.id == stop.id }) stops.map { if (it.id == stop.id) stop else it } else stops + stop)

    companion object {
        const val MAX_DAYS = 60
        const val MAX_NAME = 80
        const val MAX_NOTE = 500
        const val MAX_NOTES = 2000
    }
}

/** A plan sent to someone else, as a file they open in their own app. */
@Serializable
private data class SharedPlan(val app: String = "", val format: Int = 0, val pilgrimage: Pilgrimage)

object PilgrimagePlans {
    private const val APP = "cathopedia-pilgrimage"
    private const val FORMAT = 1
    private const val MAX_ITEMS = 300
    private val TIME = Regex("([01][0-9]|2[0-3]):[0-5][0-9]")
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(plan: Pilgrimage): String = json.encodeToString(plan)

    fun decode(text: String): Pilgrimage? = runCatching { json.decodeFromString<Pilgrimage>(text) }.getOrNull()

    /** The programme and the packing list, without the private notes, the novena or what is already packed. */
    fun toShare(plan: Pilgrimage): String = json.encodeToString(
        SharedPlan(
            APP, FORMAT,
            plan.copy(notes = "", novena = null, groupId = null, packing = plan.packing.map { it.copy(packed = false) }),
        ),
    )

    /**
     * Reads a plan someone sent, as a new pilgrimage called [id], or null if it is not one. The file
     * can come from anywhere, so everything in it is cut to what the app itself would let a reader enter.
     */
    fun fromShared(text: String, id: String): Pilgrimage? {
        val file = runCatching { json.decodeFromString<SharedPlan>(text) }.getOrNull() ?: return null
        if (file.app != APP || file.format !in 1..FORMAT) return null
        val plan = file.pilgrimage
        val name = plan.name.line(Pilgrimage.MAX_NAME)
        if (name.isEmpty() || plan.start.year !in 2000..2200) return null
        val days = plan.days.coerceIn(1, Pilgrimage.MAX_DAYS)
        return Pilgrimage(
            id = id,
            name = name,
            start = plan.start,
            days = days,
            place = plan.place?.checked()?.takeIf { it.place != null },
            town = plan.town.line(Pilgrimage.MAX_NAME),
            stops = plan.stops.take(MAX_ITEMS).mapIndexedNotNull { index, stop ->
                val title = stop.title.line(Pilgrimage.MAX_NAME)
                if (title.isEmpty()) null else PilgrimStop(
                    id = "$id-s$index",
                    day = stop.day.coerceIn(1, days),
                    title = title,
                    time = stop.time?.takeIf(TIME::matches),
                    note = stop.note.trim().take(Pilgrimage.MAX_NOTE),
                    link = stop.link?.checked(),
                )
            },
            packing = plan.packing.take(MAX_ITEMS).mapIndexedNotNull { index, item ->
                item.name.line(Pilgrimage.MAX_NAME).takeIf { it.isNotEmpty() }?.let { PackingItem("$id-p$index", it) }
            },
        )
    }

    private fun PilgrimLink.checked(): PilgrimLink? =
        if (!PilgrimLink.isKnown(kind) || id.length > 100) null else copy(name = name.line(Pilgrimage.MAX_NAME))

    private fun String.line(max: Int) = replace(Regex("\\s+"), " ").trim().take(max)
}

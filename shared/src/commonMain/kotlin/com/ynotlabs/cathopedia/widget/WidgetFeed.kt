package com.ynotlabs.cathopedia.widget

import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.Strings
import com.ynotlabs.cathopedia.i18n.stringsFor
import com.ynotlabs.cathopedia.liturgical.DailyReadingsCalendar
import com.ynotlabs.cathopedia.liturgical.LectionaryKind
import com.ynotlabs.cathopedia.liturgical.LiturgicalSeason
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.liturgical.LiturgicalColorOfDay
import com.ynotlabs.cathopedia.liturgical.OrdoCalendar
import com.ynotlabs.cathopedia.liturgical.OrdoProfile
import com.ynotlabs.cathopedia.liturgical.fullBookNameCitation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** One day on the home screen widget, already in the reader's language. */
@Serializable
data class WidgetDay(
    /** ISO date, e.g. "2026-12-17". */
    val date: String,
    /** The weekday and season, e.g. "Friday · Advent". The phone already shows the date. */
    val label: String,
    val title: String,
    /** Saints of the day, when there are any the title does not already name. */
    val saints: String = "",
    /** The Gospel of the day's Mass, e.g. "Matthew 1:1–17". */
    val gospel: String = "",
    /** The Gospel's opening verse; blank where no public-domain Bible exists in the language. */
    val verse: String = "",
    /** A LiturgicalColor name: GREEN, VIOLET, RED, ROSE, WHITE or GOLD. */
    val color: String,
)

/** What the widgets read: the days ahead, plus the line shown once they have run out. */
@Serializable
data class WidgetFeed(val refresh: String, val days: List<WidgetDay>)

/**
 * Feeds the Android and iOS home screen widgets. Widgets run outside the app and cannot open its
 * database, so whenever the app opens it writes the next [DAYS] days for them to read. They turn
 * over at midnight on their own and keep working offline until the days run out.
 */
object WidgetPublisher {
    const val DAYS = 90

    /** Stores the feed and redraws the widgets. Set by each platform's entry point. */
    var publish: ((String) -> Unit)? = null

    private val json = Json { encodeDefaults = true }

    suspend fun refresh(repository: CathopediaRepository, language: String) {
        val target = publish ?: return
        val feed = build(repository, language, LiturgicalCalendar.today())
        if (feed.days.isNotEmpty()) target(json.encodeToString(feed))
    }

    suspend fun build(repository: CathopediaRepository, language: String, from: LocalDate, count: Int = DAYS): WidgetFeed =
        withContext(Dispatchers.Default) {
            repository.ensureContentLoaded()
            val text = repository.resolveHubStringsWithPrefix("screen.", language)
            val profile = OrdoProfile.fromPreference(repository.getPreference("ordo_profile"), language)
            val strings = stringsFor(language)
            val days = (0 until count).mapNotNull { offset ->
                val date = from.plus(DatePeriod(days = offset))
                val day = OrdoCalendar.day(date, profile, language) ?: return@mapNotNull null
                val title = day.principal?.name ?: return@mapNotNull null
                val month = date.month.ordinal + 1
                val feastDay = "${month.toString().padStart(2, '0')}-${date.day.toString().padStart(2, '0')}"
                val gospel = OrdoCalendar.readings(day)?.readings
                    ?.firstOrNull { it.kind == LectionaryKind.GOSPEL }?.options
                    ?.let { options -> options.firstOrNull { !it.short } ?: options.firstOrNull() }?.citation
                WidgetDay(
                    date = date.toString(),
                    label = listOf(
                        text["screen.widget.weekday.${date.dayOfWeek.isoDayNumber}"].orEmpty(),
                        seasonName(LiturgicalCalendar.liturgicalDayFor(date).season, strings),
                    ).filter(String::isNotEmpty).joinToString(" · "),
                    title = title,
                    saints = repository.saintsByFeastDay(feastDay, language).map { it.name }
                        .filterNot { title.contains(it, ignoreCase = true) }.take(2).joinToString(" · "),
                    gospel = gospel?.let { fullBookNameCitation(it, language) }.orEmpty(),
                    verse = DailyReadingsCalendar.readingsFor(date, language, profile)?.featuredVerse?.text.orEmpty(),
                    color = LiturgicalColorOfDay.forDate(date, profile).name,
                )
            }
            WidgetFeed(refresh = text["screen.widget.refresh"].orEmpty(), days = days)
        }
}

private fun seasonName(season: LiturgicalSeason, s: Strings): String = when (season) {
    LiturgicalSeason.ADVENT -> s.seasonAdvent
    LiturgicalSeason.CHRISTMAS -> s.seasonChristmas
    LiturgicalSeason.ORDINARY_TIME -> s.seasonOrdinaryTime
    LiturgicalSeason.LENT -> s.seasonLent
    LiturgicalSeason.EASTER -> s.seasonEaster
}

/** A page asked for from outside the app (a widget or reminder tap); the app opens it once the splash is over. */
object LaunchLink {
    const val MASS = "mass"
    const val INTENTIONS = "intentions"
    const val ROSARY = "rosary"
    const val STATIONS = "stations"
    const val BIBLE_PLANS = "bible_plans"
    private const val PRAYER = "prayer/"
    private const val FEAST = "feast/"
    private const val PILGRIMAGE = "pilgrimage/"
    val pending = MutableStateFlow<String?>(null)

    fun prayer(slug: String) = PRAYER + slug

    fun prayerSlug(link: String): String? = if (link.startsWith(PRAYER)) link.removePrefix(PRAYER) else null

    fun feast(id: String) = FEAST + id

    fun feastId(link: String): String? = if (link.startsWith(FEAST)) link.removePrefix(FEAST) else null

    fun pilgrimage(id: String) = PILGRIMAGE + id

    fun pilgrimageId(link: String): String? = if (link.startsWith(PILGRIMAGE)) link.removePrefix(PILGRIMAGE) else null

    private const val JOIN = "join/"

    /** A pilgrimage group invite. */
    fun join(code: String) = JOIN + code

    fun joinCode(link: String): String? = if (link.startsWith(JOIN)) link.removePrefix(JOIN) else null

    fun open(target: String?) {
        if (target != null) pending.value = target
    }
}

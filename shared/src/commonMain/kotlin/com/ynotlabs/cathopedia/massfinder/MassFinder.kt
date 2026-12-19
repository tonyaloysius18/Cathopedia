package com.ynotlabs.cathopedia.massfinder

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoPoint(val latitude: Double, val longitude: Double) {
    /**
     * The point to about a kilometre (two decimals), which is all that is ever sent to the
     * map services: they see the neighbourhood, never the person's exact spot.
     */
    fun coarse(): GeoPoint = GeoPoint(round(latitude * 100) / 100, round(longitude * 100) / 100)

    fun distanceKmTo(other: GeoPoint): Double {
        val r = 6371.0
        val dLat = (other.latitude - latitude).toRadians()
        val dLon = (other.longitude - longitude).toRadians()
        val a = sin(dLat / 2).pow(2) + cos(latitude.toRadians()) * cos(other.latitude.toRadians()) * sin(dLon / 2).pow(2)
        return 2 * r * asin(sqrt(a))
    }

    private fun Double.toRadians() = this * kotlin.math.PI / 180
}

/** Where the search is centred: a typed town, or the phone's location. */
data class FinderPlace(
    val point: GeoPoint,
    val label: String?,
    val countryCode: String?,
    val postcode: String?,
    val city: String?,
)

/** A Catholic church from OpenStreetMap (© OpenStreetMap contributors, ODbL). */
data class NearbyChurch(
    val id: String,
    val name: String?,
    val point: GeoPoint,
    val distanceKm: Double,
    val address: String?,
    val postcode: String?,
    val city: String?,
    val website: String?,
    /** OpenStreetMap's own "service_times" tag, as the mapper wrote it ("Su 10:00; Sa 18:30"). */
    val serviceTimes: String?,
)

/** A town offered in the drop-down while the user types. */
data class PlaceSuggestion(val name: String, val detail: String?, val place: FinderPlace)

sealed interface FinderResult {
    /** [mapUnavailable]: the church map could not be reached; the Mass-times links still work. */
    data class Found(val place: FinderPlace, val churches: List<NearbyChurch>, val mapUnavailable: Boolean = false) : FinderResult
    data object PlaceNotFound : FinderResult
    data object Offline : FinderResult
}

/**
 * The Mass finder uses only open data and plain links, so it needs nobody's permission:
 *  - towns are looked up with OpenStreetMap's Nominatim, and churches come from the Overpass API
 *    (both free, with credit to OpenStreetMap; Nominatim asks apps to name themselves and to
 *    search only when the user asks, never as they type);
 *  - the drop-down of towns while typing comes from Komoot's Photon, an OpenStreetMap geocoder
 *    built for search-as-you-type (free, fair use: the screen waits for a pause in typing);
 *  - the Mass times themselves stay on MessesInfo, MassTimes and weekdaymasses.org.uk, which the
 *    app opens in the browser at the right place rather than copying their listings.
 */
object MassFinder {
    private const val USER_AGENT = "Cathopedia/0.1 (+https://github.com/tonyaloysius18/Cathopedia)"
    private const val NOMINATIM = "https://nominatim.openstreetmap.org"
    private const val PHOTON = "https://photon.komoot.io/api/"
    /** Photon names places in these languages; anything else gets the local names. */
    private val PHOTON_LANGUAGES = setOf("en", "de", "fr", "it")
    private val TOWN_KINDS = setOf(
        "city", "town", "village", "hamlet", "municipality", "suburb", "borough", "quarter", "neighbourhood", "locality",
    )
    /** The main server is often full, so each search falls back to the public mirrors in turn. */
    private val OVERPASS = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.openstreetmap.fr/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
        "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
    )
    private const val MAX_CHURCHES = 40

    private val json = Json { ignoreUnknownKeys = true }

    /** Catholic churches of every rite, including the Eastern Catholic Churches (Syro-Malabar and others). */
    private const val CATHOLIC_DENOMINATIONS =
        "^(catholic|roman_catholic|latin_catholic|.*greek_catholic|maronite|syro[-_]?malabar|syro[-_]?malankara|" +
            "chaldean(_catholic)?|melkite|armenian_catholic|coptic_catholic|ethiopian_catholic|eritrean_catholic|syriac_catholic)$"

    suspend fun searchTown(query: String, language: String): FinderResult {
        val body = get(
            URLBuilder("$NOMINATIM/search").apply {
                parameters.append("q", query.trim())
                parameters.append("format", "jsonv2")
                parameters.append("addressdetails", "1")
                parameters.append("limit", "1")
                parameters.append("accept-language", language)
            }.buildString(),
        ) ?: return FinderResult.Offline
        val first = runCatching { json.parseToJsonElement(body).jsonArray.firstOrNull()?.jsonObject }.getOrNull()
            ?: return FinderResult.PlaceNotFound
        val place = placeFrom(first) ?: return FinderResult.PlaceNotFound
        return churchesAround(place, exact = place.point)
    }

    /** Towns that start like [query], for the drop-down under the search field. Empty when offline. */
    suspend fun suggestTowns(query: String, language: String): List<PlaceSuggestion> {
        val body = get(
            URLBuilder(PHOTON).apply {
                parameters.append("q", query.trim())
                parameters.append("limit", "12")
                parameters.append("osm_tag", "place")
                if (language in PHOTON_LANGUAGES) parameters.append("lang", language)
            }.buildString(),
        ) ?: return emptyList()
        return runCatching { parsePhoton(body) }.getOrDefault(emptyList())
    }

    internal fun parsePhoton(body: String): List<PlaceSuggestion> {
        val features = json.parseToJsonElement(body).jsonObject["features"] as? JsonArray ?: return emptyList()
        return features.mapNotNull { feature ->
            val obj = feature.jsonObject
            val props = obj["properties"]?.jsonObject ?: return@mapNotNull null
            fun prop(key: String) = props[key]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
            if (prop("osm_key") != "place" || prop("osm_value") !in TOWN_KINDS) return@mapNotNull null
            val name = prop("name") ?: return@mapNotNull null
            val coords = obj["geometry"]?.jsonObject?.get("coordinates") as? JsonArray ?: return@mapNotNull null
            val lon = coords.getOrNull(0)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            val lat = coords.getOrNull(1)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            // A suburb is shown with its city ("Saint-Cyprien, Toulouse"), so it isn't mistaken for a town.
            val city = prop("city")?.takeIf { it != name }
            val detail = listOfNotNull(city, prop("state"), prop("country")).distinct().joinToString(", ").ifBlank { null }
            val country = prop("country")
            PlaceSuggestion(
                name = name,
                detail = detail,
                place = FinderPlace(
                    point = GeoPoint(lat, lon),
                    label = listOfNotNull(name, country).distinct().joinToString(", "),
                    countryCode = prop("countrycode")?.lowercase(),
                    postcode = prop("postcode")?.substringBefore(';')?.trim(),
                    city = city ?: name,
                ),
            )
        }
            .distinctBy { Triple(it.name, it.detail, it.place.countryCode) }
            .take(6)
    }

    /** A town picked from the drop-down: no second lookup, straight to the churches. */
    suspend fun searchPlace(place: FinderPlace): FinderResult = churchesAround(place, exact = place.point)

    /** [exact] stays on the phone: it only measures distances. The services get [GeoPoint.coarse]. */
    suspend fun searchNear(exact: GeoPoint, language: String): FinderResult {
        val coarse = exact.coarse()
        val body = get(
            URLBuilder("$NOMINATIM/reverse").apply {
                parameters.append("lat", coarse.latitude.toString())
                parameters.append("lon", coarse.longitude.toString())
                parameters.append("format", "jsonv2")
                parameters.append("addressdetails", "1")
                parameters.append("zoom", "14")
                parameters.append("accept-language", language)
            }.buildString(),
        )
        val found = body?.let { runCatching { placeFrom(json.parseToJsonElement(it).jsonObject) }.getOrNull() }
        val place = (found ?: FinderPlace(coarse, null, null, null, null)).copy(point = coarse)
        return churchesAround(place, exact = exact)
    }

    private suspend fun churchesAround(place: FinderPlace, exact: GeoPoint): FinderResult {
        // Look close first; widen once for the countryside, where the nearest church can be far.
        for (radius in listOf(5_000, 20_000)) {
            val churches = overpass(place.point, radius, exact)
                ?: return FinderResult.Found(place, emptyList(), mapUnavailable = true)
            if (churches.isNotEmpty() || radius == 20_000) {
                return FinderResult.Found(place, churches)
            }
        }
        return FinderResult.Found(place, emptyList())
    }

    private suspend fun overpass(centre: GeoPoint, radius: Int, exact: GeoPoint): List<NearbyChurch>? {
        val query = """
            [out:json][timeout:25];
            nwr["amenity"="place_of_worship"]["religion"="christian"]["denomination"~"$CATHOLIC_DENOMINATIONS"](around:$radius,${centre.latitude},${centre.longitude});
            out center tags;
        """.trimIndent()
        for (server in OVERPASS) {
            val body = withContext(Dispatchers.IO) {
                runCatching {
                    val client = client()
                    try {
                        val response = client.submitForm(server, parameters { append("data", query) }) {
                            header("User-Agent", USER_AGENT)
                        }
                        if (response.status.isSuccess()) response.bodyAsText() else null
                    } finally {
                        client.close()
                    }
                }.getOrNull()
            } ?: continue
            // A busy server can answer 200 with an error page instead of JSON; try the next one.
            runCatching { parseOverpass(body, exact) }.getOrNull()?.let { return it }
        }
        return null
    }

    internal fun parseOverpass(body: String, from: GeoPoint): List<NearbyChurch> {
        val elements = json.parseToJsonElement(body).jsonObject["elements"] as? JsonArray ?: error("Overpass sent no results")
        return elements.mapNotNull { element ->
            val obj = element.jsonObject
            val centre = obj["center"]?.jsonObject ?: obj
            val lat = centre["lat"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            val lon = centre["lon"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            val tags = obj["tags"]?.jsonObject ?: JsonObject(emptyMap())
            fun tag(key: String) = tags[key]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
            val point = GeoPoint(lat, lon)
            val street = listOfNotNull(tag("addr:housenumber"), tag("addr:street")).joinToString(" ").ifBlank { null }
            val city = tag("addr:city")
            val postcode = tag("addr:postcode")
            NearbyChurch(
                id = "${obj["type"]?.jsonPrimitive?.contentOrNull}/${obj["id"]?.jsonPrimitive?.contentOrNull}",
                name = tag("name"),
                point = point,
                distanceKm = from.distanceKmTo(point),
                address = listOfNotNull(street, listOfNotNull(postcode, city).joinToString(" ").ifBlank { null })
                    .joinToString(", ").ifBlank { null },
                postcode = postcode,
                city = city,
                website = (tag("website") ?: tag("contact:website") ?: tag("url"))?.let(::normaliseWebsite),
                serviceTimes = tag("service_times"),
            )
        }
            .distinctBy { it.id }
            // Named churches first among equals: an unnamed pin is less use to someone looking for Mass.
            .sortedWith(compareBy({ it.distanceKm }, { it.name == null }))
            .take(MAX_CHURCHES)
    }

    private fun placeFrom(obj: JsonObject): FinderPlace? {
        val lat = obj["lat"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull() ?: return null
        val lon = obj["lon"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull() ?: return null
        val address = obj["address"]?.jsonObject
        fun part(key: String) = address?.get(key)?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        val city = part("city") ?: part("town") ?: part("village") ?: part("municipality") ?: part("suburb")
        val label = listOfNotNull(city ?: obj["name"]?.jsonPrimitive?.contentOrNull, part("country"))
            .distinct().joinToString(", ").ifBlank { null }
        return FinderPlace(GeoPoint(lat, lon), label, part("country_code")?.lowercase(), part("postcode"), city)
    }

    private fun normaliseWebsite(raw: String): String? {
        val url = raw.substringBefore(';').trim()
        if (url.isEmpty()) return null
        return if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    }

    private suspend fun get(url: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val client = client()
            try {
                val response = client.get(url) { header("User-Agent", USER_AGENT) }
                if (response.status.isSuccess()) response.bodyAsText() else null
            } finally {
                client.close()
            }
        }.getOrNull()
    }

    private fun client() = HttpClient { install(HttpTimeout) { requestTimeoutMillis = 20_000 } }

    // ---- Links to the Mass-times websites: opened in the browser, never copied into the app. ----

    /** Worldwide; opens its map at the point, sorted by the next Masses. */
    fun massTimesUrl(point: GeoPoint): String = URLBuilder("https://masstimes.org/map").apply {
        parameters.append("lat", point.coarse3().latitude.toString())
        parameters.append("lng", point.coarse3().longitude.toString())
    }.buildString()

    /** Great Britain first, with some listings abroad; its map opens at the point. */
    fun weekdayMassesUrl(point: GeoPoint): String = URLBuilder("https://weekdaymasses.org.uk/en/map").apply {
        parameters.append("lat", point.coarse3().latitude.toString())
        parameters.append("lon", point.coarse3().longitude.toString())
        parameters.append("zoom", "14")
    }.buildString()

    /**
     * The French bishops' MessesInfo, for France and its overseas departments. A postcode gives
     * one clear list; a town name alone can match several départements.
     */
    fun messesInfoUrl(postcode: String?, city: String?): String? {
        val term = postcode?.takeIf { it.isNotBlank() } ?: city?.takeIf { it.isNotBlank() } ?: return null
        return "https://messes.info/horaires/" + term.encodeURLPathPart()
    }

    /** France, Monaco and the overseas departments and territories are all on MessesInfo. */
    val messesInfoCountries = setOf("fr", "mc", "gp", "mq", "gf", "re", "yt", "pm", "wf", "pf", "nc")

    private fun GeoPoint.coarse3() = GeoPoint(round(latitude * 1000) / 1000, round(longitude * 1000) / 1000)
}

package com.biplov.skymere.data

import com.biplov.skymere.art.City
import com.biplov.skymere.art.Facts
import com.biplov.skymere.art.Look
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A real place. [id] is the place search's own number, [region] and [country] are for telling namesakes apart.
 * [scene] is which of its [Look.SCENES] scenes is shown. A place that was added [early], when there was only one, starts with the look it always had.
 */
data class Place(val id: Long, val name: String, val region: String, val country: String, val lat: Double, val lon: Double, val population: Int = 0, val facts: Facts? = null, val scene: Int = 0, val early: Boolean = false, val shownWhere: String = "") {
    /** "Ladakh, India", without repeating the name. */
    val where get() = shownWhere.ifEmpty { listOf(region, country).filter { it.isNotBlank() && it != name }.distinct().joinToString(", ") }

    /** The city with a landmark this place belongs to, if it is near one. */
    val city: City? get() = near?.city
    private val near get() = FAMOUS.filter { it.place.kmTo(this) <= it.reachKm }.minByOrNull { it.place.kmTo(this) }
    /** The same place always gives the same number, clear of those of the cities. */
    private val number get() = 1000 + Math.floorMod((lat * 100).toInt() * 73856093 xor (lon * 100).toInt() * 19349663, 1_000_000)
    /** Chooses the picture. A city with a landmark has its own only in its first scene. */
    val seed: Int get() = if (scene > 0) number + scene * 104_729 else city?.seed ?: number

    /** How the land here is drawn, from what is known about it. Null for the own picture of a city with a landmark, and for the lake, which suits some places. */
    val look: Look? get() {
        if (id == NOWHERE.id) return null
        val near = near; if (near != null && scene == 0) return null
        val f = facts ?: near?.place?.facts ?: Facts.guess(lat); val always = if (near == null) Look.of(number, country, region, population, f) else null
        val settled = early || always == null; if (settled && scene == 0) return always
        return Look.of(seed, country, region, population, f, Look.landmarks(number, country, region, population, f, settled, always.takeIf { early })[scene], alone = scene % 2 == 1)
    }

    fun kmTo(b: Place): Double {
        val r = PI / 180; val a = sin((b.lat - lat) * r / 2).pow(2) + cos(lat * r) * cos(b.lat * r) * sin((b.lon - lon) * r / 2).pow(2)
        return 12742 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }

    fun toJson(): JSONObject = JSONObject().put("id", id).put("name", name).put("region", region).put("country", country).put("lat", lat).put("lon", lon).put("population", population)
        .put("scene", scene).also { o -> if (shownWhere.isNotEmpty()) o.put("shownWhere", shownWhere); if (early) o.put("early", true); facts?.let { o.put("facts", JSONArray(listOf(it.height, it.peak, it.sea, it.rain, it.cold, it.warm))) } }

    companion object {
        fun fromJson(o: JSONObject) = Place(o.getLong("id"), o.getString("name"), o.optString("region"), o.optString("country"), o.getDouble("lat"), o.getDouble("lon"), o.optInt("population"),
            o.optJSONArray("facts")?.takeIf { it.length() == 6 }?.let { Facts(it.getInt(0), it.getInt(1), it.getInt(2), it.getInt(3), it.getInt(4), it.getInt(5)) },
            o.optInt("scene").coerceIn(0, Look.SCENES - 1), early = !o.has("scene") || o.optBoolean("early"), shownWhere = o.optString("shownWhere"))

        /** Stands in while the first city is being looked for. */
        val NOWHERE = Place(-1, "مدينتك", "", "", 0.0, 0.0)

        /** Reads the answer of Open-Meteo's place search. No match arrives as an answer without a list. */
        fun fromSearch(text: String): List<Place> {
            val list = JSONObject(text).optJSONArray("results") ?: JSONArray()
            return (0 until list.length()).map { list.getJSONObject(it) }.map { Place(it.getLong("id"), it.getString("name"), it.optString("admin1"), land(it.optString("country"), it.optString("country_code")), it.getDouble("latitude"), it.getDouble("longitude"), it.optInt("population")) }.distinctBy { it.id }
        }

        /** Places such as Greenland arrive without a country, only with its code. */
        private fun land(country: String, code: String) = Look.usual(country.ifBlank { if (!code.matches(Regex("[A-Z]{2}"))) "" else Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.ENGLISH).takeIf { it != code }.orEmpty() })

        /** Well-known cities the typed text begins to spell, under any of their names. The place search misses some: "Bangalore" only finds a suburb in Pakistan. */
        fun famous(typed: String): List<Place> { val t = plain(typed); return if (t.length < 2) emptyList() else FAMOUS.filter { f -> (f.others.toList() + f.place.name).any { plain(it).startsWith(t) } }.map { it.place } }

        private fun plain(s: String) = Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
    }
}

/** A city with a landmark, how far around its centre its picture is used, and its other names. */
class Famous(val city: City, val reachKm: Double, val place: Place, vararg val others: String)

val FAMOUS = listOf(
    // Its number is our own, below zero like those of places known only by position.
    Famous(City.SHARURAH, 25.0, Place(-100, "شرورة", "Najran Region", "Saudi Arabia", 17.48333, 47.11667, 100199, Facts(720, 800, 0, 60, 20, 34), shownWhere = "نجران، السعودية"), "Sharurah", "Sharoura", "Sharora", "شرارة"),
    Famous(City.MUMBAI, 25.0, Place(1275339, "مومباي", "Maharashtra", "India", 19.07283, 72.88261, 12691836, Facts(8, 120, 7, 2669, 25, 30), shownWhere = "ماهاراشترا، الهند"), "Mumbai", "Bombay"),
    Famous(City.DELHI, 25.0, Place(1273294, "دلهي", "National Capital Territory of Delhi", "India", 28.65195, 77.23149, 11034555, Facts(231, 248, 0, 747, 14, 32), shownWhere = "الهند"), "Delhi", "New Delhi"),
    Famous(City.BANGALORE, 25.0, Place(1277333, "بنغالور", "Karnataka", "India", 12.97194, 77.59369, 8495492, Facts(918, 926, 0, 1035, 20, 27), shownWhere = "كارناتاكا، الهند"), "Bangalore", "Bengaluru"),
    Famous(City.KANDY, 10.0, Place(1241622, "كاندي", "Central Province", "Sri Lanka", 7.2906, 80.6336, 111701, Facts(499, 1129, 0, 2203, 23, 24), shownWhere = "سريلانكا"), "Kandy"),
    Famous(City.TOKYO, 25.0, Place(1850147, "طوكيو", "Tokyo", "Japan", 35.6895, 139.69171, 9733276, Facts(40, 123, 3, 1322, 5, 30), shownWhere = "اليابان"), "Tokyo"),
    Famous(City.KAWAGUCHIKO, 10.0, Place(7281819, "كاواغوتشيكو", "Yamanashi", "Japan", 35.48933, 138.68832, 26540, Facts(1007, 1833, 0, 1636, 0, 23), shownWhere = "ياماناشي، اليابان"), "Kawaguchiko", "Fujikawaguchiko", "Mount Fuji", "Fuji"),
    Famous(City.LONDON, 25.0, Place(2643743, "لندن", "England", "United Kingdom", 51.50853, -0.12574, 8961989, Facts(23, 147, 0, 613, 4, 20), shownWhere = "إنجلترا، المملكة المتحدة"), "London"),
    Famous(City.PARIS, 25.0, Place(2988507, "باريس", "Île-de-France", "France", 48.85341, 2.3488, 2138551, Facts(43, 171, 0, 763, 4, 23), shownWhere = "فرنسا"), "Paris"),
    Famous(City.NEW_YORK, 25.0, Place(5128581, "نيويورك", "New York", "United States", 40.71427, -74.00597, 8804190, Facts(51, 124, 5, 1122, -2, 26), shownWhere = "الولايات المتحدة"), "New York", "NYC", "Manhattan"),
    Famous(City.DUBAI, 25.0, Place(292223, "دبي", "Dubai", "United Arab Emirates", 25.07725, 55.30927, 3790000, Facts(27, 155, 3, 53, 19, 37), shownWhere = "الإمارات العربية المتحدة"), "Dubai"),
    Famous(City.SINGAPORE, 20.0, Place(1880252, "سنغافورة", "", "Singapore", 1.28967, 103.85007, 5638700, Facts(15, 60, 10, 2253, 26, 29), shownWhere = "سنغافورة"), "Singapore"),
    Famous(City.SYDNEY, 25.0, Place(2147714, "سيدني", "New South Wales", "Australia", -33.86785, 151.20732, 5638830, Facts(51, 149, 7, 1265, 11, 23), shownWhere = "نيو ساوث ويلز، أستراليا"), "Sydney"),
    Famous(City.SAN_FRANCISCO, 11.0, Place(5391959, "سان فرانسيسكو", "California", "United States", 37.77493, -122.41942, 827526, Facts(18, 235, 9, 520, 11, 18), shownWhere = "كاليفورنيا، الولايات المتحدة"), "San Francisco", "SF"),
    Famous(City.ROME, 20.0, Place(3169070, "روما", "Lazio", "Italy", 41.89193, 12.51133, 2318895, Facts(54, 429, 2, 1024, 9, 28), shownWhere = "لاتسيو، إيطاليا"), "Rome", "Roma"),
    Famous(City.ISTANBUL, 25.0, Place(745044, "إسطنبول", "Istanbul", "Türkiye", 41.01384, 28.94966, 15701602, Facts(32, 190, 8, 644, 5, 27), shownWhere = "تركيا"), "Istanbul"),
    Famous(City.CAIRO, 25.0, Place(360630, "القاهرة", "Cairo Governorate", "Egypt", 30.06263, 31.24967, 9606916, Facts(28, 344, 0, 9, 15, 32), shownWhere = "مصر"), "Cairo", "Giza"),
    Famous(City.RIO, 25.0, Place(3451190, "ريو دي جانيرو", "Rio de Janeiro", "Brazil", -22.90642, -43.18223, 6747815, Facts(12, 365, 6, 624, 20, 28), shownWhere = "البرازيل"), "Rio de Janeiro"),
    Famous(City.HONG_KONG, 25.0, Place(1819729, "هونغ كونغ", "", "Hong Kong", 22.27832, 114.17469, 7396076, Facts(16, 253, 9, 2030, 16, 28), shownWhere = "الصين"), "Hong Kong", "HK", "Kowloon"),
    Famous(City.BARCELONA, 15.0, Place(3128760, "برشلونة", "Catalonia", "Spain", 41.38879, 2.15899, 1686208, Facts(44, 464, 7, 913, 10, 26), shownWhere = "كتالونيا، إسبانيا"), "Barcelona"),
    Famous(City.KOLKATA, 25.0, Place(1275004, "كولكاتا", "West Bengal", "India", 22.56263, 88.36304, 4631392, Facts(11, 11, 2, 1858, 20, 31), shownWhere = "البنغال الغربية، الهند"), "Kolkata", "Calcutta"),
    Famous(City.CHENNAI, 25.0, Place(1264527, "تشيناي", "Tamil Nadu", "India", 13.08784, 80.27847, 4681087, Facts(15, 36, 8, 1706, 25, 31), shownWhere = "تاميل نادو، الهند"), "Chennai", "Madras"),
    Famous(City.HYDERABAD, 25.0, Place(1269843, "حيدر أباد", "Telangana", "India", 17.38405, 78.45636, 6993262, Facts(515, 649, 0, 840, 22, 31), shownWhere = "تيلانغانا، الهند"), "Hyderabad"),
    Famous(City.JAIPUR, 20.0, Place(1269515, "جايبور", "Rajasthan", "India", 26.91962, 75.78781, 3046163, Facts(438, 514, 0, 760, 15, 32), shownWhere = "راجستان، الهند"), "Jaipur"),
    Famous(City.AGRA, 15.0, Place(1279259, "أغرا", "Uttar Pradesh", "India", 27.18333, 78.01667, 1430055, Facts(170, 174, 0, 805, 14, 33), shownWhere = "أتر برديش، الهند"), "Agra", "Taj Mahal"),
    Famous(City.VARANASI, 15.0, Place(1253405, "فاراناسي", "Uttar Pradesh", "India", 25.31668, 83.01041, 1164404, Facts(84, 88, 0, 1269, 15, 33), shownWhere = "أتر برديش، الهند"), "Varanasi", "Banaras", "Benares", "Kashi"),
    Famous(City.AMRITSAR, 12.0, Place(1278710, "أمريتسار", "Punjab", "India", 31.62234, 74.87534, 1159227, Facts(246, 246, 0, 1149, 12, 31), shownWhere = "البنجاب، الهند"), "Amritsar"),
    Famous(City.LUCKNOW, 20.0, Place(1264733, "لكناو", "Uttar Pradesh", "India", 26.83928, 80.92313, 2472011, Facts(127, 133, 0, 834, 15, 33), shownWhere = "أتر برديش، الهند"), "Lucknow"),
    Famous(City.KOCHI, 20.0, Place(1273874, "كوتشي", "Kerala", "India", 9.93988, 76.26022, 633553, Facts(6, 110, 10, 2953, 26, 28), shownWhere = "كيرالا، الهند"), "Kochi", "Cochin"),
    Famous(City.UDAIPUR, 12.0, Place(1253986, "أودايبور", "Rajasthan", "India", 24.58584, 73.71346, 451100, Facts(567, 835, 0, 941, 18, 33), shownWhere = "راجستان، الهند"), "Udaipur"),
    Famous(City.PUNE, 20.0, Place(1259229, "بونه", "Maharashtra", "India", 18.51957, 73.85535, 3124458, Facts(555, 828, 0, 1242, 22, 31), shownWhere = "ماهاراشترا، الهند"), "Pune", "Poona"),
    Famous(City.AHMEDABAD, 20.0, Place(1279233, "أحمد آباد", "Gujarat", "India", 23.02579, 72.58727, 6357693, Facts(53, 82, 0, 946, 22, 34), shownWhere = "غوجارات، الهند"), "Ahmedabad"),
)

package com.biplov.skymere

import com.biplov.skymere.art.*
import com.biplov.skymere.data.*
import com.biplov.skymere.scene.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.util.zip.CRC32

/** The scenes a city can have, and that a city already added stays as it is. */
class CityScenesTest {
    private val tall = SceneLayout.of(1080, 2400, 2.625f)
    private val towns = (REAL + WORLD).distinctBy { it.name + it.country }

    /** Made from version 1.1.0. If this changes, so do the cities people have on their home screens. */
    @Test fun citiesAddedEarlierLookTheSame() {
        val words = CRC32(); val pictures = CRC32()
        for (q in towns) for (n in 0 until 40) { val seed = 1000 + n * 24_593; val look = Look.of(seed, q.country, q.region, q.people, q.facts); words.update("$look".toByteArray()); if (n < 4) pictures.update(drawLand(tall, seed, look).rgba) }
        assertEquals("their looks", 1711789716L, words.value); assertEquals("their pictures", 2041085336L, pictures.value)
    }

    private fun Look.old() = listOfNotNull(main, second).count { it in Look.TRADITIONAL }
    /** Every ordinary town has four scenes, all different. One of them has the landmark its region has long been known by, and about one town in four starts with that. */
    @Test fun scenesOfATownAreAllDifferent() {
        val pieces = HashSet<Piece?>()
        for (q in towns) {
            var first = 0; val many = 400
            for (n in 0 until many) {
                val seed = 1000 + n * 24_593; val four = Look.landmarks(seed, q.country, q.region, q.people, q.facts); assertEquals("${q.name} $four", Look.SCENES, four.filterNotNull().toSet().size); assertEquals(four, Look.landmarks(seed, q.country, q.region, q.people, q.facts))
                val looks = four.mapIndexed { i, p -> Look.of(seed + i * 104_729, q.country, q.region, q.people, q.facts, p, alone = i % 2 == 1)!! }; assertEquals(four, looks.map { it.main })
                for (l in looks) { assertTrue("${q.name} $l", l.old() <= 1); if (l.main !in Look.TRADITIONAL) assertEquals("${q.name} $l", 0, l.old()) }
                assertTrue("${q.name} $four", four.count { it in Look.TRADITIONAL } <= 1); if (four[0] in Look.TRADITIONAL) first++; pieces += four
                val before = Look.of(seed, q.country, q.region, q.people, q.facts); val later = Look.landmarks(seed, q.country, q.region, q.people, q.facts, settled = true, before = before); assertNull(later[0]); val new = later.drop(1)
                assertEquals("${q.name} $later", 3, new.filterNotNull().toSet().size); assertTrue("${q.name} $before $later", before?.main !in new || before == null); assertTrue(new.count { it in Look.TRADITIONAL } <= 1); if (before != null && before.old() > 0) assertEquals(0, new.count { it in Look.TRADITIONAL })
            }
            val some = (0 until many).any { n -> Look.landmarks(1000 + n * 24_593, q.country, q.region, q.people, q.facts).any { it in Look.TRADITIONAL } }
            if (some) assertTrue("${q.name}: $first of $many", first in many * 16 / 100..many * 34 / 100) else println("NONE ${q.name}, ${q.country}")
        }
        for (p in Piece.entries.filter { it >= Piece.BAZAAR_CLOCK }) assertTrue("$p never appears", p in pieces)
    }
    /** The new landmarks fit into every kind of picture and always come out the same. */
    @Test fun everyNewLandmarkCanBeDrawn() {
        val shapes = listOf(tall, SceneLayout.of(2400, 1080, 2.625f), SceneLayout.small(735, 268, 2.625f), SceneLayout.of(1080, 900, 2.625f, widget = true), SceneLayout.wallpaper(276, 614, .66f, Insets()))
        val coast = Facts(5, 60, 6, 1500, 18, 28)
        Piece.entries.filter { it >= Piece.BAZAAR_CLOCK }.parallelStream().forEach { p -> for (f in listOf(coast, coast.copy(peak = 900, sea = 0))) for (l in shapes) { val look = Look.of(5000, "India", "Kerala", 300_000, f, p)!!; val map = drawLand(l, 5000, look)
            assertArrayEquals("$p", map.rgba, drawLand(l, 5000, look).rgba); assertFalse("$p shows", map.rgba.contentEquals(drawLand(l, 5000, look.copy(main = null)).rgba)); assertTrue(landmarkX(l, 5000, look) in 0.0..l.w.toDouble()) } }
    }

    private val town = Place(77, "Margao", "Goa", "India", 15.27, 73.96, 87_650, Facts(10, 140, 5, 2900, 26, 29)); private val lake = Place(78, "Hallstatt", "Upper Austria", "Austria", 47.56, 13.65, 750, Facts(511, 2100, 0, 1700, -3, 17))
    private fun Place.all() = List(Look.SCENES) { copy(scene = it) }
    /** What was saved before there were several scenes starts with the look it had. */
    @Test fun aSavedCityKnowsItsScene() {
        for (p in town.all() + lake.all() + town.copy(scene = 3, early = true)) { val back = Place.fromJson(p.toJson()); assertEquals(p, back); assertEquals(p.look, back.look) }
        val old = Place.fromJson(town.toJson().apply { remove("scene") }); assertTrue(old.early); assertEquals(Look.of(old.seed, "India", "Goa", 87_650, town.facts!!), old.look); assertEquals(old, Place.fromJson(old.toJson()))
        assertEquals("a number from nowhere", 3, Place.fromJson(town.toJson().put("scene", 99)).scene)
        val looks = old.all().map { it.look!! }; assertEquals(4, looks.map { it.main }.toSet().size); assertEquals(4, old.all().map { it.seed }.toSet().size)
    }
    /** A city with a landmark of its own starts with that one, and a small place in the mountains with the lake. */
    @Test fun whatACityStartsWithStays() {
        for (f in FAMOUS) {
            val p = f.place.copy(name = "Near it", lat = f.place.lat + .02); assertNotNull(f.place.facts); assertEquals(f.city.seed, p.seed); assertNull(p.look)
            for (q in p.all().drop(1)) { assertNotNull("${f.city} ${q.scene}", q.look?.main); assertNull(City.of(q.seed)); assertFalse(sceneOf(q, null, 0).train) }
            assertEquals("${f.city}", 3, p.all().drop(1).map { it.look!!.main }.toSet().size); assertTrue(p.all().drop(1).count { it.look!!.old() > 0 } <= 1)
        }
        assertNull(lake.look); assertEquals(3, lake.all().drop(1).map { it.look!!.main }.toSet().size); assertNull(lake.copy(early = true).look); assertNull(Place.NOWHERE.copy(scene = 2).look)
    }
    /** Another scene shows everywhere the city does, and is still there the next time. */
    @Test fun widgetsAndWallpaperFollow() {
        val dir = java.nio.file.Files.createTempDirectory("scenes").toFile(); val queue = StandardTestDispatcher(); Dispatchers.setMain(queue)
        try {
            val text = read("mumbai"); fun model() = WeatherModel(Store(dir), Service { u -> if ("forecast" in u) text else throw ServiceException(Trouble.UNREACHABLE) }, { NOW }, queue).also { queue.scheduler.advanceUntilIdle() }
            val s = Store(dir); val other = town.copy(id = 79, name = "Ponda")
            s.save(Settings(welcomed = true, seen = Settings.NEWS)); val m = model(); m.open(town); m.open(other); m.open(town); s.widgets { mapOf(4 to town, 5 to other) }; s.save(Wall(town, true, true)); m.showScene(2); queue.scheduler.advanceUntilIdle()
            assertEquals(2, m.current?.scene); assertEquals(2, s.here()?.scene); assertEquals(listOf(2, 0), listOf(4, 5).map { s.widgets()[it]?.scene }); assertEquals(Wall(town.copy(scene = 2), true, true), s.wallpaper()); assertEquals(2, model().current?.scene)
            // Taps in quick succession end at the last one, and a city taken away and added again comes back as its widget has it.
            for (n in listOf(1, 3, 0, 1)) m.showScene(n); queue.scheduler.advanceUntilIdle(); assertEquals(listOf(1, 1, 1), listOf(m.current?.scene, s.widgets()[4]?.scene, s.wallpaper()?.place?.scene))
            m.remove(m.current!!); m.forgetRemoved(); queue.scheduler.advanceUntilIdle(); m.open(town); queue.scheduler.advanceUntilIdle(); assertEquals(1, m.current?.scene); assertEquals("a new widget takes it too", 1, s.known(town).scene)
        } finally { Dispatchers.resetMain(); dir.deleteRecursively() }
    }
    /** Files are written side by side, so an earlier tap may be saved after a later one. */
    @Test fun theLastTapCountsWhicheverIsSavedFirst() {
        val dir = java.nio.file.Files.createTempDirectory("taps").toFile(); val queue = StandardTestDispatcher(); Dispatchers.setMain(queue)
        val jobs = ArrayList<Runnable>(); val files = object : kotlinx.coroutines.CoroutineDispatcher() { override fun dispatch(context: kotlin.coroutines.CoroutineContext, block: Runnable) { jobs += block } }
        fun backwards() { queue.scheduler.advanceUntilIdle(); while (jobs.isNotEmpty()) { jobs.removeAt(jobs.lastIndex).run(); queue.scheduler.advanceUntilIdle() } }
        try {
            val s = Store(dir); s.save(Settings(welcomed = true, seen = Settings.NEWS)); s.save(listOf(town), town.id); s.widgets { mapOf(4 to town) }; s.save(Wall(town, false))
            val m = WeatherModel(s, Service { throw ServiceException(Trouble.UNREACHABLE) }, { NOW }, files); backwards(); assertEquals(town.id, m.current?.id)
            for (n in listOf(1, 3, 2)) m.showScene(n); assertTrue(jobs.size >= 3); backwards()
            assertEquals(listOf(2, 2, 2), listOf(s.here()?.scene, s.widgets()[4]?.scene, s.wallpaper()?.place?.scene))
        } finally { Dispatchers.resetMain(); dir.deleteRecursively() }
    }
}

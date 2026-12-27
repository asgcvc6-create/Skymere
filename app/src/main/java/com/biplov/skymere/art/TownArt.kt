package com.biplov.skymere.art

import com.biplov.skymere.art.Accent.GOLD
import com.biplov.skymere.art.Accent.GREEN
import com.biplov.skymere.art.Accent.PINK
import com.biplov.skymere.art.Accent.RED
import com.biplov.skymere.art.Mat.LANDMARK
import com.biplov.skymere.art.Mat.ROOF
import com.biplov.skymere.art.Mat.TREE
import com.biplov.skymere.art.Mat.WINDOW
import com.biplov.skymere.art.Mat.WIRE
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** What stands in everyday towns everywhere: clocks, stations, markets, bridges, old trees. */

private fun Brush.win(x: Double, y: Double, wide: Double = 1.8, high: Double = 2.6) = box(x, y, wide, high, if (r.next() < .8) WINDOW else ROOF, .3)
private fun Brush.arch(c: Double, y: Double, wide: Double, high: Double, m: Int = ROOF, t: Double = if (m == WINDOW) 1.0 else .08) { box(c - wide / 2, y, wide, high - wide / 2, m, t); disc(c, y + high - wide / 2, wide / 2 + .1, wide / 2 + .1, m, t, 0.0, true) }
private fun Brush.awning(c: Double, y: Double, wide: Double, hue: Double, high: Double = 3.0) = poly(c - wide / 2 at y, c + wide / 2 at y, c + wide * .42 at y + high, c - wide * .42 at y + high, m = LANDMARK, n = hue) { a, _ -> if (stripe(a - c + 60, .62)) .95 else .5 }
private fun Brush.clock(c: Double, y: Double, q: Double) { disc(c, y, q + .9, q + .9, LANDMARK, .5, GOLD); disc(c, y, q, q, WINDOW, 1.0); line(c, y, c, y + q * .75, ROOF, 0.0); line(c, y, c + q * .55, y - q * .2, ROOF, 0.0) }
private fun Brush.pennant(x: Double, y: Double, h: Double, hue: Double) { line(x, y, x, y + h, WIRE, .4); poly(x at y + h, x at y + h - 4.4, x + 7.4 at y + h - 5, x + 7.4 at y + h - 1, m = LANDMARK, t = .8, n = hue) }
private fun Brush.person(x: Double, y: Double, hue: Double) { box(x - .8, y, 1.7, 3.0, LANDMARK, .6, hue); disc(x, y + 3.9, .9, .9, ROOF, .2) }

/** The clock tower of an Indian bazaar, with shops under striped awnings at its foot. */
internal fun Brush.bazaarClock(x: Double) {
    val hue = doubleArrayOf(RED, GOLD, 0.0)[(r.next() * 3).toInt()]; val wall = if (hue == RED) .62 else .94; fun side(a: Double, e: Double) = if (a > x + e) wall * .58 else wall
    for (q in SIDES) { val c = x + q * 27.5; box(c - 15.0, 0.0, 30.0, 14.0, LANDMARK, GOLD) { a, _ -> if (a > c + 9 && q > 0) .54 else .82 }; box(c - 15.6, 13.4, 31.2, 1.4, LANDMARK, 1.0)
        for (i in -1..1) { val k = c + i * 9.4; box(k - 3.8, 0, 7.6, 7.4, ROOF, .1); box(k - 2.8, 2.6, 5.6, 3.4, WINDOW, 1.0); box(k - 3.8, 0, 7.6, 2.0, LANDMARK, .6, doubleArrayOf(RED, GREEN, GOLD)[i + 1]); awning(k, 6.6, 9.0, doubleArrayOf(RED, GREEN, PINK)[(i + 1 + if (q > 0) 1 else 0) % 3]); win(k - 1.2, 10.2, 2.4, 2.2) } }
    box(x - 14, 0, 28, 2.6, LANDMARK, .62)
    box(x - 10.6, 2.6, 21.2, 18.0, LANDMARK, hue) { a, _ -> side(a, 5.4) }; arch(x, 2.6, 8.4, 13.0); for (q in SIDES) box(x + q * 8.2 - 1, 2.6, 2, 18, LANDMARK, if (q > 0) .7 else 1.0); box(x - 12, 20, 24, 1.6, LANDMARK, 1.0)
    box(x - 8.6, 21.6, 17.2, 13.0, LANDMARK, hue) { a, _ -> side(a, 4.2) }; for (q in SIDES) { arch(x + q * 3.6, 23.4, 3.2, 8.6, WINDOW); box(x + q * 7.6 - .8, 21.6, 1.6, 13, LANDMARK, if (q > 0) .7 else 1.0) }; box(x - 9.8, 34.2, 19.6, 1.5, LANDMARK, 1.0)
    box(x - 7.8, 35.7, 15.6, 13.6, LANDMARK, hue) { a, _ -> side(a, 3.8) }; clock(x, 42.4, 4.6); box(x - 9.2, 49, 18.4, 1.5, LANDMARK, 1.0); for (q in SIDES) { box(x + q * 8.2 - .8, 50.4, 1.6, 3.2, LANDMARK, .9); line(x + q * 8.2, 53, x + q * 8.2, 56, LANDMARK, 1.0, GOLD) }
    box(x - 5.4, 50.4, 10.8, 7.6, LANDMARK, hue) { a, _ -> side(a, 2.6) }; for (i in -1..1) arch(x + i * 3.3, 50.8, 2.0, 5.8); box(x - 6.4, 57.6, 12.8, 1.2, LANDMARK, 1.0)
    poly(x - 6 at 58.6, x + 6 at 58.6, x + .4 at 69, x - .4 at 69, m = LANDMARK, n = if (hue == RED) 0.0 else RED) { a, _ -> if (a > x + .8) .42 else .74 }; line(x, 68, x, 74, LANDMARK, 1.0, GOLD)
}

/** A railway station: a gable with a clock, platforms under long roofs, and a train that waits. */
internal fun Brush.station(x: Double) {
    val hue = doubleArrayOf(RED, GOLD)[(r.next() * 2).toInt()]; val wall = if (hue == RED) .6 else .92
    for (q in SIDES) { val c = x + q * 30; box(c - 18.0, 0.0, 36.0, 19.0, LANDMARK, hue) { a, _ -> if (a > x + 36) wall * .6 else wall * .95 }; for (i in -2..2) arch(c + i * 6.8, 10.4, 3.4, 6.6, WINDOW); box(c - 18.6, 18.4, 37.2, 1.4, LANDMARK, 1.0)
        poly(c - 19 at 19.6, c + 19 at 19.6, c + 15 at 27, c - 15 at 27, m = ROOF) { a, _ -> if (a > c + 12) .06 else .36 }; for (i in listOf(-9, 3)) box(c + i, 24, 2.6, 6.6, LANDMARK, .6, RED) }
    box(x - 13.0, 0.0, 26.0, 33.0, LANDMARK, hue) { a, _ -> if (a > x + 8) wall * .6 else wall }; poly(x - 14.4 at 32.6, x + 14.4 at 32.6, x + 4 at 47, x - 4 at 47, m = LANDMARK, n = hue) { a, _ -> if (a > x + 5) wall * .6 else wall }
    for (q in SIDES) { line(x + q * 15, 32, x + q * 4.2, 47.4, LANDMARK, 1.0, 0.0, max(1, rnd(1.4 * u))); box(x + q * 12 - 1.1, 0, 2.2, 32, LANDMARK, if (q > 0) .7 else 1.0) }; box(x - 5, 46.6, 10, 1.6, LANDMARK, 1.0); pennant(x, 48.0, 12.0, RED)
    clock(x, 36.6, 5.2); for (i in -1..1) arch(x + i * 7.0, 14.6, 4.6, 13.6, WINDOW); box(x - 13.6, 29.4, 27.2, 1.4, LANDMARK, 1.0)
    // the platform roof on thin posts, and the train before it
    var a = x - 50; while (a <= x + 50) { line(a, 0, a, 11, LANDMARK, .5, GREEN, max(1, rnd(.9 * u))); a += 12.5 }; poly(x - 52 at 11, x + 52 at 11, x + 50 at 14.4, x - 50 at 14.4, m = LANDMARK, n = GREEN) { b, _ -> if (stripe(b + 90, .5)) .4 else .62 }; line(x - 52, 10.6, x + 52, 10.6, LANDMARK, 1.0)
    for (i in -2..1) { val c = x + i * 21.0 + 10; box(c - 10, 1.4, 20, 8.0, LANDMARK, .58, RED); box(c - 10, 5.0, 20, 1.0, LANDMARK, 1.0, GOLD); for (k in -3..3) box(c + k * 2.7 - .8, 6.0, 1.7, 2.4, WINDOW, 1.0); box(c - 10, 9.2, 20, .9, ROOF, .5); for (k in listOf(-6, 6)) disc(c + k, 1.2, 1.4, 1.2, ROOF, .0) }
}

/** A very old banyan with roots hanging from its branches, a ledge around the trunk to sit on and a tea stall in its shade. */
internal fun Brush.banyan(x: Double) {
    val wood = .34; fun limb(x0: Double, y0: Double, x1: Double, y1: Double, w0: Double, w1: Double) { val n = rnd(50 * u) + 8; for (i in 0..n) { val k = i / n.toDouble(); val w = w0 + (w1 - w0) * k; val c = x0 + (x1 - x0) * k + sin(k * 5 + x1) * .9; val y = y0 + (y1 - y0) * k; var a = -w; while (a <= w) { at(c + a, y, LANDMARK, if (a > w * .3) wood * .5 else wood + .2, GOLD); a += 1 / u } } }
    fun leaves(c: Double, y: Double, q: Double, h: Double, hi: Double) = disc(c, y, q, h, TREE) { i, j -> max(0.0, hi * (.5 - i * .34 + j * .62) + (r.next() - .5) * .34) }
    // a wide crown of many clumps, lower towards its ends
    val clumps = listOf(-37.0 to 30.0, -30.0 to 39.0, -21.0 to 46.0, -11.0 to 51.0, 1.0 to 53.0, 12.0 to 50.0, 22.0 to 45.0, 31.0 to 38.0, 38.0 to 29.0)
    for ((a, y) in clumps) leaves(x + a, y - 6, 11.0, 8.5, .26)
    for ((a, h) in listOf(-31.0 to 31.0, -20.0 to 39.0, -7.0 to 44.0, 8.0 to 44.0, 20.0 to 38.0, 31.0 to 30.0)) limb(x + a * .1, 13.0, x + a, h, 3.0, 1.0)
    for (i in -5..5) limb(x + i * 1.9 + sin(i * 2.1) * 1.8, 3.6, x + i * .95, 25.0, 1.8, 1.4)
    for ((i, a) in listOf(-34.0, -29.0, -24.0, -19.0, -14.6, 13.6, 18.0, 23.0, 28.0, 33.0).withIndex()) { val low = if (i % 3 == 1) 8 + r.next() * 9 else 0.0; val thick = low == 0.0; for (k in 0 until max(1, rnd((if (thick) 1.7 else .8) * u))) line(x + a + sin(a) * 1.6 + k / u, low, x + a + k / u, 33, LANDMARK, if (k == 0) .5 else .26, GOLD) }
    for ((n, c) in clumps.withIndex()) { val (a, y) = c; leaves(x + a, y, 8.6 + n % 3, 6.4 + n % 2, .74); leaves(x + a - 4 + r.next() * 8, y - 7 - r.next() * 3, 6.6, 4.6, .56) }; for ((a, y) in listOf(-15.0 to 41.0, -4.0 to 45.0, 7.0 to 43.0, 17.0 to 39.0)) leaves(x + a, y, 7.6, 5.2, .92)
    box(x - 15.0, 0.0, 30.0, 4.4, LANDMARK, RED) { a, y -> (if (a > x + 8) .42 else .66) - if ((y * u).toInt() % 3 == 0) .12 else 0.0 }; box(x - 15.8, 4.0, 31.6, 1.3, LANDMARK, 1.0); person(x - 11.4, 5.2, PINK); person(x - 7.4, 5.2, 0.0); person(x + 11.4, 5.2, GREEN)
    val s = x + 29.0; box(s - 7.0, 0, 14.0, 5.0, LANDMARK, .62, GREEN); box(s - 6.0, 5.0, 12.0, 5.0, WINDOW, 1.0); for (q in SIDES) line(s + q * 6.6, 0, s + q * 6.6, 10, LANDMARK, .9, GOLD); awning(s, 9.8, 17.0, RED, 3.8); for (i in -1..1) disc(s + i * 2.8, 5.8, 1.0, 1.1, LANDMARK, 1.0, GOLD); person(s - 11.0, 0.0, GOLD)
}

/** An old stone bridge on three arches, with the gate tower at its end. */
internal fun Brush.stoneBridge(x: Double) {
    val half = 50.0; fun deck(a: Double) = 13 + 7.5 * (1 - (a / half).pow(2))
    var i = -half; while (i <= half) { val top = deck(i); var j = 0.0; while (j < top) {
        val c = (i + 48) % 32 - 16; val lift = 11.6 + 3.6 * (1 - ((i - c) / half).pow(2)); val open = abs(c) < 12.6 && j < lift * sqrt(max(0.0, 1 - (c / 12.6).pow(2)))
        val rim = !open && abs(c) < 14.6 && j < (lift + 2) * sqrt(max(0.0, 1 - (c / 14.6).pow(2)))
        if (!open) at(x + i, j, LANDMARK, (if (rim) .96 else if (j > top - 1.4) 1.0 else .68 + (noise.n2(i * .5, j * .8) - .5) * .34) - if (c > 10 && !rim) .12 else 0.0, if (rim) 0.0 else GOLD)
        j += 1 / u }; i += 1 / u }
    for (a in listOf(-16.0, 16.0)) { poly(x + a - 4 at 0, x + a + 4 at 0, x + a + 2.6 at 9, x + a - 2.6 at 9, m = LANDMARK, n = GOLD) { b, _ -> if (b > x + a) .42 else .8 }; box(x + a - 3, 9, 6, 1.2, LANDMARK, 1.0) }
    for (a in listOf(-36.0, -20.0, -4.0, 12.0)) { val y = deck(a); line(x + a, y, x + a, y + 8, WIRE, .5); disc(x + a, y + 9.2, 1.5, 1.6, WINDOW, 1.0) }; person(x - 28, deck(-28.0), RED); person(x - 11, deck(-11.0), GREEN); person(x - 8.4, deck(-8.4), PINK)
    val c = x + 34; box(c - 9.0, 0.0, 18.0, 41.0, LANDMARK, GOLD) { a, y -> (if (a > c + 4) .46 else .84) + (noise.n2(a * .6, y * .6 + 30) - .5) * .2 }; arch(c, deck(34.0), 7.0, 11.0); for (y in listOf(21.6, 39.6)) box(c - 9.8, y, 19.6, 1.5, LANDMARK, 1.0); for (q in SIDES) { arch(c + q * 3.8, 26.0, 2.6, 7.6, WINDOW) }
    poly(c - 10.4 at 41, c + 10.4 at 41, c + 4 at 60, c - 4 at 60, m = LANDMARK, n = RED) { a, _ -> (if (a > c + 3) .36 else .62) - if (stripe(a + 90, .7)) .08 else 0.0 }; for (q in SIDES) { val k = c + q * 9; box(k - 1.8, 38, 3.6, 7, LANDMARK, .9, GOLD); poly(k - 2.6 at 45, k + 2.6 at 45, k at 53, m = ROOF, t = if (q > 0) .1 else .5) }; box(c - 1.4, 48, 2.8, 3.6, LANDMARK, .95); win(c - .7, 48.4, 1.5, 2.4); pennant(c, 60.0, 10.0, GOLD)
}

/** A tall railway viaduct with a small train and its steam. */
internal fun Brush.viaduct(x: Double) {
    val a0 = if (roomy) -110.0 else -84.0; val a1 = -a0; val top = 35.0
    var i = a0; while (i <= a1) { val c = Math.floorMod(rnd((i + 200) * 100), 1700) / 100.0 - 8.5; var j = 0.0; while (j < top) { val open = abs(c) < 6.2 && j < 22 + 6.6 * sqrt(max(0.0, 1 - (c / 6.2).pow(2)))
        if (!open) { val rim = abs(c) < 7.2 && j > 21 && j < 23.4 + 7.4 * sqrt(max(0.0, 1 - (c / 7.4).pow(2))); at(x + i, j, LANDMARK, if (j > top - 1.6) 1.0 else if (rim) .94 else (if (c > 7.4 || c in -7.4..-6.2) .42 else .7) + (noise.n2(i * .5, j * .5) - .5) * .28, if (j > top - 1.6) 0.0 else GOLD) }; j += 1 / u }; i += 1 / u }
    // the train runs to the left
    val e = x - 30; box(e - 9, 37.4, 12, 5.4, LANDMARK, .46, GREEN); disc(e - 9, 40, 2.0, 2.7, LANDMARK, .3, GREEN); box(e - 7.6, 42.4, 2, 4, ROOF, .1); box(e - 2.6, 42.4, 2, 1.8, LANDMARK, .9, GOLD); box(e + 2.6, 37.4, 6.4, 9.2, LANDMARK, .5, GREEN); box(e + 3.8, 42, 3.8, 3.0, WINDOW, 1.0); box(e + 1.8, 46.4, 8, 1.2, ROOF, .5)
    for (k in listOf(-7.0, -3.0, 1.0, 6.0)) disc(e + k, 37.0, 1.8, 1.8, ROOF, .0)
    for (n in 0 until 4) { val c = x - 13 + n * 17.4; box(c - 7.6, 37.6, 15.2, 8.2, LANDMARK, .6, RED); box(c - 7.6, 40.4, 15.2, .9, LANDMARK, 1.0, GOLD); for (k in -2..2) box(c + k * 2.9 - .9, 41.6, 1.8, 2.6, WINDOW, 1.0); box(c - 8.2, 45.6, 16.4, 1.1, ROOF, .5); for (k in listOf(-5.0, 5.0)) disc(c + k, 37.0, 1.5, 1.5, ROOF, .0) }
    for ((a, y, q) in listOf(Triple(-6.0, 49.0, 2.4), Triple(-2.5, 52.6, 3.4), Triple(3.0, 56.0, 4.4), Triple(10.0, 58.6, 5.2), Triple(18.5, 60.4, 5.0), Triple(27.0, 61.0, 3.8))) disc(e + a, y, q * 1.25, q, LANDMARK) { b, d -> .86 - b * .14 + d * .16 }
}

/** A market hall under a long iron roof with a raised row of windows, and stalls in front. */
internal fun Brush.marketHall(x: Double) {
    box(x - 38.0, 0.0, 76.0, 19.0, LANDMARK) { a, _ -> if (a > x + 30) .54 else .9 }; for (i in -4..4) if (abs(i) > 1) arch(x + i * 8.0, 8.0, 5.2, 9.0, WINDOW); box(x - 39, 18.4, 78, 1.4, LANDMARK, 1.0)
    poly(x - 41 at 19.6, x + 41 at 19.6, x + 29 at 31, x - 29 at 31, m = LANDMARK, n = GREEN) { a, y -> (if (stripe(a - (a - x) * (y - 19.6) * .025 + 90, .4)) .4 else .62) - if (a > x + 28) .14 else 0.0 }
    box(x - 27.0, 31.0, 54.0, 5.0, LANDMARK) { a, _ -> if (a > x + 21) .56 else .95 }; for (i in -6..6) box(x + i * 4.0 - 1.3, 31.8, 2.6, 3.2, WINDOW, 1.0); poly(x - 29 at 35.8, x + 29 at 35.8, x + 21 at 42, x - 21 at 42, m = LANDMARK, n = GREEN) { a, _ -> (if (stripe(a + 90, .4)) .44 else .66) - if (a > x + 20) .14 else 0.0 }; line(x - 21, 42, x + 21, 42, LANDMARK, 1.0, GOLD)
    // the front in the middle, its gable filled with glass
    box(x - 13.0, 0.0, 26.0, 25.0, LANDMARK, GOLD) { a, _ -> if (a > x + 9) .6 else .96 }; poly(x - 15 at 24.6, x + 15 at 24.6, x at 42, m = LANDMARK, t = 1.0); poly(x - 11 at 26, x + 11 at 26, x at 38.6, m = WINDOW, t = 1.0); for (i in -2..2) line(x, 26, x + i * 5.2, 38.6 - abs(i) * 5.4, LANDMARK, .5, GREEN); line(x - 9, 28.6, x + 9, 28.6, LANDMARK, .5, GREEN)
    for (q in SIDES) box(x + q * 12 - 1.4, 0, 2.8, 25, LANDMARK, if (q > 0) .7 else 1.0); arch(x, 8.0, 14.0, 14.6, WINDOW); for (i in -1..1) line(x + i * 3.6, 8, x + i * 3.6, 21, LANDMARK, .5, GREEN); pennant(x, 41.0, 13.0, RED); for (q in SIDES) pennant(x + q * 28, 41.0, 9.0, if (q < 0) GOLD else PINK)
    for ((k, c) in listOf(-36.0, -21.0, -6.5, 8.0, 23.0, 37.5).withIndex()) { val hue = doubleArrayOf(RED, GREEN, GOLD, PINK, RED, GREEN)[k]; for (q in SIDES) line(x + c + q * 5.6, 0, x + c + q * 5.6, 8, LANDMARK, .9); box(x + c - 5.8, 0, 11.6, 3.4, LANDMARK, .5, GOLD); for (i in -2..2) disc(x + c + i * 2.2, 3.6, 1.1, 1.0, LANDMARK, .8, doubleArrayOf(RED, GOLD, GREEN)[(i + k + 3) % 3]); awning(x + c, 7.6, 13.6, hue, 3.4) }; person(x + .8, 0.0, 0.0); person(x + 15.6, 0.0, PINK); person(x - 28.6, 0.0, GOLD)
}

/** A town hall with stepped gables, a steep roof and a slim turret. */
internal fun Brush.townHall(x: Double) {
    val hue = doubleArrayOf(RED, GOLD, GOLD)[(r.next() * 3).toInt()]; val wall = if (hue == RED) .6 else .92
    val w = 25.0; box(x + 4.0, 0.0, 36.0, 27.0, LANDMARK, hue) { a, _ -> if (a > x + 34) wall * .55 else wall * .92 }; poly(x + 2 at 27, x + 42 at 27, x + 38 at 46, x + 4 at 46, m = LANDMARK, n = RED) { a, c -> (if ((c * u).toInt() % 3 == 0) .3 else .5) - if (a > x + 36) .16 else 0.0 }
    for (i in 0..2) { val c = x + 13.6 + i * 10; poly(c - 3.4 at 31, c + 3.4 at 31, c + 3.4 at 35, c at 40, c - 3.4 at 35, m = LANDMARK, t = wall, n = hue); win(c - 1.1, 32.0, 2.2, 3.4); for (y in listOf(11.6, 19.4)) { win(c - 3.0, y, 2.4, 4.8); win(c + .6, y, 2.4, 4.8) } }
    // the front with its steps
    val c = x - 14; for (k in 0..5) { val half = w * .74 - k * 3.3; box(c - half, 0.0, half * 2, 29 + k * 5.0, LANDMARK, hue) { a, _ -> if (a > c + w * .74 - 4.6) wall * .72 else wall }; box(c - half - .5, 28.6 + k * 5.0, if (k == 5) half * 2 + 1 else 4.2, 1.2, LANDMARK, 1.0); if (k < 5) box(c + half - 3.7, 28.6 + k * 5.0, 4.2, 1.2, LANDMARK, 1.0) }
    for ((y, n) in listOf(11.6 to 4, 20.0 to 4, 29.4 to 3, 38.0 to 2, 46.4 to 1)) for (i in 0 until n) { val a = c + (i - (n - 1) / 2.0) * 8.0; box(a - 2.0, y - .6, 4.0, 6.4, LANDMARK, 1.0); win(a - 1.4, y, 2.8, 5.2) }; for (y in listOf(9.6, 27.0)) box(x - 33, y, 73, 1.1, LANDMARK, 1.0)
    for (i in 0..8) arch(x - 28.6 + i * 8.0, .0, 5.2, 8.6, if (i % 3 == 1) WINDOW else ROOF); pennant(c, 55.0, 11.0, RED); for (q in SIDES) line(c + q * 6.0, 27, c + q * 9.4, 37, WIRE, .4)
    val t = x + 21; box(t - 4.4, 43.0, 8.8, 13.0, LANDMARK) { a, _ -> if (a > t + 1.8) .56 else .96 }; clock(t, 49.4, 3.0); box(t - 5.4, 55.4, 10.8, 1.2, LANDMARK, 1.0); poly(t - 5 at 56.4, t + 5 at 56.4, t + 1.6 at 62, t + .3 at 73, t - .3 at 73, t - 1.6 at 62, m = LANDMARK, n = GREEN) { a, _ -> if (a > t + .6) .34 else .66 }; line(t, 72, t, 76, LANDMARK, 1.0, GOLD)
}

/** The bandstand in a park, strings of lamps to both sides. */
internal fun Brush.bandstand(x: Double) {
    for (a in listOf(-52.0, 53.0)) tree(x + a, 0.0, 30 + r.next() * 8, hi = .7)
    box(x - 21.0, 0.0, 42.0, 7.0, LANDMARK) { a, _ -> (if (a > x + 13) .5 else .82) - if (stripe(a + 90, .32)) .16 else 0.0 }; box(x - 22, 6.6, 44, 1.6, LANDMARK, 1.0); for (i in 0..3) box(x - 6.0 - i * .8, 6.4 - i * 2.1, 12 + i * 1.6, 1.2, LANDMARK, 1.0 - i * .08); poly(x - 6 at 7, x + 6 at 7, x + 8.6 at 0, x - 8.6 at 0, m = LANDMARK) { _, y -> if ((y * u).toInt() % 3 == 0) .5 else .92 }
    box(x - 17, 8, 34, 15, ROOF, .22); for (i in -2..2) if (i != 0) box(x + i * 6.6 - 2, 10, 4, 10, WINDOW, 1.0); person(x - 9, 8.2, RED); person(x + 1, 8.2, GOLD); person(x + 9.4, 8.2, PINK)
    for (i in -3..3) { box(x + i * 6.5 - .8, 8, 1.6, 17, LANDMARK, if (i > 1) .7 else 1.0, GREEN); if (i < 3) { val c = x + i * 6.5 + 3.25; for (k in -6..6) at(c + k * .5, 24.4 - (k * .5).pow(2) * .28, LANDMARK, .9, GREEN) } }; for (i in -6..6) line(x + i * 3.25, 8, x + i * 3.25, 11.4, LANDMARK, .9, GREEN); line(x - 19.5, 11.6, x + 19.5, 11.6, LANDMARK, 1.0, GREEN)
    box(x - 23, 24.6, 46, 1.6, LANDMARK, 1.0); val n = rnd(18 * u); for (j in 0..n) { val v = j / n.toDouble(); val half = 23 * (1 - v).pow(1.35) + 4.6 * (1 - v); var a = -half; while (a <= half) { at(x + a, 26.2 + v * 18, LANDMARK, (if (a > half * .35) .4 else .66) - if (stripe(a / max(.12, half) * 8 + 60, .5)) .13 else 0.0, RED); a += 1 / u } }; disc(x, 44.6, 1.6, 1.6, LANDMARK, 1.0, GOLD); line(x, 45, x, 51, LANDMARK, 1.0, GOLD)
    for (q in SIDES) { val p = x + q * 40; line(p, 0, p, 25, WIRE, .5, 0.0, max(1, rnd(u))); disc(p, 26.0, 2.0, 2.2, WINDOW, 1.0); for (i in 0..12) { val k = i / 12.0; val y = 25 - 7 * sin(k * PI); val a = p - q * 17.4 * k; at(a, y, WIRE, .5); if (i % 3 == 1) disc(a, y - 1.2, 1.0, 1.1, WINDOW, 1.0) } }
}

/** Old houses around towers that catch the wind, by a caravan yard. */
internal fun Brush.windTowers(x: Double) {
    fun wall(a0: Double, w: Double, h: Double, t: Double) { box(x + a0, 0.0, w, h, LANDMARK, GOLD) { a, y -> (if (a > x + a0 + w - 5) t * .6 else t) + (noise.n2(a * .3, y * .4) - .5) * .1 }; var a = x + a0; while (a < x + a0 + w - 1) { box(a, h, 1.8, 2.0, LANDMARK, t, GOLD); a += 3.6 }; box(x + a0, h - 2.4, w, .9, LANDMARK, t * .6, GOLD) }
    fun tower(c: Double, q: Double, h: Double) { box(c - q, 0.0, q * 2, h, LANDMARK, GOLD) { a, _ -> if (a > c + q * .4) .5 else .92 }; val v = h - 17; for (i in -1..1) { box(c + i * q * .6 - q * .2, v, q * .4, 13.4, ROOF, .06) }; line(c - q, v + 6.6, c + q, v + 6.6, LANDMARK, .8, GOLD); for (y in listOf(v - 2, h - 2.4)) box(c - q - .8, y, q * 2 + 1.6, 1.4, LANDMARK, 1.0, GOLD); for (k in 0..3) for (s in SIDES) line(c + s * q, v - 5 - k * 6, c + s * (q + 2.8), v - 5 - k * 6, LANDMARK, .3, GOLD); for (i in -1..1) box(c + i * q * .8 - .8, h, 1.6, 2, LANDMARK, .9, GOLD) }
    palm(x - 41, 0.0, 34.0, TREE, .12); palm(x + 43, 0.0, 29.0, TREE, -.1); wall(-26.0, 40.0, 25.0, .74); tower(x - 14, 6.4, 57.0); tower(x + 25, 5.4, 45.0); wall(-40.0, 34.0, 17.0, .9); wall(6.0, 36.0, 19.0, .84); tower(x - 33, 4.6, 36.0)
    for (i in 0..3) arch(x - 34.6 + i * 7.2, 7.0, 3.2, 6.2, WINDOW); for (i in 0..4) { arch(x + 11.4 + i * 6.4, 8.4, 3.4, 7.0, if (i % 2 == 0) WINDOW else ROOF) }
    box(x - 7.4, 0, 14.8, 21, LANDMARK, .96, GOLD); arch(x, 0.0, 9.4, 15.6); box(x - 3.6, 0, 7.2, 9.4, LANDMARK, .44, RED); line(x, 0, x, 9.4, ROOF, .0); for (y in listOf(3.0, 6.4)) line(x - 3.6, y, x + 3.6, y, LANDMARK, .8, GOLD); box(x - 8.4, 20.6, 16.8, 1.4, LANDMARK, 1.0, GOLD)
    for ((a, hue) in listOf(-25.0 to RED, -14.0 to GREEN, 16.0 to PINK)) { awning(x + a, 5.6, 9.0, hue, 2.4); for (q in SIDES) line(x + a + q * 4, 0, x + a + q * 4, 6, LANDMARK, .4, GOLD) }; person(x - 19.6, 0.0, 0.0); person(x + 9.4, 0.0, 0.0)
}

/** The gate of an old walled town, between two square towers of clay. */
internal fun Brush.cityGate(x: Double) {
    val hue = doubleArrayOf(GOLD, RED)[(r.next() * 2).toInt()]; val t = if (hue == RED) .68 else .9; fun rough(a: Double, y: Double) = (noise.n2(a * .4, y * .4) - .5) * .12
    fun teeth(a0: Double, a1: Double, y: Double) { var a = a0; while (a < a1 - 1) { box(x + a, y, 2.4, 2.6, LANDMARK, t, hue); at(x + a + 1.2, y + 3.0, LANDMARK, t, hue); a += 4.6 } }
    palm(x - 28, 6.0, 33.0, TREE, -.1); palm(x + 33, 4.0, 38.0, TREE, .1); palm(x - 47, 0.0, 30.0, TREE, .1)
    box(x - 52.0, 0.0, 104.0, 18.0, LANDMARK, hue) { a, y -> t * .84 + rough(a, y) - if (a > x + 26) .14 else 0.0 }; teeth(-52.0, 52.0, 18.0); for (a in listOf(-44, -37, 38, 45)) box(x + a, 10, 1.2, 4, ROOF, .06)
    for (q in SIDES) { val c = x + q * 19; poly(c - 8.4 at 0, c + 8.4 at 0, c + 6.8 at 37, c - 6.8 at 37, m = LANDMARK, n = hue) { a, y -> (if (a > c + 3) t * .58 else t) + rough(a, y) }; teeth(q * 19 - 7.4, q * 19 + 7.4, 37.0); box(c - 7.4, 34.6, 14.8, 1.0, LANDMARK, t * .6, hue); for (i in -1..1) { box(c + i * 4 - .8, 27, 1.7, 5, ROOF, .06); at(c + i * 4.0, 23.6, ROOF, .06) }; box(c - 1.0, 12, 2, 4.4, ROOF, .06) }
    box(x - 13.0, 0.0, 26.0, 30.0, LANDMARK, hue) { a, y -> t + rough(a, y) }; teeth(-12.4, 12.4, 30.0); box(x - 10.6, 0, 21.2, 25, LANDMARK, .62, GREEN); for (k in 0..9) for (q in 0..5) if ((k + q) % 2 == 0) box(x - 10.6 + k * 2.12, 21.4 + q * .6, 2.12, .6, LANDMARK, 1.0)
    box(x - 11.4, 24.6, 22.8, 1.3, LANDMARK, 1.0); disc(x, 12.4, 8.4, 8.4, LANDMARK, .98, hue); disc(x, 12.4, 6.8, 6.8, ROOF, .06); box(x - 7.2, 0, 14.4, 9, LANDMARK, .98, hue); box(x - 5.6, 0, 11.2, 10, ROOF, .06); box(x - 3.6, 0, 7.2, 5.6, WINDOW, 1.0)
    for ((a, h) in listOf(-19.0 to RED, 19.0 to GREEN)) pennant(x + a, 37.0, 14.0, h); for ((a, h) in listOf(-34.0 to RED, 33.0 to PINK, 44.0 to GOLD)) { awning(x + a, 6.0, 10.0, h, 2.6); for (q in SIDES) line(x + a + q * 4.4, 0, x + a + q * 4.4, 6, LANDMARK, .4, GOLD); box(x + a - 4, 0, 8, 2.6, LANDMARK, .5, GOLD) }; person(x - 26.0, 0.0, 0.0); person(x + 26.4, 0.0, RED)
}

/** A tea house over the water under one sweeping roof, a round bridge to it, a willow and lanterns. */
internal fun Brush.gardenPavilion(x: Double) {
    fun roof(c: Double, y: Double, half: Double, flat: Double, high: Double, lift: Double) { var a = -half; while (a <= half) { val e = abs(a) / half; val low = y + lift * e.pow(3.4); val top = max(low + 1.4, y + if (abs(a) < flat) high else high * (1 - (abs(a) - flat) / (half - flat)).pow(1.7) + lift * .3); var j = low; while (j <= top) { val rim = j < low + 1; at(c + a, j, if (rim) LANDMARK else ROOF, if (rim) .86 else if (j > top - 1) .8 else if (stripe(a + 90, .5)) .1 else .44, if (rim) GOLD else 0.0); j += 1 / u }; a += 1 / u } }
    // the willow: long strands from a rounded crown
    val t = x + 38; for (k in 0 until max(1, rnd(3 * u))) line(t - 1 + k / u, 0, t + 1 + k / u, 27, LANDMARK, if (k == 0) .5 else .24, GOLD); for (pass in 0..1) for (k in -17..17) { val e = k / 17.0; val a = t + e * (17 - pass * 4); val y = 30 + 12 * sqrt(1 - e * e * .98) - pass * 3; val len = y * (.5 + r.next() * .36); var j = 0.0; while (j < len) { at(a + sin(j * .22 + k) * .8 + e * j * .06, y - j, TREE, (if (pass == 1) .5 else .3) + r.next() * .42 - e * .12 - j / len * .16, 0.0); if (j < 6) at(a + 1 / u, y - j, TREE, .55 + r.next() * .3); j += 1 / u } }
    // the tea house on its posts
    val c = x - 2; for (i in -5..5) box(c + i * 5.2 - .6, 0, 1.3, 4.4, LANDMARK, .4, RED); box(c - 28, 4, 56, 1.5, LANDMARK, 1.0); box(c - 21, 5.5, 42, 13, ROOF, .16)
    for (i in -2..2) { box(c + i * 8.0 - 2.9, 7.4, 5.8, 8.6, WINDOW, 1.0); line(c + i * 8.0, 7.4, c + i * 8.0, 16, LANDMARK, .6, GOLD); line(c + i * 8.0 - 2.9, 11.8, c + i * 8.0 + 2.9, 11.8, LANDMARK, .6, GOLD) }; for (i in -3..2) box(c + i * 8.0 + 3.2, 5.5, 1.8, 13, LANDMARK, if (i > 0) .52 else .76, RED); for (i in -12..12) line(c + i * 2.2, 5.5, c + i * 2.2, 8.2, LANDMARK, .7, RED); line(c - 27, 8.6, c + 27, 8.6, LANDMARK, .9, RED); box(c - 24, 17.6, 48, 1.8, LANDMARK, .76, RED)
    roof(c, 19.0, 33.0, 13.0, 14.0, 6.0); box(c - 14, 32.6, 28, 1.8, LANDMARK, 1.0, GOLD); for (q in SIDES) line(c + q * 14, 33, c + q * 16.6, 37, LANDMARK, 1.0, GOLD); for (q in listOf(-25.0, -16.0, 16.0, 25.0)) { val y = 19.4 + if (abs(q) > 20) 1.4 else 0.0; line(c + q, y, c + q, y - 2, WIRE, .4); disc(c + q, y - 4, 1.9, 2.4, LANDMARK, .86, RED); disc(c + q, y - 4, .9, 1.4, WINDOW, 1.0) }
    val b = x - 43; val n = rnd(70 * u); for (k in 0..n) { val a = PI * k / n; val e = b - cos(a) * 14; val y = sin(a) * 10.4; for (j in 0..rnd(2.4 * u)) at(e, y + j / u, LANDMARK, .98); for (j in 0..rnd(1.0 * u)) at(e, y + 6.0 + j / u, LANDMARK, .84, RED); if (k % max(1, rnd(6 * u)) == 0) line(e, y + 2.4, e, y + 7.0, LANDMARK, .84, RED) }
}

/** A row of tall narrow shop houses, each in its own colour. */
internal fun Brush.shopHouses(x: Double) {
    val hues = listOf(GREEN to .7, PINK to .9, GOLD to .96, 0.0 to .96, RED to .66, GOLD to .84, GREEN to .92); val order = (r.next() * 7).toInt(); val w = 13.4
    for (i in 0 until 7) { val a0 = x - w * 3.5 + i * w; val (hue, t) = hues[(i * 3 + order) % 7]; val h = 27 + listOf(3.0, 0.0, 6.0, 9.0, 1.6, 6.0, 0.0)[i]; val c = a0 + w / 2
        box(a0, 0.0, w, h, LANDMARK, hue) { a, _ -> if (a > a0 + w - 1.6) t * .56 else t }; box(a0 + .9, 0, w - 2.6, 8.0, ROOF, .1); box(a0 + 2.0, 1.4, w - 5.0, 4.8, WINDOW, 1.0); for (q in listOf(0.0, w - 1.7)) box(a0 + q, 0, 1.7, 9, LANDMARK, 1.0); if (i % 2 == 0) awning(c - .4, 6.6, w - 1.2, if (hue == RED) GREEN else RED, 2.8) else box(a0 + 1.4, 7.4, w - 3.4, 2.4, LANDMARK, .5, if (hue == GREEN) RED else GREEN)
        box(a0, 10.4, w, 1.0, LANDMARK, 1.0); var y = 12.6; while (y < h - 7) { for (k in -1..1) { val e = c + k * 3.7; box(e - 1.6, y, 3.2, 5.6, LANDMARK, .5, if (hue == GREEN) GOLD else GREEN); win(e - .8, y + .5, 1.6, 4.4); disc(e, y + 5.6, 1.6, 1.4, LANDMARK, 1.0, 0.0, true) }; box(a0, y + 7.8, w, .9, LANDMARK, 1.0); y += 9.6 }
        if (i % 3 == 0) { box(a0 - .4, h, w + .8, 1.4, LANDMARK, 1.0); poly(c - 4.6 at h + 1, c + 4.6 at h + 1, c + 2.4 at h + 4.6, c at h + 6.4, c - 2.4 at h + 4.6, m = LANDMARK, t = t, n = hue); disc(c, h + 3.2, 1.2, 1.2, LANDMARK, 1.0) } else poly(a0 - .6 at h, a0 + w + .6 at h, a0 + w - 1 at h + 5.4, a0 + 1 at h + 5.4, m = LANDMARK, n = RED) { a, _ -> if (stripe(a + 90, .8)) .38 else .6 } }
    for (i in 0..13) { val a = x - 46 + i * 7.0; val y = 9.6 - abs(sin(i * 1.57)) * 1.4; if (i % 2 == 1) { disc(a, y - 1.6, 1.3, 1.6, LANDMARK, .84, RED); at(a, y - 1.6, WINDOW, 1.0) } }; person(x - 30.0, 0.0, 0.0); person(x + 4.0, 0.0, GOLD); person(x + 31.0, 0.0, PINK)
}

/** A fair with a big wheel, its lamps lit after dark. */
internal fun Brush.ferrisWheel(x: Double) {
    val y0 = 39.0; val q = 30.0; val thick = max(1, rnd(1.2 * u))
    for (s in SIDES) line(x, y0, x + s * 17, 0, LANDMARK, if (s < 0) .96 else .66, 0.0, max(1, rnd(2.0 * u))); line(x - 9, 18, x + 9, 18, LANDMARK, .8, 0.0, thick)
    for (k in 0 until 16) { val a = k * PI / 8; line(x, y0, x + cos(a) * q, y0 + sin(a) * q, WIRE, .5); val b = a + PI / 8; line(x + cos(a) * q, y0 + sin(a) * q, x + cos(b) * (q - 4.6), y0 + sin(b) * (q - 4.6), WIRE, .4); line(x + cos(a) * (q - 4.6), y0 + sin(a) * (q - 4.6), x + cos(b) * q, y0 + sin(b) * q, WIRE, .4) }
    for ((e, d) in listOf(q to 0.0, q - 4.6 to .1)) { var a = 0.0; while (a < 6.283) { for (k in 0 until thick) at(x + cos(a) * (e - k / u), y0 + sin(a) * (e - k / u), LANDMARK, .9 - d - if (cos(a) > .5) .2 else 0.0, RED); a += .5 / (e * u) } }
    for (k in 0 until 32) { val a = k * PI / 16; at(x + cos(a) * (q - 2.2), y0 + sin(a) * (q - 2.2), WINDOW, 1.0) }; disc(x, y0, 3.4, 3.4, LANDMARK, .9, GOLD); disc(x, y0, 1.6, 1.6, WINDOW, 1.0)
    for (k in 0 until 16) { val a = k * PI / 8; val cx0 = x + cos(a) * q; val cy = y0 + sin(a) * q - 2.4; val hue = doubleArrayOf(RED, GOLD, GREEN, PINK)[k % 4]; box(cx0 - 2.0, cy - 2.0, 4.0, 3.6, LANDMARK, .82, hue); box(cx0 - 1.2, cy - .6, 2.4, 1.4, WINDOW, 1.0); box(cx0 - 2.3, cy + 1.4, 4.6, 1.0, LANDMARK, 1.0) }
    fun tent(c: Double, half: Double, h: Double, hue: Double) { box(c - half * .84, 0.0, half * 1.68, h * .42, LANDMARK, hue) { a, _ -> if (stripe(a - c + 60, .5)) .96 else .56 }; box(c - 2, 0, 4, h * .32, ROOF, .1); poly(c - half at h * .4, c + half at h * .4, c + half * .3 at h * .72, c at h, c - half * .3 at h * .72, m = LANDMARK, n = hue) { a, y -> if (stripe((a - c) / max(.2, 1.1 - y / h) + 60, .32)) .98 else .58 }; pennant(c, h, 7.0, GOLD) }
    tent(x - 36, 13.0, 25.0, RED); tent(x + 36, 11.0, 21.0, GREEN); box(x - 9.0, 0.0, 18.0, 7.0, LANDMARK, GOLD) { a, _ -> if (a > x + 5) .56 else .9 }; box(x - 7, 2.6, 14, 2.8, WINDOW, 1.0); awning(x, 6.6, 21.0, RED, 2.8); person(x - 14, 0.0, PINK); person(x - 18.0, 0.0, GREEN); person(x + 15, 0.0, 0.0)
}

/** A water mill: stone below, timber above, and the wheel turning in its stream. */
internal fun Brush.waterMill(x: Double) {
    tree(x + 41, 0.0, 34.0, hi = .7); tree(x + 31, 0.0, 26.0, hi = .6); tree(x - 47, 0.0, 28.0, hi = .66)
    val c = x + 9; box(c - 18.0, 0.0, 36.0, 17.0, LANDMARK) { a, y -> (if (a > c + 11) .46 else .8) + (noise.n2(a * .8, y * .9) - .5) * .4 }; box(c - 19.0, 17.0, 38.0, 11.0, LANDMARK, GOLD) { a, _ -> if (a > c + 11) .54 else .96 }
    for (i in -4..4) line(c + i * 4.6, 17, c + i * 4.6, 28, LANDMARK, .16, GOLD, max(1, rnd(u))); for (y in listOf(17.0, 22.4, 27.4)) line(c - 19, y, c + 19, y, LANDMARK, .16, GOLD, max(1, rnd(u))); for (i in listOf(-11.6, -2.4, 6.8)) win(c + i, 23.2, 3.0, 3.6); box(c + 7.0, 6.4, 5.4, 6.6, LANDMARK, 1.0); win(c + 7.9, 7.2, 3.6, 5.0); arch(c + 1, 0.0, 6.4, 10.4); box(c - 1.4, 0, 4.8, 7.4, LANDMARK, .5, RED)
    poly(c - 22 at 27, c + 22 at 27, c + 14 at 47, c - 14 at 47, m = LANDMARK, n = RED) { a, y -> (if ((y * u).toInt() % 3 == 0) .34 else .56) - if (a > c + 13) .16 else 0.0 }; line(c - 14, 47, c + 14, 47, LANDMARK, .9, RED); for (i in listOf(-7.0, 6.0)) { poly(c + i - 4 at 30, c + i + 4 at 30, c + i + 4 at 34, c + i at 39.6, c + i - 4 at 34, m = LANDMARK, t = .92, n = GOLD); win(c + i - 1.3, 31.4, 2.6, 3.6) }; box(c + 9, 42, 4, 11, LANDMARK, .6, RED); box(c + 8.4, 52.4, 5.2, 1.4, LANDMARK, .95)
    // the wheel stands clear of the wall, with the chute above it
    val w = x - 22; val h = 14.4; val q = 14.4; disc(w, h, q - .6, q - .6, ROOF, .1); val bold = max(2, rnd(1.7 * u))
    for (k in 0 until 8) { val a = k * PI / 4 + .2; for (j in 0 until bold) line(w + j / u, h, w + cos(a) * q + j / u, h + sin(a) * q, LANDMARK, if (j == 0) 1.0 else .6, GOLD) }
    for ((e, l) in listOf(q to .96, q - 4.4 to .8)) { var a = 0.0; while (a < 6.283) { for (k in 0 until bold) at(w + cos(a) * (e - k / u), h + sin(a) * (e - k / u), LANDMARK, if (cos(a) > .5) l * .7 else l, GOLD); a += .5 / (e * u) } }
    for (k in 0 until 16) { val a = k * PI / 8; for (j in 0 until bold) line(w + cos(a) * (q - 4.0) - sin(a) * j / u, h + sin(a) * (q - 4.0) + cos(a) * j / u, w + cos(a) * (q + 2.2) - sin(a) * j / u, h + sin(a) * (q + 2.2) + cos(a) * j / u, LANDMARK, .9, GOLD) }; disc(w, h, 2.8, 2.8, LANDMARK, .5, RED)
    box(w - 25, h + q + 2.6, 26, 2.6, LANDMARK, .74, GOLD); box(w - 24, h + q + 4.8, 24, 1.2, LANDMARK, 1.0); for (a in listOf(-23.0, -17.0)) box(w + a, 0, 1.8, h + q + 2.6, LANDMARK, .5, GOLD)
    for (k in 0..30) { val y = h + q + 3 - k; if (y > 0) disc(w - q - .6 + r.next() * 1.2 - sin(k * .1) * 1.6, y, 1.2, 1.0, LANDMARK, .92 + r.next() * .08) }; for (k in 0..14) disc(w - q - 5 + r.next() * 20, r.next() * 2.2, 2.0, 1.1, LANDMARK, 1.0)
}

/** The walls of an old town, with round towers under pointed roofs. */
internal fun Brush.townWalls(x: Double) {
    fun stone(a: Double, y: Double) = (noise.n2(a * .7, y * .8) - .5) * .26 - if (((y * u).toInt() % max(3, rnd(3 * u))) == 0) .07 else 0.0
    box(x - 56.0, 0.0, 112.0, 17.0, LANDMARK) { a, y -> .66 + stone(a, y) }; box(x - 56.0, 17.0, 112.0, 4.4, LANDMARK, GOLD) { a, _ -> if (stripe(a + 90, .42)) .2 else .46 }; poly(x - 57 at 21, x + 57 at 21, x + 56 at 25, x - 56 at 25, m = LANDMARK, n = RED) { a, _ -> if (stripe(a + 90, .7)) .36 else .56 }; for (i in -7..7) box(x + i * 7.4 - .5, 9, 1.1, 3.4, ROOF, .04)
    fun tower(c: Double, q: Double, h: Double, tip: Double, hue: Double) { box(c - q, 0.0, q * 2, h, LANDMARK) { a, y -> val k = (a - c) / q; .92 - max(0.0, k + .1) * .52 + stone(a, y) }; box(c - q - 1.2, h - 5, q * 2 + 2.4, 5.0, LANDMARK) { a, _ -> if (a > c + q * .4) .56 else 1.0 }; for (i in -2..2) { box(c + i * q * .42 - .6, h - 6.4, 1.3, 1.6, ROOF, .1); if (i % 2 == 0) win(c + i * q * .36 - .7, h - 3.8, 1.5, 2.4) }
        for (y in listOf(.3, .58)) box(c - .7, h * y, 1.5, 4.4, ROOF, .05); poly(c - q - 2.4 at h, c + q + 2.4 at h, c + .3 at h + tip, c - .3 at h + tip, m = LANDMARK, n = hue) { a, _ -> (if (a > c + 1) .34 else .6) - if (stripe(a + 90, .8)) .07 else 0.0 }; pennant(c, h + tip - 1, 6.0, GOLD) }
    tower(x - 48, 6.4, 28.0, 17.0, RED); tower(x + 47, 6.8, 31.0, 18.0, RED); tower(x - 20, 7.6, 37.0, 21.0, RED); tower(x + 17, 6.6, 33.0, 19.0, RED)
    box(x - 11.0, 0.0, 20.0, 27.0, LANDMARK, GOLD) { a, y -> (if (a > x + 5) .6 else .9) + stone(a, y) * .6 }; arch(x - 1, 0.0, 9.0, 13.0); box(x - 3.4, 0, 4.8, 7.4, WINDOW, 1.0); for (i in 0..3) line(x - 4.6 + i * 2.4, 9, x - 4.6 + i * 2.4, 13, LANDMARK, .5, GOLD); poly(x - 13 at 27, x + 11 at 27, x + 5 at 36, x - 7 at 36, m = LANDMARK, n = RED) { a, _ -> (if (a > x + 4) .34 else .58) }; for (q in listOf(-6.0, 1.0)) win(x + q, 18.4, 2.4, 4.0); person(x - 13.6, 0.0, GREEN); person(x + 10.6, 0.0, GOLD)
}

/** Fishing nets on long bent poles along a palm shore, lifted out of the water. */
internal fun Brush.fishingNets(x: Double) {
    for ((a, h, l) in listOf(Triple(-50.0, 40.0, .1), Triple(44.0, 46.0, .12), Triple(52.0, 34.0, -.1))) palm(x + a, 0.0, h, TREE, l)
    castNet(x + 34, .56); castNet(x + 6, .96); person(x + 1, 8.4, RED); person(x + 6.6, 8.4, 0.0); person(x + 14.0, 8.4, GREEN)
}
private fun Brush.castNet(c: Double, s: Double) {
    val n = max(1, rnd(1.7 * s * u)); val ax = c - 13 * s; val ay = 74 * s; fun p(a: Double) = c + a * s
    for (i in -2..2) line(p(i * 7.0), 0, p(i * 7.0), 7 * s, LANDMARK, .36, GOLD, max(1, n - 1)); box(p(0.0) - 19 * s, 6 * s, 38 * s, 2.4 * s, LANDMARK, .72, GOLD)
    for (q in SIDES) line(c + q * 7 * s, 8 * s, ax + q * 1.4 * s, ay, LANDMARK, if (q < 0) .7 else .4, GOLD, n); line(p(4.0), 24 * s, p(-9.0), 24 * s, LANDMARK, .4, GOLD)
    line(ax, ay, p(30.0), 40 * s, LANDMARK, .5, GOLD, n); for ((a, y) in listOf(12.0 to 54.5, 19.0 to 49.0, 26.0 to 43.5)) { line(p(a), y * s, p(a), (y - 17) * s, WIRE, .8); disc(p(a), (y - 19) * s, 2.2 * s, 2.6 * s, LANDMARK, .6) }
    val corner = listOf(-66.0 to 44.0, -56.0 to 30.0, -8.0 to 30.0, -20.0 to 45.0)
    for ((a, y) in corner) { var i = 0.0; while (i <= 1) { val bx = ax + (p(a) - ax) * i; val by = ay + 7 * s * sin(i * PI) + (y * s - ay) * i.pow(1.25); for (k in 0 until n) at(bx, by - k / u, LANDMARK, .62, GOLD); i += .5 / (62 * s * u) } }
    // the net itself, a light mesh that sags
    fun hang(i: Double, k: Double): P2 { val a = corner[0]; val b = corner[1]; val e = corner[2]; val g = corner[3]; val lx = a.first + (b.first - a.first) * k; val ly = a.second + (b.second - a.second) * k; val rx = g.first + (e.first - g.first) * k; val ry = g.second + (e.second - g.second) * k; return p(lx + (rx - lx) * i) to (ly + (ry - ly) * i - 20 * sin(i * PI) * (.35 + .65 * sin(k * PI))) * s }
    for (k in 0..6) { var i = 0.0; while (i <= 1) { val (a, y) = hang(i, k / 6.0); at(a, y, LANDMARK, if (k == 0 || k == 6) .8 else .56, GOLD); i += .5 / (56 * s * u) } }; for (k in 0..11) { var i = 0.0; while (i <= 1) { val (a, y) = hang(k / 11.0, i); at(a, y, LANDMARK, .56, GOLD); i += .02 } }
}

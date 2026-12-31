package com.biplov.skymere.ui

import android.graphics.Bitmap
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.biplov.skymere.BuildConfig
import com.biplov.skymere.WeatherModel
import com.biplov.skymere.art.landmarkX
import com.biplov.skymere.data.News
import com.biplov.skymere.gl.Painter
import com.biplov.skymere.gl.Print
import com.biplov.skymere.notice.WeatherNotice
import com.biplov.skymere.scene.Insets
import com.biplov.skymere.scene.Sample
import com.biplov.skymere.scene.SceneLayout
import com.biplov.skymere.scene.SceneMotion
import com.biplov.skymere.scene.ScenePlace
import com.biplov.skymere.scene.Sky
import com.biplov.skymere.wallpaper.WallpaperSetup
import com.biplov.skymere.wallpaper.Wallpapers
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Where a city can be asked for. */
private const val WISH = "$HOME/issues/new?template=city_request.yml"
private const val EVENING = 18.1
private val TITLE get() = "ما الجديد في ${BuildConfig.VERSION_NAME}"

/**
 * What the versions in [told] have brought, for people who had an older one: only what came after it. It covers the scene; [shown] runs from 0 to 1 while it comes.
 * [scenes] are those of the open city, if there is one, at the [hour] of the big scene. Choosing one here changes it everywhere.
 */
@Composable
internal fun WhatsNew(model: WeatherModel, inks: Inks4, told: List<News>, scenes: List<ScenePlace>, hour: Double, open: Boolean, shown: () -> Float, onClose: () -> Unit) {
    BackHandler(open, onClose)
    val context = LocalContext.current; val grey = LocalGrey.current; val hot = model.units.fahrenheit; val scroll = rememberScrollState(); val painter = rememberPainter()
    val still = remember { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    fun tells(version: Int) = told.any { it.number == version }
    val first = tells(1) // from before the live wallpaper
    // Android's own page and the wallpaper's settings can change both while this page is open.
    var degrees by remember { mutableStateOf(Wallpapers.degrees(context)) }; var used by remember { mutableStateOf(Wallpapers.inUse(context)) }
    val owner = LocalLifecycleOwner.current; LaunchedEffect(owner) { owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { degrees = Wallpapers.degrees(context); used = Wallpapers.inUse(context) } }

    val at = model.current?.scene ?: 0; val numbers = first || degrees
    val wide = remember(grey) { Shot(scenes.getOrNull(at) ?: Sample.harbour, if (scenes.isEmpty()) 16.0 else hour, grey, still) }
    val lock = remember(grey, hot) { Shot(Sample.evening(hot), EVENING, grey, true, numbers = false) }; val home = remember(grey, hot) { Shot(Sample.evening(hot), EVENING, grey, still, numbers) }
    val marks = remember(grey) { Sample.landmarks.map { (p, h) -> Shot(p, h, grey, true).also { it.layout = SMALL } } }
    LaunchedEffect(scenes, at, wide) { scenes.getOrNull(at)?.let(wide.motion::update) }; LaunchedEffect(numbers, home) { home.motion.numbers(numbers) }
    // Each picture is painted once, from the top down. Then only what moves is painted again, as long as it can be seen.
    val near = with(LocalDensity.current) { 320.dp.roundToPx() }; var ready by remember(wide, home) { mutableStateOf(false) }
    if (tells(2) && wide.layout != null && home.layout != null && lock.layout != null) {
        LaunchedEffect(wide, wide.layout, home, home.layout) {
            for (s in listOf(wide, lock, home) + marks) s.paint(painter); ready = true
            if (!still) { var last = withFrameNanos { it }; while (true) { val now = withFrameNanos { it }; if (now - last < 30_000_000 || !open) continue; val dt = ((now - last) / 1e9).coerceAtMost(.25); last = now
                if (scroll.value < near) wide.paint(painter, dt); if (home.motion.busy) home.paint(painter, dt) } }
        }
        if (still && ready) LaunchedEffect(scenes, at, numbers) { wide.paint(painter); home.paint(painter) }
    }

    BoxWithConstraints(Modifier.fillMaxSize().graphicsLayer { val k = shown(); alpha = k; translationY = (1 - k) * 56.dp.toPx() }.background(inks.dark).pointerInput(Unit) { detectTapGestures {} }.then(if (open) Modifier else Modifier.clearAndSetSemantics {})) {
        val side = maxWidth >= 560.dp
        Page(TITLE, inks, scroll, onClose) {
            Spacer(Modifier.height(6.dp))
            if (tells(2)) Part(inks) {
                Wide(wide, inks, Modifier.fillMaxWidth().height(200.dp))
                Words {
                    val city = model.current?.name.takeIf { scenes.isNotEmpty() }
                    Row { Title("أربعة مشاهد لـ ${city ?: "كل مدينة"}", inks, Modifier.weight(1f).alignByBaseline()); if (city != null) Say("${at + 1} من ${scenes.size}", 14.sp, inks.quiet, Modifier.padding(start = 12.dp).alignByBaseline().clearAndSetSemantics {}) }
                    Say(if (city != null) "لكل مدينة الآن أربعة مشاهد. اختر أحدها هنا، أو لاحقًا من اسم المدينة. تتبعك الأدوات والخلفية." else "اضغط اسم المدينة ثم \"تغيير المشهد\". تتبعك الأدوات والخلفية.", 16.sp, inks.quiet)
                    if (city != null) Tiles(scenes, at, hour, grey, inks, painter, Modifier.padding(top = 16.dp).widthIn(max = 420.dp)) { if (open) model.showScene(it) }
                }
            }
            if (tells(2)) Part(inks) {
                val phones = @Composable { m: Modifier -> Row(m.clearAndSetSemantics { contentDescription = "شاشة القفل دون درجة الحرارة" + if (numbers) "، والشاشة الرئيسية معها" else "" }, Arrangement.spacedBy(10.dp)) {
                    for ((s, name) in listOf(lock to "شاشة القفل", home to "الشاشة الرئيسية")) Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Front(s, s === lock, model.units.clock24); Say(name, 14.sp, inks.quiet, Modifier.padding(top = 6.dp)) } } }
                val words = @Composable { m: Modifier -> Column(m) {
                    if (first) {
                        Title("خلفية متحركة", inks); Say("يمكن للمشهد الآن أن يعيش خلف شاشتك الرئيسية، بالألوان أو بالأبيض والأسود، ويعرض درجة الحرارة هناك بينما تبقى شاشة القفل خالية.", 16.sp, inks.quiet)
                    } else {
                        Title("درجة الحرارة على خلفيتك", inks); Say("تظهر على الشاشة الرئيسية، لا على شاشة القفل.", 16.sp, inks.quiet); Spacer(Modifier.height(6.dp))
                        Flip("درجة الحرارة", "على الشاشة الرئيسية فقط", degrees, inks, 0.dp) { degrees = it; Wallpapers.degrees(context, it) }
                    }
                    if (first || !used) Fill("تعيين الخلفية", inks, Modifier.padding(top = if (first) 16.dp else 8.dp)) { WallpaperSetup.open(context) }
                } }
                if (side) Row(Modifier.padding(24.dp), Arrangement.spacedBy(28.dp), Alignment.CenterVertically) { phones(Modifier.weight(1f)); words(Modifier.weight(1f)) }
                else { phones(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)); words(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = if (first || !used) 22.dp else 10.dp)) }
            }
            if (first) Part(inks) {
                Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp)) { Alert(model, inks) }
                Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp)) { Title("تنبيهات المطر والثلج", inks); Say("إشعار واحد عند اقتراب المطر أو الثلج. ويمكن أيضًا أن ينتظرك طقس اليوم بصمت بين إشعاراتك.", 16.sp, inks.quiet) }
                Asked("تنبيهات الهطول", "يمكنك تغيير هذا من الإعدادات", model.settings.rain, WeatherNotice.RAIN, model, inks, 20.dp) { model.choose(model.settings.copy(rain = it)) }
                Spacer(Modifier.height(8.dp))
            }
            if (tells(2)) Part(inks) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 20.dp).clearAndSetSemantics {}, Arrangement.spacedBy(8.dp)) { for (m in marks) Mark(m, inks) }
                Words {
                    Title("تنوّع أكبر للبلدات", inks)
                    Say(if (first) "صار لمدن أكثر بكثير رسومها الخاصة، وفي بقية الأماكن محطات وأسواق وجسور قديمة وعجلات دوّارة." else "ستة عشر معلمًا جديدًا. اسحب لترى بعضها. وتحتفظ مدن قائمتك بمشاهدها.", 16.sp, inks.quiet)
                    Spacer(Modifier.height(12.dp)); Say("تريد رسمًا خاصًا بمدينتك؟ اترك تعليقًا على GitHub.", 16.sp, inks.light)
                    Press("اطلب رسمًا لمدينتك", inks, Modifier.padding(top = 16.dp)) { context.web(WISH) }
                }
            }
            if (told.any { !it.page }) Part(inks) { Words { Title("إصلاحات وتحسينات", inks); Lines(told, inks, Modifier.padding(top = 8.dp)) } }
            Spacer(Modifier.height(60.dp))
        }
        // Stays in reach however long the page is.
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(inks.dark).pointerInput(Unit) { detectTapGestures {} }.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)).padding(horizontal = 16.dp, vertical = 12.dp), Alignment.Center) { Fill("حسنًا", inks, Modifier.widthIn(max = 640.dp).fillMaxWidth(), onClose) }
    }
}

/** The few lines of versions that only put things right, on a card over the scene. */
@Composable
internal fun BoxScope.Fixes(told: List<News>, inks: Inks4, k: () -> Float, onDone: () -> Unit) = LowCard(inks, k) {
    Say(TITLE, 20.sp, inks.light, Modifier.semantics { heading() }, strong = true); Lines(told, inks, Modifier.padding(top = 12.dp, bottom = 18.dp)); Fill("حسنًا", inks, Modifier.fillMaxWidth(), onDone)
}
/** The newest comes first. */
@Composable
private fun Lines(told: List<News>, inks: Inks4, modifier: Modifier) = Column(modifier, Arrangement.spacedBy(10.dp)) { for (t in told.reversed().flatMap { it.fixes }) Row { Box(Modifier.height(with(LocalDensity.current) { 21.sp.toDp() }), Alignment.Center) { Line(Sign.TICK, inks.light) }; Spacer(Modifier.width(12.dp)); Say(t, 16.sp, inks.quiet) } }

@Composable
private fun Part(inks: Inks4, content: @Composable ColumnScope.() -> Unit) { Card(inks, content); Spacer(Modifier.height(12.dp)) }
@Composable
private fun Words(content: @Composable ColumnScope.() -> Unit) = Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 22.dp), content = content)
@Composable
private fun Title(text: String, inks: Inks4, modifier: Modifier = Modifier) = Say(text, 21.sp, inks.light, modifier.padding(bottom = 4.dp).semantics { heading() }, strong = true)

/** What an alert looks like when Android shows it, with the city that is open. */
@Composable
private fun Alert(model: WeatherModel, inks: Inks4) {
    val grey = LocalGrey.current; val paper = if (grey) Color(0xFFF0F0F0) else Color(0xFFF3F0E8); val ink = if (grey) Color(0xFF2B2B2B) else Color(0xFF23303A); val blue = if (grey) Color(0xFF505050) else Color(0xFF14607F); val clock = model.units.clock24
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(paper).padding(horizontal = 16.dp, vertical = 14.dp).semantics(mergeDescendants = true) {}, Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(blue), Alignment.Center) { Pixels(weatherIcon(Sky.RAIN, false), if (grey) Color.White else Color(0xFFFFF6DA), if (grey) Color(0xFFC8C8C8) else Color(0xFF9AD6D8), dot = 2.5.dp) }
        Column(Modifier.weight(1f)) {
            Say("Skymere، مثال", 13.sp, lerp(ink, paper, .3f)); Say("احتمال أمطار من ${hourName(18, clock).lowercase()}", 16.sp, ink, strong = true)
            Say("بنسبة 80% في ${model.current?.name ?: "مدينتك"}، حتى حوالي ${hourName(21, clock).lowercase()}", 14.5.sp, lerp(ink, paper, .15f), lines = 2)
        }
    }
}

/** A picture of a scene without its bars, which can move. The temperature is only there with [numbers]. */
private class Shot(place: ScenePlace, hour: Double, grey: Boolean, still: Boolean, numbers: Boolean = false) {
    val motion = SceneMotion(place, hour).also { it.calm = true; it.hush = 1f; it.grey = grey; it.still = still; it.numbers(numbers, atOnce = true) }
    var layout by mutableStateOf<SceneLayout?>(null); var print by mutableStateOf<Print?>(null); private set
    private val spare = arrayOfNulls<Bitmap>(3); private var turn = 0
    suspend fun paint(painter: Painter?, seconds: Double = 0.0) { val l = layout ?: return; turn = (turn + 1) % spare.size; painter?.paint(l, motion, seconds, spare[turn])?.let { spare[turn] = it.bitmap; print = it } }
}

/** Where the waterline is in the big picture. */
private const val WATER = .7f
/** One pixel for each cell of a scene that fills so many screen pixels, and how much larger to draw it. The tallest landmarks fit over the water. A low picture shows the scene as the app does on its side. */
internal fun frame(width: Int, height: Int): Pair<SceneLayout, Int> {
    fun zoom(rows: Int) = (height * WATER / rows).toInt().coerceAtLeast(1)
    fun cells(zoom: Int) = ceil(width / zoom.toFloat()).toInt()
    val tall = minOf(ceil(width / 276f).toInt(), zoom(90)).coerceAtLeast(1); if (cells(tall) <= 400) return SceneLayout.wallpaper(cells(tall), 614, .66f, Insets()) to tall
    val low = zoom(67); return SceneLayout.wallpaper(cells(low), (cells(low) - 1).coerceAtMost(400), .66f, Insets()) to low
}

/** The part of a scene around the waterline, over the whole width. */
@Composable
private fun Wide(s: Shot, inks: Inks4, modifier: Modifier) = BoxWithConstraints(modifier.clipToBounds().background(lerp(inks.dark, inks.mid, .6f)).clearAndSetSemantics { contentDescription = "المشهد المختار" }) {
    val (l, zoom) = remember(constraints.maxWidth, constraints.maxHeight) { frame(constraints.maxWidth, constraints.maxHeight) }; SideEffect { s.layout = l }
    Canvas(Modifier.fillMaxSize()) { s.print?.let { drawImage(it.bitmap.asImageBitmap(), dstOffset = IntOffset(0, (size.height * WATER).roundToInt() - l.horizon * zoom), dstSize = IntSize(l.w * zoom, l.h * zoom), filterQuality = FilterQuality.None) } }
}

/** One landmark in a square. */
@Composable
private fun Mark(s: Shot, inks: Inks4) { val x = remember(s) { landmarkX(SMALL, s.motion.place.seed, s.motion.place.look) }; Canvas(Modifier.size(124.dp).clip(RoundedCornerShape(16.dp)).background(lerp(inks.dark, inks.mid, .6f))) { s.print?.let { cut(it.bitmap, x, 100f, .76f) } } }

/** The upper half of a phone with the scene as its wallpaper: the [lock] screen with its clock, or the home screen. Everything on it is laid out as on a real phone, then drawn smaller. */
@Composable
private fun Front(s: Shot, lock: Boolean, clock24: Boolean) = BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(6f / 7).clip(RoundedCornerShape(16.dp))) {
    val w = constraints.maxWidth; val l = remember(w) { SceneLayout.wallpaper(1080, 2400, 2.625f, Insets(0, 100, 0, 0), degrees = true).shrunk(w, w * 20 / 9) }; SideEffect { s.layout = l }; val inks = remember(s) { Inks4(s.motion.palette()) }
    Canvas(Modifier.fillMaxSize().background(inks.dark)) { s.print?.let { drawImage(it.bitmap.asImageBitmap(), dstOffset = IntOffset.Zero, dstSize = IntSize(l.w * l.cell, l.h * l.cell), filterQuality = FilterQuality.None) } }
    CompositionLocalProvider(LocalDensity provides Density(w / 411f, 1f)) {
        val edge = Shadow(inks.dark.copy(alpha = .7f), blurRadius = 8 * w / 411f); fun style(size: Int) = TextStyle(inks.light, size.sp, FontWeight.Medium, fontFamily = Sans, shadow = edge)
        if (lock) Column(Modifier.fillMaxWidth().padding(top = 96.dp), horizontalAlignment = Alignment.CenterHorizontally) { BasicText(if (clock24) "18:05" else "6:05", style = style(92), maxLines = 1); BasicText("الجمعة، 1 يناير", style = style(24), maxLines = 1) }
        else BasicText("الجمعة، 1 يناير", Modifier.padding(start = 28.dp, top = 62.dp), style = style(24), maxLines = 1)
    }
}

package com.biplov.skymere.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biplov.skymere.art.landmarkX
import com.biplov.skymere.gl.GlPainter
import com.biplov.skymere.scene.Insets
import com.biplov.skymere.scene.SceneLayout
import com.biplov.skymere.scene.SceneMotion
import com.biplov.skymere.scene.ScenePlace
import kotlin.math.floor
import kotlin.math.roundToInt

/** How many rows of the whole picture a small one shows, enough for the tallest landmark on a hill. */
private const val ROWS = 124f
private val TILE = RoundedCornerShape(15.dp)

/**
 * A card over the bars with one small picture for each of the city's [scenes]. The big scene behind it shows the one tapped, number [at], right away.
 * [k] runs from 0 to 1 as the card comes up. On a [low] screen it takes less room.
 */
@Composable
internal fun BoxScope.ChangeScene(scenes: List<ScenePlace>, at: Int, hour: Double, grey: Boolean, inks: Inks4, low: Boolean, k: () -> Float, onPick: (Int) -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current; val given = LocalPainter.current; val inspected = LocalInspectionMode.current; val painter = remember { given ?: if (inspected) null else GlPainter(context.applicationContext) }
    DisposableEffect(Unit) { onDispose { painter?.close() } }
    val l = remember { SceneLayout.wallpaper(276, 614, .66f, Insets()) } // a phone in small, one pixel for each cell
    val pictures = remember { mutableStateListOf<Bitmap?>().apply { repeat(scenes.size) { add(null) } } }
    if (painter != null) LaunchedEffect(scenes, grey) { for ((i, p) in scenes.withIndex()) painter.paint(l, SceneMotion(p, hour).apply { calm = true; still = true; this.grey = grey })?.let { pictures[i] = it.bitmap } }
    Column(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp).graphicsLayer { translationY = (1 - k()) * size.height * 1.15f; alpha = (k() * 3).coerceIn(0f, 1f) }
        .widthIn(max = 480.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(lerp(inks.dark, inks.mid, .5f)).verticalScroll(rememberScrollState()).padding(if (low) 14.dp else 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Say("Change scene", 20.sp, inks.light, Modifier.weight(1f).semantics { heading() }, strong = true); Say("${at + 1} of ${scenes.size}", 14.sp, inks.quiet, Modifier.clearAndSetSemantics {}) // the pictures say it themselves
            if (low) Fill("Done", inks, Modifier.padding(start = 16.dp), onDone)
        }
        Row(Modifier.padding(top = 12.dp, bottom = if (low) 0.dp else 16.dp).fillMaxWidth().selectableGroup(), Arrangement.spacedBy(9.dp)) {
            for ((i, p) in scenes.withIndex()) {
                val on = i == at; val x = remember(p) { landmarkX(l, p.seed, p.look) }
                Canvas(Modifier.weight(1f).then(if (low) Modifier.height(72.dp) else Modifier.aspectRatio(78f / 96)).clip(TILE).background(inks.dark).selectable(on, role = Role.RadioButton) { onPick(i) }
                    .semantics { contentDescription = "Scene ${i + 1} of ${scenes.size}" }.border(if (on) 3.dp else 1.dp, inks.light.copy(alpha = if (on) 1f else .2f), TILE)) {
                    val picture = pictures.getOrNull(i) ?: return@Canvas; val zoom = (size.height / ROWS).let { if (it >= 2) floor(it) else it }.coerceAtLeast(size.width / l.w); val wide = (l.w * zoom).roundToInt()
                    val left = (size.width / 2 - x * zoom).toFloat().coerceIn(size.width - wide, 0f); val top = size.height * .82f - l.horizon * zoom
                    drawImage(picture.asImageBitmap(), dstOffset = IntOffset(left.roundToInt(), top.roundToInt()), dstSize = IntSize(wide, (l.h * zoom).roundToInt()), filterQuality = FilterQuality.None)
                }
            }
        }
        if (!low) Fill("Done", inks, Modifier.fillMaxWidth(), onDone)
    }
}

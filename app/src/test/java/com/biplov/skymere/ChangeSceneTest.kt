package com.biplov.skymere

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import com.biplov.skymere.data.Place
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Choosing another scene for a city, from the line in the city menu to the card with the four pictures. */
@RunWith(RobolectricTestRunner::class) @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(sdk = [35], qualifiers = PHONE)
class ChangeSceneTest : ScreenTest() {
    private fun WeatherModel.at() = current!!.scene
    private fun line() = ui.onNodeWithText("Change scene")
    private fun picture(n: Int) = ui.onNodeWithContentDescription("Scene $n of 4")
    private fun gone() = ui.onAllNodesWithContentDescription("Scene 1 of 4").assertCountEquals(0)
    private fun menu(open: Boolean = true) { if (open) ui.onNode(hasClickLabel("Choose a city")).performTouchInput { click() }; settle() }

    @Test fun fromTheMenuToAnotherScene() {
        val m = model(3); val a = app(m); settle(); line().assertHasClickAction(); save("scene-menu", a); line().performClick(); settle()
        ui.onAllNodesWithText("Search").assertCountEquals(0); picture(1).assertIsSelected(); save("scene-card", a)
        picture(3).performClick(); settle(); assertEquals(2, m.at()); picture(3).assertIsSelected(); picture(1).assertIsNotSelected(); assertEquals("only this city", listOf(0, 0), m.places.filter { it.id != m.current!!.id }.map { it.scene })
        ui.onNodeWithText("Done").performClick(); settle(); gone(); ui.onNodeWithContentDescription("Hour of day").assertExists(); assertEquals(2, m.at())
        // It opens again where it was left.
        menu(); line().performClick(); settle(); picture(3).assertIsSelected(); a.onBackPressedDispatcher.onBackPressed(); settle(); gone(); assertFalse(a.isFinishing); assertEquals(2, m.at())
        menu(); line().performClick(); settle(); ui.onRoot().performTouchInput { click(percentOffset(.5f, .4f)) }; settle(); gone()
        // Another city has a scene of its own, and coming back this one still has the third.
        menu(); row("Delhi").performClick(); settle(); assertEquals(0, m.at()); menu(); line().performClick(); settle(); picture(1).assertIsSelected(); picture(4).performClick(); settle(); m.open(m.places.first { it.name == "Mumbai" }); settle(); gone(); assertEquals(2, m.at())
    }
    /** The line is there for a city that is open, not while searching or editing, and not where a widget or the wallpaper asks for a city. */
    @Test fun theLineKeepsOutOfTheWay() {
        val m = model(3); app(m); settle(); ui.onNode(hasSetTextAction()).performTextInput("Le"); settle(); ui.onAllNodesWithText("Change scene").assertCountEquals(0); ui.onNodeWithContentDescription("Clear").performClick(); settle(); line().assertExists()
        row("Delhi").performTouchInput { longClick() }; settle(); ui.onNodeWithText("Edit cities").assertExists(); ui.onAllNodesWithText("Change scene").assertCountEquals(0); ui.onNodeWithText("Done").performClick(); settle(); line().assertExists(); close(); shown = null
        app(model(0)); settle(); ui.onAllNodesWithText("Change scene").assertCountEquals(0)
    }
    /** With real pictures, on phones held both ways, a small one, a tablet, in large letters and in grey. */
    @Test fun looksRightEverywhere() {
        val coast = Place(77, "Margao", "Goa", "India", 15.27, 73.96, 87_650, com.biplov.skymere.art.Facts(10, 140, 5, 2900, 26, 29))
        for ((name, window, scale) in listOf(Triple("phone", PHONE, 1f), Triple("side", SIDE, 1f), Triple("small", "w320dp-h560dp-port-320dpi", 1f), Triple("large", PHONE, 1.6f), Triple("tablet", "w800dp-h1280dp-port-320dpi", 1f), Triple("tablet-side", "w1280dp-h800dp-land-320dpi", 1f), Triple("grey", PHONE, 1f))) {
            RuntimeEnvironment.setFontScale(scale); val m = model(1); m.open(coast); if (name == "grey") m.choose(m.settings.copy(grey = true)); val a = app(m, window, painter = BookPainter(true)); settle(); menu(); line().performClick(); repeat(3) { settle() }; for (n in 1..4) picture(n).assertExists(); ui.onNodeWithText("Done").assertIsDisplayed(); save("scene-card-$name", a); close(); shown = null; RuntimeEnvironment.setFontScale(1f)
        }
    }
}

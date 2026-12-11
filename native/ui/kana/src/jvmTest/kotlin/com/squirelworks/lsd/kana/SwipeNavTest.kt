
package com.squirelworks.lsd.kana

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SwipeNavStepTest {
    @Test
    fun swipeLeftIsPreviousAndSwipeRightIsNext() {
        assertEquals(-1, swipeNavStep(-200f, 100f))
        assertEquals(1, swipeNavStep(200f, 100f))
        assertEquals(0, swipeNavStep(40f, 100f))
        assertEquals(0, swipeNavStep(-40f, 100f))
    }
}

class SwipeNavUiTest {
    private val scripts = parseKanaScripts(java.io.File("../../build/generated-kana/kana.json").readText())
    private val strokes = parseKanaStrokes(java.io.File("../../build/generated-kana/kana-strokes.json").readText())

    @OptIn(ExperimentalTestApi::class)
    private fun androidx.compose.ui.test.ComposeUiTest.openHiraganaDetail() {
        setContent { KanaApp(title = "SquirrelGo Kana", scripts = scripts, strokes = strokes, dark = false) }
        waitForIdle()
        onAllNodesWithText("Hiragana")[0].performClick()
        waitForIdle()
        onNodeWithText("Vowels").performClick()
        waitForIdle()
        onAllNodesWithText("a", substring = false)[0].performClick()
        waitForIdle()
        onNodeWithText("a as in father", substring = false).assertExists("a detail")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun detailScreenSwipesLeftToPreviousAndRightToNext() = runComposeUiTest {
        openHiraganaDetail()

        // Swipe right: forward to the next kana (a -> i).
        onRoot().performTouchInput { swipe(Offset(width * 0.6f, height * 0.6f), Offset(width * 0.9f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("ee as in see, but short", substring = false).assertExists("i detail")

        // Swipe right again: i -> u.
        onRoot().performTouchInput { swipe(Offset(width * 0.6f, height * 0.6f), Offset(width * 0.9f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("oo with relaxed, unrounded lips", substring = false).assertExists("u detail")

        // Swipe left: back to the previous kana (u -> i).
        onRoot().performTouchInput { swipe(Offset(width * 0.9f, height * 0.6f), Offset(width * 0.6f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("ee as in see, but short", substring = false).assertExists("i detail")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun writeScreenSwipesTheSameWay() = runComposeUiTest {
        openHiraganaDetail()
        onNodeWithText("Write it").performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("Write a").assertIsDisplayed()
        // Swipe below the pad, near the top, so the pad's drawing does not take it.
        // Swipe right: forward to the next item.
        onRoot().performTouchInput { swipe(Offset(width * 0.25f, height * 0.12f), Offset(width * 0.75f, height * 0.12f), 300) }
        waitForIdle()
        onNodeWithText("Hiragana · 2 of 5").assertIsDisplayed()

        // Swipe left: back to the previous item.
        onRoot().performTouchInput { swipe(Offset(width * 0.75f, height * 0.12f), Offset(width * 0.25f, height * 0.12f), 300) }
        waitForIdle()
        onNodeWithText("Hiragana · 1 of 5").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun drawingOnTheWritePadDoesNotNavigate() = runComposeUiTest {
        openHiraganaDetail()
        onNodeWithText("Write it").performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("Write a").assertIsDisplayed()

        // A long horizontal stroke on the pad is handwriting, not a swipe.
        onRoot().performTouchInput { swipe(Offset(width * 0.3f, height * 0.5f), Offset(width * 0.8f, height * 0.5f), 300) }
        waitForIdle()
        onNodeWithText("Write a").assertIsDisplayed()
        onAllNodesWithText("Write i").assertCountEquals(0)
    }
}

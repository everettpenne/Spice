package com.everettpenne.spice

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.After
import org.junit.Rule
import org.junit.Test
import java.io.File

/**
 * Plays a film from tools/fake-jellyfin/server.py and turns the phone to landscape, where Spice shows Glass's player: checks the controls are there,
 * opens the tracks panel and the speed panel, and saves a screenshot of each to the app's files/shots.
 */
class GlassPlayerShotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null), "shots").apply { mkdirs() }
    private fun shot(name: String) { rule.waitForIdle(); Thread.sleep(1200); device.takeScreenshot(File(dir, "$name.png")) }
    private fun waitFor(text: String, timeout: Long = 40_000) = rule.waitUntil(timeout) { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    private fun waitForDescription(d: String, timeout: Long = 30_000) = rule.waitUntil(timeout) { rule.onAllNodesWithContentDescription(d).fetchSemanticsNodes().isNotEmpty() }
    private fun clickButton(text: String) = rule.onAllNodesWithText(text).filterToOne(hasClickAction()).performClick()

    @After fun upright() { device.setOrientationNatural(); device.unfreezeRotation() }

    @Test fun landscapeShowsGlassPlayer() {
        val graph = InstrumentationRegistry.getInstrumentation().targetContext.graph
        graph.sessions.signOut()
        waitFor("Your Jellyfin server")
        rule.onNode(hasSetTextAction()).performTextInput("10.0.2.2:8096")
        clickButton("Connect")
        waitFor("Fake Jellyfin")
        rule.onAllNodes(hasSetTextAction())[0].performTextInput("demo")
        rule.onAllNodes(hasSetTextAction())[1].performTextInput("demo")
        clickButton("Sign in")
        waitFor("Continue Watching")
        rule.onNodeWithContentDescription("Library").performClick()
        waitFor("Favorites")
        rule.onNodeWithText("Movies").performClick()
        waitFor("Dune")
        rule.onNodeWithText("Dune").performClick()
        waitFor("Play")
        clickButton("Play")
        waitFor("Direct", 60_000); Thread.sleep(3000)
        shot("g1-portrait-compact")
        device.setOrientationLeft()
        waitForDescription("Audio and subtitles", 40_000)
        shot("g2-landscape-glass")
        java.io.FileOutputStream(File(dir, "g2.xml")).use { device.dumpWindowHierarchy(it) }
        rule.onNodeWithContentDescription("Audio and subtitles").performClick()
        waitFor("Audio and subtitles", 10_000); shot("g3-tracks")
        device.pressBack(); Thread.sleep(800)
        rule.onNodeWithContentDescription("Playback speed").performClick()
        waitFor("Playback speed", 10_000); shot("g4-speed")
    }
}

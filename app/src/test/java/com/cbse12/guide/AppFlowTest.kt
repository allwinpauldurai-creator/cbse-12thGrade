package com.cbse12.guide

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasScrollAction
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Drives the real app, with the real bundled content, on the JVM. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppFlowTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun waitFor(text: String, substring: Boolean = false) =
        rule.waitUntil(5_000) { rule.onAllNodes(hasText(text, substring)).fetchSemanticsNodes().isNotEmpty() }

    @Test fun studentOpensAPhysicsChapterAndItsTabs() {
        waitFor("Physics")
        rule.onNodeWithText("Physics").performClick()

        waitFor("1. Electric Charges and Fields")
        rule.onNodeWithText("1. Electric Charges and Fields").performClick()

        waitFor("In one line")                       // guide rendered from content/guides/physics/01.md
        rule.onNodeWithText("Practice (", substring = true).performClick()
        waitFor("Original practice questions", substring = true)
        rule.onAllNodesWithText("Show answer").onFirst().assertExists()

        rule.onNodeWithText("Papers (", substring = true).performClick()
        waitFor("Topics CBSE sets again and again")   // chapter 1 has recurring sample-paper topics
        rule.onAllNodesWithText("In 3 sample papers").onFirst().assertExists()
    }

    @Test fun hindiSubjectUsesHindiLabels() {
        waitFor("Physics")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Hindi Core", substring = true))
        rule.onNodeWithText("Hindi Core", substring = true).performClick()
        waitFor("प्रश्न-बैंक", substring = true)
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("पाठ्यपुस्तक"))
        rule.onNodeWithText("पाठ्यपुस्तक").performClick()
        waitFor("अध्ययन")
    }

    @Test fun questionBankFiltersByChapter() {
        waitFor("Physics")
        rule.onNodeWithText("Physics").performClick()
        waitFor("Question bank", substring = true)
        rule.onNodeWithText("Question bank", substring = true).performClick()
        waitFor("CBSE sample papers (132)")             // opens on sample papers: no board papers yet
        rule.onAllNodesWithText("CBSE Sample Paper 2026-27 · Q1").onFirst().assertExists()
        rule.onNodeWithText("Practice (32)").performClick()
        waitFor("Original practice questions", substring = true)
    }
}

package com.minacoffee.counter

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import org.junit.Rule
import org.junit.rules.TestName
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// The base of every test that prints output for the book. Tests run on the JVM with Robolectric:
// the real Android and Compose code, real fonts (native graphics), and a phone-sized screen.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
abstract class BookTest {
    @get:Rule val rule = createComposeRule()

    @get:Rule val testName = TestName()

    // One output line, tagged with the test's name, so the book can find it.
    fun show(line: String) = println("⟦${testName.methodName}⟧ $line")

    // Every text on screen, top to bottom, one "text:" line each. Dialogs, menus, and sheets
    // are windows of their own: their texts follow the screen's.
    fun showTexts() {
        rule.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap {
            texts(it)
        }.filter {
            it.isNotEmpty()
        }.forEach {
            show("text: $it")
        }
    }

    private fun texts(node: SemanticsNode): List<String> {
        val own = node.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty() +
            listOfNotNull(node.config.getOrNull(SemanticsProperties.EditableText)?.text)
        return own + node.children.flatMap { texts(it) }
    }

    // A node's size in dp, like "header: 412 x 88".
    fun showSize(label: String, node: SemanticsNodeInteraction = rule.onRoot()) {
        val size = node.fetchSemanticsNode().size
        val density = rule.density.density
        show("$label: ${dp(size.width / density)} x ${dp(size.height / density)}")
    }

    // The semantics tree, as accessibility services and tests see it.
    fun showTree(node: SemanticsNodeInteraction = rule.onRoot()) {
        node.printToString().lines().forEach { show(it) }
    }

    private fun dp(value: Float) =
        if (value == value.toInt().toFloat()) "${value.toInt()}" else "%.1f".format(value)
}

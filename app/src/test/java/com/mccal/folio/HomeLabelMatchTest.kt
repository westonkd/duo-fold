package com.mccal.folio

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class HomeLabelMatchTest {
    @get:Rule val compose = createComposeRule()

    private val icon = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    private val settings = AppEntry("com.android.settings/.Settings", "Indstillinger", icon)
    private val mail = AppEntry("com.example.mail/.Main", "Onlime", icon)
    private val folder = FolderEntry("folder:often", "Ofte benyttede", listOf(settings.id, mail.id))

    private fun showRow() = compose.setContent {
        DuoTheme {
            Row(verticalAlignment = Alignment.Top) {
                AppTile(settings, 56f, true, Modifier.width(80.dp).testTag("app"), onClick = {}, onLongClick = {})
                FolderTile(folder, mapOf(settings.id to settings, mail.id to mail), 56f, true, HomeDragState(), 0,
                    Modifier.width(80.dp).testTag("folder"), onClick = {})
            }
        }
    }

    private fun layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        return results.single()
    }

    private fun baselineBelowTile(tile: String, text: String): Float {
        val tileTop = compose.onNodeWithTag(tile).getBoundsInRoot().top
        val label = compose.onNodeWithText(text, useUnmergedTree = true).getBoundsInRoot()
        return (label.top - tileTop).value + with(compose.density) { layoutOf(text).firstBaseline.toDp().value }
    }

    @Test fun `a folder label is drawn in the same text style as an app label`() {
        showRow()
        val app = layoutOf("Indstillinger").layoutInput.style
        val folder = layoutOf("Ofte benyttede").layoutInput.style
        assertEquals("font size", app.fontSize, folder.fontSize)
        assertEquals("line height", app.lineHeight, folder.lineHeight)
        assertEquals("letter spacing", app.letterSpacing, folder.letterSpacing)
        assertEquals("font family", app.fontFamily, folder.fontFamily)
        assertEquals("font weight", app.fontWeight, folder.fontWeight)
        assertEquals("shadow", app.shadow, folder.shadow)
        assertEquals("color", app.color, folder.color)
        assertEquals("line height style", app.lineHeightStyle, folder.lineHeightStyle)
        assertEquals("platform style", app.platformStyle, folder.platformStyle)
    }

    @Test fun `a folder label sits the same distance below its icon as an app label`() {
        showRow()
        assertEquals(baselineBelowTile("app", "Indstillinger"), baselineBelowTile("folder", "Ofte benyttede"), .01f)
    }

    @Test fun `folder and app labels take the same height in the row`() {
        showRow()
        val app = compose.onNodeWithText("Indstillinger", useUnmergedTree = true).getBoundsInRoot()
        val folder = compose.onNodeWithText("Ofte benyttede", useUnmergedTree = true).getBoundsInRoot()
        assertEquals((app.bottom - app.top).value, (folder.bottom - folder.top).value, .01f)
    }
}

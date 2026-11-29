package com.readrai.readr

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.readrai.readr.data.Highlight
import com.readrai.readr.ui.reader.AnnotationCapsule
import com.readrai.readr.ui.reader.AnnotationTarget
import com.readrai.readr.ui.theme.LocalReadingPalette
import com.readrai.readr.ui.theme.ReadrTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnnotationCapsuleTest {
    @get:Rule val compose = createComposeRule()

    @Test fun copyCanBeReachedAtWholePixelDensity() = copyCanBeReached(1f)
    @Test fun copyCanBeReachedAtSamsungDensity() = copyCanBeReached(2.8125f)
    @Test fun copyCanBeReachedAtHighDensity() = copyCanBeReached(3.5f)

    @Test fun removeCanBeReachedAtSamsungDensity() {
        var copies = 0
        var removals = 0
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(2.8125f, 1f)) {
                ReadrTheme {
                    Box(Modifier.width(80.dp)) {
                        AnnotationCapsule(
                            target = AnnotationTarget.Existing(Highlight("mark", 0, 0, 5, "Alice", color = "yellow", createdAt = "2026-11-29T00:00:00Z")),
                            palette = LocalReadingPalette.current,
                            onHighlight = {},
                            onCopy = { copies++ },
                            onRemove = { removals++ },
                        )
                    }
                }
            }
        }
        compose.onNodeWithTag("annotation.remove").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals("Remove invokes the correct action", 1, removals)
            assertEquals("Remove must not invoke Copy", 0, copies)
        }
    }

    private fun copyCanBeReached(density: Float) {
        var copies = 0
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density, 1f)) {
                ReadrTheme {
                    Box(Modifier.width(80.dp)) {
                        AnnotationCapsule(
                            target = AnnotationTarget.Selected(0, 0, 5, "Alice"),
                            palette = LocalReadingPalette.current,
                            onHighlight = {},
                            onCopy = { copies++ },
                        )
                    }
                }
            }
        }
        compose.onNodeWithTag("annotation.copy").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("The last control remains reachable and functional", 1, copies) }
    }
}

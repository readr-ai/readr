package com.readrai.readr

import android.view.WindowManager
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Manual comparison: run the same real-model checks with the actual app visible. */
@ModelDownloadTest
@RunWith(AndroidJUnit4::class)
class KokoroForegroundAudioTest {
    @get:Rule val activity = ActivityScenarioRule(MainActivity::class.java)

    private fun requireForeground() {
        activity.scenario.onActivity {
            assertTrue("Unlock the phone and keep Readr visible for this measurement", it.window.decorView.hasWindowFocus())
            it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    @Test fun importedBookAudioWithReadrVisible() {
        requireForeground()
        KokoroAudioTest().realImportedBookProducesNonSilentKokoroAudio()
    }

    @Test fun headingAndLongSentenceWithReadrVisible() {
        requireForeground()
        KokoroAudioTest().shortChapterHeadingStartsAndFinishesRealPlayback()
    }
}

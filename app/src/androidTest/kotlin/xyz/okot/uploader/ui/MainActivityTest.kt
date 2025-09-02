package xyz.okot.uploader.ui

import android.app.Activity
import android.app.Instrumentation.ActivityResult
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class MainActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule(MainActivity::class.java)

    @Before
    fun setUp() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun shouldDisplayAppName() {
        with(composeTestRule) {
            onNodeWithText("Photo Uploader").assertIsDisplayed()
        }
    }

    @Test
    fun shouldSelectPendingTab() {
        with(composeTestRule) {
            onNodeWithText("Pending").assertIsSelected()
        }
    }


    @Test
    fun shouldSwitchToUploadedTab() {
        with(composeTestRule) {
            onNodeWithText("Uploaded").performClick()
            onNodeWithText("No photos uploaded").assertIsDisplayed()
        }
    }

    @Test
    fun shouldDisplaySelectedPhotos() {
        val resultData = Intent().apply { data = Uri.EMPTY }
        intending(IntentMatchers.hasAction("android.provider.action.PICK_IMAGES"))
            .respondWith(ActivityResult(Activity.RESULT_OK, resultData))

        with(composeTestRule) {
            onNodeWithContentDescription("Add Photos").performClick()
            waitUntilAtLeastOneExists(hasContentDescription("Queued"), 1000)
        }
    }
}
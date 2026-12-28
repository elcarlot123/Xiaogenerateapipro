package com.example

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.view.WindowManager
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  private val validChallenge =
    "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff" +
      "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff"
  private val validNonce = "deadbeef0123456789abcdef"
  private val dummySecret = "dummy-test-secret-do-not-use"
  private val expectedOpenSslSignature =
    "557357032368042fd2c1f808959f1c77b0c27ea7c86558bd1a219961c52e390b"

  @Test
  fun `manifest omits internet permission and disables backup`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val pkgInfo = context.packageManager.getPackageInfo(
      context.packageName,
      PackageManager.GET_PERMISSIONS,
    )
    val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
    assertFalse("INTERNET permission must not be requested", permissions.contains(Manifest.permission.INTERNET))
    assertEquals(
      "App backup must be disabled",
      0,
      context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP,
    )
    assertEquals("Xiao Generate HMAC", context.getString(R.string.app_name))
  }

  @Test
  fun `activity enables FLAG_SECURE window flag`() {
    composeTestRule.waitForIdle()
    val flags = composeTestRule.activity.window.attributes.flags
    assertTrue(
      "FLAG_SECURE must be enabled on MainActivity",
      (flags and WindowManager.LayoutParams.FLAG_SECURE) != 0,
    )
  }

  @Test
  fun `full flow generates exact signature copies only signature and clear all resets`() {
    composeTestRule.waitForIdle()

    // Initially Generate and Copy are disabled
    composeTestRule.onNodeWithTag("generate_signature_button").performScrollTo().assertIsNotEnabled()
    composeTestRule.onNodeWithTag("copy_signature_button").performScrollTo().assertIsNotEnabled()

    // Enter secret and valid challenge payload
    composeTestRule.onNodeWithTag("secret_input").performScrollTo().performTextInput(dummySecret)
    composeTestRule.onNodeWithTag("challenge_input").performScrollTo()
      .performTextInput("challenge_hex=$validChallenge\nnonce=$validNonce")

    composeTestRule.waitForIdle()

    // Generate button becomes enabled and produces OpenSSL-matching signature
    composeTestRule.onNodeWithTag("generate_signature_button").performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.waitForIdle()

    // Copy signature copies ONLY the exact 64-char hex string (never the secret)
    composeTestRule.onNodeWithTag("copy_signature_button").performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.waitForIdle()

    val clipboard = composeTestRule.activity.getSystemService(ClipboardManager::class.java)
    val copied = clipboard?.primaryClip?.getItemAt(0)?.text?.toString()
    assertEquals(expectedOpenSslSignature, copied)
    assertNotEquals(dummySecret, copied)

    // Advance past short snackbar overlay so bottom Clear All button is unobstructed
    composeTestRule.mainClock.advanceTimeBy(5_000L)
    composeTestRule.waitForIdle()

    // Clear all disables buttons again
    composeTestRule.onNodeWithTag("clear_all_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("generate_signature_button").performScrollTo().assertIsNotEnabled()
    composeTestRule.onNodeWithTag("copy_signature_button").performScrollTo().assertIsNotEnabled()
  }
}

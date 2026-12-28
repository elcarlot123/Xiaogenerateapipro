package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.MainScreen
import com.example.ui.MainViewModel
import com.example.ui.theme.XiaoGenerateHmacTheme

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    // Protect ADMIN_HMAC_SECRET from screenshots, screen recording, and recents thumbnails.
    window.setFlags(
      WindowManager.LayoutParams.FLAG_SECURE,
      WindowManager.LayoutParams.FLAG_SECURE,
    )
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      XiaoGenerateHmacTheme {
        MainScreen(viewModel = viewModel)
      }
    }
  }

  override fun onStop() {
    super.onStop()
    // Clear secret & signature when leaving/closing the app, without wiping during rotation.
    if (!isChangingConfigurations) {
      viewModel.onAppStopped()
    }
  }
}

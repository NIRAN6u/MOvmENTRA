package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.MovmentraContainer
import com.example.studio.StudioViewModel
import com.example.studio.StudioViewModelFactory
import com.example.ui.StudioShell
import com.example.ui.theme.MovmentraTheme

class MainActivity : ComponentActivity() {
  private lateinit var container: MovmentraContainer

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    container = MovmentraContainer(applicationContext)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      MovmentraTheme {
        val studioViewModel: StudioViewModel = viewModel(
          factory = StudioViewModelFactory(container),
        )
        StudioShell(viewModel = studioViewModel)
      }
    }
  }

  override fun onStart() {
    super.onStart()
    if (::container.isInitialized) {
      container.networkMonitor.start()
    }
  }

  override fun onStop() {
    if (::container.isInitialized) {
      container.networkMonitor.stop()
    }
    super.onStop()
  }
}

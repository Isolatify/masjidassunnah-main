package com.masjidassunnah.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.masjidassunnah.app.state.AppViewModel
import com.masjidassunnah.app.ui.screens.RootScreen
import com.masjidassunnah.app.ui.theme.AppTheme
import com.masjidassunnah.app.ui.theme.Motion

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Motion.init(this)

        // The green header runs behind the status bar with light icons; the page
        // body is white, so the navigation bar stays dark-on-light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )

        setContent {
            AppTheme {
                RootScreen(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The countdown ticker only runs while the app is actually in front.
        viewModel.setAppVisible(true)
    }

    override fun onPause() {
        viewModel.setAppVisible(false)
        super.onPause()
    }
}

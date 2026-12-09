package com.aim.games

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.aim.games.ui.AimsTheme
import com.aim.games.ui.AppRoot

/**
 * Native app shell. Home / Library / Multiplayer / Profile are native screens;
 * every game opens in its own [GameActivity].
 */
class MainActivity : AppCompatActivity() {

    private lateinit var updater: UpdateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        updater = UpdateManager(this)
        setContent {
            AimsTheme {
                AppRoot(onCheckUpdates = { updater.check(manual = true) })
            }
        }
        updater.check(manual = false)
    }

    override fun onDestroy() {
        updater.cleanup()
        super.onDestroy()
    }
}

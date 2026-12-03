package app.chamcong

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import app.chamcong.location.LocationSiteResolver
import app.chamcong.ui.AdaptiveShell
import app.chamcong.ui.MonthReportScreen
import app.chamcong.ui.theme.ChamCongTheme
import kotlinx.coroutines.launch

/** AppCompatActivity so AppCompatDelegate.setApplicationLocales updates launcher label. */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent {
            ChamCongTheme {
                AdaptiveShell {
                    MonthReportScreen()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh GPS every time the app comes to foreground.
        lifecycleScope.launch {
            LocationSiteResolver.refreshOnAppOpen(applicationContext)
        }
    }
}

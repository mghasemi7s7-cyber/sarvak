package ir.sarvak.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.ui.navigation.SarvakMain
import ir.sarvak.app.ui.theme.SarvakTheme

class MainActivity : FragmentActivity() {
    private var openEntryUuid by mutableStateOf<String?>(null)
    private var openContactUuid by mutableStateOf<String?>(null)
    private var themeModeState by mutableStateOf(ThemeMode.SYSTEM)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) intent?.let { readTarget(it) }
        val app = application as SarvakApp
        themeModeState = app.repository.prefs.themeMode

        setContent {
            SarvakTheme(themeMode = themeModeState) {
                SarvakMain(
                    repository = app.repository,
                    themeMode = themeModeState,
                    openEntryUuid = openEntryUuid,
                    onEntryOpened = { openEntryUuid = null },
                    openContactUuid = openContactUuid,
                    onContactOpened = { openContactUuid = null },
                    onThemeChange = { newMode ->
                        app.repository.prefs.themeMode = newMode
                        themeModeState = newMode
                    }
                )
            }
        }
    }

    /** لمس اعلان وقتی برنامه باز است. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readTarget(intent)
    }

    private fun readTarget(intent: Intent) {
        intent.getStringExtra(EXTRA_OPEN_ENTRY)?.let { openEntryUuid = it }
        intent.getStringExtra(EXTRA_OPEN_CONTACT)?.let { openContactUuid = it }
    }

    companion object {
        const val EXTRA_OPEN_ENTRY = "open_entry"
        const val EXTRA_OPEN_CONTACT = "open_contact"
    }
}

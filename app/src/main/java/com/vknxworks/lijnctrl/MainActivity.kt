package com.vknxworks.lijnctrl

import com.vknxworks.lijnctrl.ui.components.NotSavedNotice
import com.vknxworks.lijnctrl.ui.components.SettingsNotice
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.lijnctrl.ui.lock.AppLockOverlay
import com.vknxworks.lijnctrl.ui.lock.ScreenPrivacy
import com.vknxworks.lijnctrl.ui.lock.WindowPrivacy
import com.vknxworks.lijnctrl.ui.lock.lockCovering
import com.vknxworks.lijnctrl.ui.lock.lockLocked
import com.vknxworks.lijnctrl.ui.nav.AppRoot
import com.vknxworks.lijnctrl.ui.theme.LijnCtrlTheme
import kotlinx.coroutines.launch

/** The Ctrl backgrounds (dark #08080A, light #F5F5F1), also behind the status and navigation bars. */
private const val BAR_DARK = 0xFF08080A.toInt()
private const val BAR_LIGHT = 0xFFF5F5F1.toInt()

/**
 * Whether this process has shown the app before. Opened from the recent apps after Android ended it, the app comes back
 * with its saved state: that is opening it too, turning the phone isn't.
 */
private var openedBefore = false

class MainActivity : ComponentActivity() {
    /** The activity is finishing: nothing new (lock screen, dialogs) is drawn on its window any more. */
    private var closing by androidx.compose.runtime.mutableStateOf(false)

    override fun onPause() {
        super.onPause()
        if (isFinishing) closing = true
    }

    override fun onStop() {
        if (isFinishing) closing = true
        super.onStop()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Recents shows a blank card until the settings are read (then "Hide in recent apps" decides).
        setRecentsScreenshotEnabled(false)
        // A "Go home" / "Go to work" shortcut; picked up once the app's screens are shown.
        handledIntents = savedInstanceState?.getStringArrayList("handled_intents").orEmpty()
        if (savedInstanceState == null || isNewIntent(intent)) {
            markHandled(intent)
            com.vknxworks.lijnctrl.ui.nav.LaunchRequests.handle(this, intent)
        }
        val c = container
        // The app was opened: a key that De Lijn refused may be sent once more.
        if (savedInstanceState == null || !openedBefore) c.signIns.newStart()
        openedBefore = true
        // The launcher shortcuts are handed to Android in the background, not while the first screen is being set up.
        c.appScope.launch { com.vknxworks.lijnctrl.ui.plan.Shortcuts.publish(applicationContext) }
        setContent {
            val settings by c.settings.settings.collectAsStateWithLifecycle()
            // Follows the phone's dark/light setting: bars in the background colour, icons light on dark and dark on light.
            val dark = isSystemInDarkTheme()
            DisposableEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose { }
            }
            val covered = lockCovering(c.vault)
            // "Hide in screenshots", screens where the API key is typed or shown and the lock and PIN screens keep the
            // window out of screenshots and recordings; "Hide in recent apps" blanks the recent-apps card.
            val secure = settings.hideScreenshots || covered || ScreenPrivacy.forced > 0
            // With the app lock on, Recents always shows a blank card: a preview there would show what's behind the PIN.
            WindowPrivacy(this, secure, hideRecents = settings.hideRecents || c.vault.enabled)
            // Locked (not just asked for the PIN again): the app's screens aren't composed at all, so dialogs, menus
            // and sheets can't stay usable above the lock screen. Where you were comes back on unlock.
            val locked = lockLocked(c.vault)
            val savedRoot = rememberSaveableStateHolder()
            LijnCtrlTheme(dark) {
                Box(Modifier.fillMaxSize()) {
                    if (!locked) {
                        Box(if (covered) Modifier.fillMaxSize().clearAndSetSemantics { } else Modifier.fillMaxSize()) {
                            savedRoot.SaveableStateProvider("root") { AppRoot() }
                            if (!covered) SettingsNotice(c.settings.safe)
                            NotSavedNotice(c.settings.notSaved)
                        }
                    }
                    // Closing (Back on the first screen, swiped away): the app may lock as it goes, but the lock
                    // screen isn't drawn on a window that's being torn down; the next start opens locked.
                    if (!closing) AppLockOverlay()
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        markHandled(intent)
        setIntent(intent)
        com.vknxworks.lijnctrl.ui.nav.LaunchRequests.handle(this, intent)
    }

    // Intents already taken, kept across process death: a task whose process Android ended in the background comes
    // back with the intent that reopened it (a notification, a shortcut, a link) as its own, and that one must be
    // taken; one taken before the process ended must not be taken twice. Only a hash of each is kept.
    private var handledIntents: List<String> = emptyList()

    private fun intentKey(i: android.content.Intent): String {
        val raw = listOf(i.action, i.dataString, i.type, i.extras?.keySet()?.sorted()?.joinToString(",") { k -> "$k=${i.extras?.get(k)}" })
            .joinToString("|")
        return java.security.MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private fun isNewIntent(i: android.content.Intent?): Boolean =
        i?.action != null && i.action != android.content.Intent.ACTION_MAIN && intentKey(i) !in handledIntents

    private fun markHandled(i: android.content.Intent?) {
        if (i != null) handledIntents = (handledIntents - intentKey(i) + intentKey(i)).takeLast(10)
    }

    override fun onSaveInstanceState(outState: android.os.Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList("handled_intents", ArrayList(handledIntents))
    }
}

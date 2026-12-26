package com.vknxworks.lijnctrl.ui.lock

import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.BoxWithConstraints
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import com.vknxworks.lijnctrl.ui.theme.pulseBackground
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.em
import com.vknxworks.lijnctrl.ui.components.CtrlButton
import com.vknxworks.lijnctrl.ui.theme.CtrlColors
import com.vknxworks.lijnctrl.ui.theme.CtrlType
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.container
import com.vknxworks.lijnctrl.data.lock.LockVault
import com.vknxworks.lijnctrl.ui.components.ConfirmDialog
import com.vknxworks.lijnctrl.ui.components.PillButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import javax.crypto.Cipher
import kotlin.math.roundToInt

/**
 * App lock state: whether the app is unlocked, and when it locks again. The secrets live in [LockVault].
 * Locking wipes the vault key from memory, so the saved API key can't be read until the next unlock.
 * The shared Ctrl series lock (same behaviour as NaviCtrl, MemoCtrl, ProxCtrl and TrueCtrl).
 */
object AppLock {
    var unlocked by mutableStateOf(false)
        private set

    /** The way back in after the PIN's key was lost: a PIN has to be chosen before the app shows anything. */
    enum class Renew {
        /** Opened with the fingerprint: nothing is lost. */
        FINGERPRINT,

        /** The phone's owner confirmed a reset of the lock: the app's own data stays. */
        RESET,
    }

    var renewing by mutableStateOf<Renew?>(null)

    /** Goes up every time the app locks, so the lock screen offers the fingerprint once per lock. */
    var lockCount by mutableIntStateOf(0)
        private set

    /** A PIN screen shown on top of the app: turning the lock on or off, or changing the PIN. */
    var request by mutableStateOf<PinRequest?>(null)

    /** The PIN (or fingerprint) was right for a [PinRequest.CONFIRM]; whoever asked sets it back. */
    var confirmed by mutableStateOf(false)

    /** Set by the app: wipes the vault key and drops the API key from memory. */
    var onLocked: () -> Unit = {}

    /**
     * Goes up every time you come back to the app after really leaving it (not for the fingerprint prompt
     * itself), so the lock screen offers the fingerprint again on every return, not just once per lock.
     */
    var returns by mutableIntStateOf(0)
        private set

    /** The fingerprint or screen lock prompt that is open right now, if any. */
    private var promptSignal: CancellationSignal? = null
    private var promptStartedAt = 0L
    private var promptGeneration = 0

    /**
     * A prompt is open. Some phones drop a prompt without ever answering (for example one asked for while
     * the app was still coming back on screen); such a prompt stops counting after a minute, and asking
     * again always replaces it, so it can never block fingerprint unlock until the app is closed.
     */
    private val authenticating: Boolean
        get() = promptSignal != null && SystemClock.elapsedRealtime() - promptStartedAt < PROMPT_STALE_MS

    private const val PROMPT_STALE_MS = 60_000L

    /**
     * Starts tracking a new prompt, replacing one that is still marked as open (its late answer, if any, is
     * ignored). The returned check is true once, and only for the newest prompt.
     */
    private fun openPrompt(): Pair<CancellationSignal, () -> Boolean> {
        promptSignal?.let { runCatching { it.cancel() } }
        val generation = ++promptGeneration
        val signal = CancellationSignal()
        promptSignal = signal
        promptStartedAt = SystemClock.elapsedRealtime()
        val finish: () -> Boolean = {
            if (generation != promptGeneration || promptSignal !== signal) {
                false
            } else {
                promptSignal = null
                true
            }
        }
        return signal to finish
    }

    private var backgroundAt = 0L
    private var expectReturnAt = 0L

    /**
     * The app itself is opening another app (file picker, share sheet, browser, Android settings). That
     * trip doesn't count as leaving, so you don't have to unlock again when you come back.
     */
    fun expectReturn() {
        expectReturnAt = SystemClock.elapsedRealtime()
    }

    /** The current trip away was started by the app itself (picker, share sheet, browser …). */
    private var exemptTrip = false

    fun onBackground(enabled: Boolean, timeoutMillis: Long) {
        if (authenticating) return
        // Left without choosing a PIN: closed again, and the same way opens it next time as well.
        if (renewing != null) lock()
        backgroundAt = SystemClock.elapsedRealtime()
        // Only right after the app opened something itself; leaving later still counts.
        exemptTrip = expectReturnAt > 0 && backgroundAt - expectReturnAt < 5_000
        expectReturnAt = 0L
        // "As soon as you leave" locks right away, so the key is gone while the app is in the background.
        if (enabled && unlocked && timeoutMillis == 0L && !exemptTrip) lock()
    }

    fun onForeground(enabled: Boolean, timeoutMillis: Long) {
        val since = backgroundAt
        val exempt = exemptTrip
        backgroundAt = 0L
        expectReturnAt = 0L
        exemptTrip = false
        if (since > 0) returns++
        if (!enabled || !unlocked || since <= 0 || timeoutMillis < 0) return
        // A trip the app started still locks if you stay away long: after 5 minutes, or the chosen time if longer.
        val limit = if (exempt) maxOf(timeoutMillis, EXEMPT_TRIP_MAX) else timeoutMillis
        if (SystemClock.elapsedRealtime() - since >= limit) lock()
    }

    private const val EXEMPT_TRIP_MAX = 5 * 60_000L

    fun lock() {
        unlocked = false
        renewing = null
        lockCount++
        request = null
        confirmed = false
        onLocked()
    }

    fun markUnlocked() {
        backgroundAt = 0L
        renewing = null
        unlocked = true
    }

    /** Only class 3 ("strong") biometrics: camera-only face unlock can be fooled by a photo. */
    fun biometricAvailable(context: Context): Boolean = runCatching {
        context.getSystemService(BiometricManager::class.java)
            ?.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
    }.getOrDefault(false)

    /**
     * Shows the fingerprint prompt for [cipher], a Keystore key that only works after a strong match.
     * [onSuccess] gets the unlocked cipher; [onError] gets a message, or null when cancelled.
     */
    fun biometricPrompt(
        activity: Activity,
        title: String,
        subtitle: String,
        cipher: Cipher,
        onError: (String?) -> Unit = {},
        onSuccess: (Cipher) -> Unit,
    ) {
        // Replaces a prompt that is still marked as open; its late answer (if any) is ignored.
        val (signal, finish) = openPrompt()
        try {
            val prompt = BiometricPrompt.Builder(activity)
                .setTitle(title)
                .setSubtitle(subtitle)
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .setNegativeButton(activity.getString(R.string.lock_use_pin), activity.mainExecutor) { _, _ ->
                    if (finish()) onError(null)
                }
                .build()
            prompt.authenticate(
                BiometricPrompt.CryptoObject(cipher),
                signal,
                activity.mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        if (!finish()) return
                        val c = result.cryptoObject?.cipher
                        if (c != null) onSuccess(c) else onError(activity.getString(R.string.lock_fingerprint_failed))
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (!finish()) return
                        val cancelled = errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                            errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                        onError(if (cancelled) null else errString.toString())
                    }
                },
            )
        } catch (e: Exception) {
            if (finish()) onError(e.message ?: activity.getString(R.string.lock_fingerprint_failed))
        }
    }

    /** The phone has a screen lock (PIN, pattern or password) that can confirm it's the owner. */
    fun screenLockSet(context: Context): Boolean = runCatching {
        context.getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true
    }.getOrDefault(true)

    /**
     * The phone's own screen lock (or a strong fingerprint). Only used for "Forgot PIN?", so that resetting the
     * app lock isn't open to anyone who picks up the unlocked phone. [onResult] gets null when confirmed, or an
     * error message; cancelling calls [onCancel] instead. Doesn't unlock the app by itself.
     */
    fun screenLockAuthenticate(activity: Activity, onCancel: () -> Unit, onResult: (String?) -> Unit) {
        if (activity.isFinishing || activity.isDestroyed) return
        // Replaces a prompt that is still marked as open; its late answer (if any) is ignored.
        val (signal, finish) = openPrompt()
        try {
            val prompt = BiometricPrompt.Builder(activity)
                .setTitle(activity.getString(R.string.lock_reset_prompt_title))
                .setSubtitle(activity.getString(R.string.lock_reset_prompt_subtitle))
                .setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                )
                .build()
            prompt.authenticate(signal, activity.mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (finish()) onResult(null)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (!finish()) return
                    val cancelled = errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    if (cancelled) onCancel() else onResult(errString.toString())
                }
            })
        } catch (e: Exception) {
            if (finish()) onResult(activity.getString(R.string.lock_reset_prompt_failed))
        }
    }
}

/**
 * Waits until the app is really back on screen: resumed, with its window focused. A prompt asked for earlier
 * (while the app is still coming back from the background) is dropped by the system, on some phones without
 * any answer, which used to leave fingerprint unlock not working until the app was closed.
 */
suspend fun awaitOnScreen(lifecycle: Lifecycle, windowInfo: WindowInfo) {
    lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
    snapshotFlow { windowInfo.isWindowFocused }.first { it }
}

/** What a PIN screen on top of the app is for. */
enum class PinRequest { ENABLE, CHANGE, DISABLE, CONFIRM, FINGERPRINT }

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Whether the app is covered by a lock or PIN screen right now. */
fun lockCovering(vault: LockVault): Boolean = (vault.enabled && !AppLock.unlocked) || AppLock.request != null

/** Locked: the app's screens must not be there at all. */
fun lockLocked(vault: LockVault): Boolean = vault.enabled && !AppLock.unlocked

/**
 * The lock and PIN screens shown on top of the app. The app underneath stays where it was, so
 * nothing you were typing is lost, but it can't be seen or touched.
 */
@Composable
fun AppLockOverlay() {
    val context = LocalContext.current
    val texts = LocalResources.current
    val c = context.container
    val vault = c.vault
    val activity = context.findActivity()
    val renewing = AppLock.renewing
    when {
        vault.enabled && !AppLock.unlocked && renewing != null -> PinSetupScreen(
            vault = vault,
            title = stringResource(R.string.lock_renew_title),
            intro = stringResource(if (renewing == AppLock.Renew.RESET) R.string.lock_renew_intro_reset else R.string.lock_renew_intro, LockVault.PIN_MIN),
            verifyCurrent = false,
            cancellable = false,
            onDone = { pin ->
                if (renewing == AppLock.Renew.RESET) c.replaceLostLock(pin)
                else check(withContext(Dispatchers.Default) { vault.changePin(pin) }) { "locked" }
                // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
                if (vault.isOpen) c.onUnlocked() else AppLock.lock()
            },
            onCancel = {},
        )
        vault.enabled && !AppLock.unlocked -> {
            // Locking as the app closes must not open anything on a window that is going away: the app is locked all
            // the same, and opens on the lock screen next time.
            if (activity == null || !(activity.isFinishing || activity.isDestroyed)) PinLockScreen()
            else Box(Modifier.fillMaxSize())
        }
        else -> when (AppLock.request) {
            PinRequest.ENABLE -> PinSetupScreen(
                vault = vault,
                title = stringResource(R.string.lock_choose_pin),
                intro = stringResource(R.string.lock_enable_intro, LockVault.PIN_MIN),
                verifyCurrent = false,
                cancellable = true,
                onDone = { pin -> c.enableLock(pin); AppLock.request = null },
                onCancel = { AppLock.request = null },
            )
            PinRequest.CHANGE -> PinSetupScreen(
                vault = vault,
                title = stringResource(R.string.lock_change_pin),
                intro = stringResource(R.string.lock_change_intro, LockVault.PIN_MIN),
                verifyCurrent = true,
                cancellable = true,
                onDone = { pin ->
                    // Locked meanwhile: the old PIN stays, and saying nothing would look as if the new one counts.
                    check(withContext(Dispatchers.Default) { vault.changePin(pin) }) { "locked" }
                    AppLock.request = null
                },
                onCancel = { AppLock.request = null },
            )
            PinRequest.DISABLE -> PinSetupScreen(
                vault = vault,
                title = stringResource(R.string.lock_turn_off),
                intro = stringResource(R.string.lock_turn_off_intro),
                verifyCurrent = true,
                verifyOnly = true,
                cancellable = true,
                onDone = { withContext(Dispatchers.Default) { c.disableLock() }; AppLock.request = null },
                onCancel = { AppLock.request = null },
            )
            PinRequest.CONFIRM -> PinSetupScreen(
                vault = vault,
                title = stringResource(R.string.keys_confirm_title),
                intro = stringResource(R.string.keys_confirm_intro),
                verifyCurrent = true,
                verifyOnly = true,
                fingerprint = true,
                cancellable = true,
                onDone = { AppLock.request = null; AppLock.confirmed = true },
                onCancel = { AppLock.request = null },
            )
            // With the PIN first: an app left open must not let somebody else's finger in for good.
            PinRequest.FINGERPRINT -> PinSetupScreen(
                vault = vault,
                title = stringResource(R.string.lock_fingerprint_enable_title),
                intro = "",
                verifyCurrent = true,
                verifyOnly = true,
                cancellable = true,
                checkPin = vault::allowFingerprint,
                failed = R.string.lock_fingerprint_setup_failed,
                onDone = {
                    // A fresh key each time, bound to the fingerprints the phone knows now.
                    val cipher = checkNotNull(withContext(Dispatchers.Default) { vault.biometricEnrolCipher() })
                    AppLock.biometricPrompt(
                        checkNotNull(activity), texts.getString(R.string.lock_fingerprint_enable_title), texts.getString(R.string.lock_fingerprint_enable_subtitle), cipher,
                        onError = { if (it != null) Toast.makeText(context, it, Toast.LENGTH_LONG).show() },
                    ) { unlocked ->
                        if (!vault.finishBiometricEnrol(unlocked)) Toast.makeText(context, R.string.lock_fingerprint_setup_failed, Toast.LENGTH_SHORT).show()
                    }
                    AppLock.request = null
                },
                onCancel = { AppLock.request = null },
            )
            null -> Unit
        }
    }
}

/** Swallows every touch, so nothing underneath a lock screen can be used. */
@Composable
private fun Modifier.blockTouches(): Modifier =
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }

@Composable
private fun LockBadge() {
    Box(
        Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(CtrlColors.Accent),
        contentAlignment = Alignment.Center,
    ) { Icon(Icons.Outlined.Lock, null, Modifier.size(30.dp), tint = CtrlColors.OnAccent) }
}

/** The lock screen: PIN pad, fingerprint, and "Forgot PIN?". */
@Composable
private fun PinLockScreen() {
    val context = LocalContext.current
    val texts = LocalResources.current
    val c = context.container
    val vault = c.vault
    val activity = context.findActivity()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }
    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }
    var lockout by remember { mutableLongStateOf(vault.lockoutRemaining()) }
    var forgetting by remember { mutableStateOf(false) }
    // The second question: for good?
    var sure by remember { mutableStateOf(false) }
    // The key behind the PIN can't be used, so no PIN opens this lock; the app's own data is still there.
    var keyLost by remember { mutableStateOf(vault.pinKeyLost) }
    var tryPin by remember { mutableStateOf(false) }
    var asking by remember { mutableStateOf(false) }
    // The fingerprint was asked for and can't open it either.
    var fingerprintFailed by remember { mutableStateOf(false) }
    var resetting by remember { mutableStateOf(false) }
    val bioAvailable = remember(AppLock.lockCount, AppLock.returns) {
        vault.biometricEnabled && AppLock.biometricAvailable(context) && !vault.pinRequired()
    }

    LaunchedEffect(lockout > 0) {
        while (lockout > 0) {
            delay(500)
            lockout = vault.lockoutRemaining()
        }
    }

    fun askFingerprint() {
        val a = activity ?: return
        // Never on a screen that's closing: Android refuses the prompt there.
        if (a.isFinishing || a.isDestroyed) return
        val cipher = runCatching { vault.biometricUnlockCipher() }.getOrNull() ?: run {
            message = when {
                vault.fingerprintsChanged -> texts.getString(if (vault.pinKeyLost) R.string.lock_lost_fingerprint_changed else R.string.lock_fingerprint_changed)
                vault.pinKeyLost -> texts.getString(R.string.lock_lost_fingerprint_failed)
                else -> null
            }
            if (vault.pinKeyLost) fingerprintFailed = true
            return
        }
        AppLock.biometricPrompt(
            a,
            texts.getString(R.string.lock_prompt_title),
            texts.getString(R.string.lock_prompt_subtitle),
            cipher,
            onError = { message = it },
        ) { unlocked ->
            when {
                !vault.unlockWithBiometric(unlocked) -> {
                    message = texts.getString(if (vault.pinKeyLost) R.string.lock_lost_fingerprint_failed else R.string.lock_fingerprint_failed)
                    if (vault.pinKeyLost) fingerprintFailed = true
                }
                vault.pinKeyLost -> AppLock.renewing = AppLock.Renew.FINGERPRINT
                else -> c.onUnlocked()
            }
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val windowInfo = LocalWindowInfo.current
    // Offered on every lock and every time you come back to the lock screen, once the app is really on screen.
    LaunchedEffect(AppLock.lockCount, AppLock.returns) {
        // Asked of the secure hardware itself, before any PIN: a phone update can make the key behind it useless.
        keyLost = withContext(Dispatchers.Default) { vault.checkPinKey() } == LockVault.PinKey.Lost
        if (keyLost || !bioAvailable) return@LaunchedEffect
        awaitOnScreen(lifecycle, windowInfo)
        askFingerprint()
    }

    fun submit() {
        if (checking || lockout > 0 || pin.length < LockVault.PIN_MIN) return
        val entered = pin
        checking = true
        scope.launch {
            // Slow on purpose (it makes guessing slow too), so off the main thread.
            val result = withContext(Dispatchers.Default) { vault.unlockWithPin(entered) }
            checking = false
            pin = ""
            when (result) {
                LockVault.PinResult.Ok -> c.onUnlocked()
                LockVault.PinResult.NotTried -> {
                    keyLost = withContext(Dispatchers.Default) { vault.checkPinKey() } == LockVault.PinKey.Lost
                    tryPin = false
                    message = if (keyLost) null else texts.getString(R.string.lock_no_answer)
                }
                LockVault.PinResult.Wrong, LockVault.PinResult.LockedOut -> {
                    keyLost = withContext(Dispatchers.Default) { vault.checkPinKey() } == LockVault.PinKey.Lost
                    if (keyLost) tryPin = false
                    lockout = vault.lockoutRemaining()
                    message = if (keyLost) null else texts.getString(R.string.lock_wrong_pin)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    for (x in listOf(18f, -14f, 10f, -6f, 0f)) shake.animateTo(x, tween(45))
                }
            }
        }
    }

    BackHandler { activity?.moveTaskToBack(true) }
    if (keyLost && !tryPin) {
        val fingerprint = vault.biometricEnabled && AppLock.biometricAvailable(context)
        val ownerKnown = remember(AppLock.returns) { AppLock.screenLockSet(context) }
        KeyLostScreen(
            message = stringResource(R.string.lock_key_lost) + " " + stringResource(
                when {
                    fingerprint && !fingerprintFailed -> R.string.lock_key_lost_fingerprint
                    ownerKnown -> R.string.lock_key_lost_reset
                    else -> R.string.lock_key_lost_forgot
                },
            ),
            error = message,
        ) {
            if (fingerprint) {
                PillButton(
                    stringResource(R.string.lock_use_fingerprint),
                    onClick = { message = null; askFingerprint() },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Outlined.Fingerprint,
                )
            }
            TextButton(
                enabled = !asking,
                onClick = {
                    asking = true
                    message = null
                    scope.launch {
                        keyLost = withContext(Dispatchers.Default) { vault.checkPinKey() } == LockVault.PinKey.Lost
                        asking = false
                        if (keyLost) message = texts.getString(R.string.lock_key_still_lost)
                    }
                },
            ) { Text(stringResource(R.string.lock_try_again), color = CtrlColors.AccentText) }
            TextButton(onClick = { message = null; tryPin = true }) { Text(stringResource(R.string.lock_try_pin), color = CtrlColors.AccentText) }
            // Only when the fingerprint doesn't do: these two lose something.
            if (!fingerprint || fingerprintFailed) {
                if (ownerKnown) TextButton(onClick = { resetting = true }) { Text(stringResource(R.string.lock_reset_keep), color = CtrlColors.Muted) }
                else TextButton(onClick = { forgetting = true }) { Text(stringResource(R.string.lock_forgot), color = CtrlColors.Muted) }
            }
        }
    } else PinPadScreen(
        title = stringResource(R.string.lock_locked),
        message = when {
            lockout > 0 -> stringResource(R.string.lock_too_many, ((lockout + 999) / 1000).toInt())
            message != null -> message!!
            vault.biometricEnabled && vault.pinRequired() -> stringResource(R.string.lock_pin_required)
            else -> stringResource(R.string.lock_enter_pin)
        },
        isError = lockout > 0 || message != null,
        pin = pin,
        shake = shake.value,
        checking = checking,
        enabled = lockout == 0L && !checking,
        onDigit = { d ->
            if (pin.length < LockVault.PIN_MAX) {
                message = null
                pin += d
                if (pin.length == vault.pinLength) submit()
            }
        },
        onBackspace = { pin = pin.dropLast(1) },
        onConfirm = ::submit,
        showConfirm = pin.length >= LockVault.PIN_MIN && pin.length != vault.pinLength,
        confirmLabel = stringResource(R.string.lock_ok),
        onBiometric = if (bioAvailable) ({ askFingerprint() }) else null,
        bottom = {
            // With the PIN's key lost, this would erase what can still be kept.
            if (keyLost) TextButton(onClick = { message = null; tryPin = false }) { Text(stringResource(R.string.cancel), color = CtrlColors.Muted) }
            else TextButton(onClick = { sure = false; forgetting = true }) { Text(stringResource(R.string.lock_forgot), color = CtrlColors.Muted) }
        },
    )
    if (resetting) {
        ConfirmDialog(
            title = stringResource(R.string.lock_reset_keep),
            body = stringResource(R.string.lock_reset_keep_body),
            confirm = stringResource(R.string.lock_reset_keep_confirm),
            onDismiss = { resetting = false },
        ) {
            resetting = false
            val a = activity
            // Only the phone's owner may do this. The screen lock may have been taken off meanwhile; then nobody confirms it.
            if (a != null && AppLock.screenLockSet(context)) {
                AppLock.screenLockAuthenticate(a, onCancel = {}) { error ->
                    if (error == null) AppLock.renewing = AppLock.Renew.RESET else message = error
                }
            }
        }
    }
    if (forgetting) {
        GuardedScreen()
        AlertDialog(
            onDismissRequest = { forgetting = false },
            modifier = com.vknxworks.lijnctrl.ui.theme.CtrlDialogModifier,
            title = { Text(stringResource(if (sure) R.string.lock_erase_sure_title else R.string.lock_forgot_title)) },
            text = { Text(stringResource(if (sure) R.string.lock_erase_sure_body else R.string.lock_forgot_body), Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (!sure) {
                            sure = true
                            return@TextButton
                        }
                        forgetting = false
                        val a = activity
                        if (!AppLock.screenLockSet(context)) {
                            // No screen lock on the phone to confirm with: nothing is left to protect after this.
                            c.resetLock()
                        } else if (a != null && !a.isFinishing && !a.isDestroyed) {
                            // Only the phone's owner may reset it: confirm with the phone's own screen lock first.
                            AppLock.screenLockAuthenticate(a, onCancel = {}) { error ->
                                if (error == null) c.resetLock() else message = error
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(if (sure) R.string.lock_forgot_confirm else R.string.lock_erase_continue)) }
            },
            dismissButton = { TextButton(onClick = { forgetting = false }) { Text(stringResource(R.string.lock_cancel)) } },
        )
    }
}

/** Instead of the digits when the phone can't use the key behind the PIN. Scrolls when it doesn't fit. */
@Composable
private fun KeyLostScreen(message: String, error: String?, actions: @Composable () -> Unit) {
    Surface(Modifier.fillMaxSize().blockTouches().pulseBackground(), color = Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground) {
        Box(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(32.dp), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 360.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LockBadge()
                Text("VKNXWORKS · CTRL", style = CtrlType.Label.copy(letterSpacing = 0.18.em), color = CtrlColors.Muted)
                Text(stringResource(R.string.lock_locked), style = MaterialTheme.typography.headlineMedium, color = CtrlColors.OnBackground, textAlign = TextAlign.Center)
                Text(message, style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted, textAlign = TextAlign.Center)
                if (error != null) Text(error, style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Error, textAlign = TextAlign.Center)
                actions()
            }
        }
    }
}

/**
 * Choosing a PIN (twice), changing it (current, then new twice) or confirming it, to turn the lock off or the fingerprint
 * on. [onDone] runs in a coroutine; when it fails, the page stays and says [failed]. While a PIN is checked or saved, Back
 * and Cancel do nothing: it would go on underneath, and count.
 */
@Composable
private fun PinSetupScreen(
    vault: LockVault,
    title: String,
    intro: String,
    verifyCurrent: Boolean,
    cancellable: Boolean,
    onDone: suspend (String) -> Unit,
    onCancel: () -> Unit,
    verifyOnly: Boolean = false,
    /** The fingerprint does as well, when unlocking with it is on (and the PIN isn't due). */
    fingerprint: Boolean = false,
    checkPin: (String) -> LockVault.PinResult = vault::unlockWithPin,
    failed: Int = if (verifyOnly) R.string.lock_off_failed else R.string.lock_save_failed,
) {
    val context = LocalContext.current
    val texts = LocalResources.current
    val activity = context.findActivity()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }
    // 0 = current PIN, 1 = new PIN, 2 = repeat new PIN
    var step by remember { mutableIntStateOf(if (verifyCurrent) 0 else 1) }
    var pin by remember { mutableStateOf("") }
    var first by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    // Only checking the current PIN waits; choosing a new one after the lock was opened another way does not.
    var lockout by remember { mutableLongStateOf(if (verifyCurrent) vault.lockoutRemaining() else 0L) }

    LaunchedEffect(lockout > 0) {
        while (lockout > 0) {
            delay(500)
            lockout = vault.lockoutRemaining()
        }
    }

    BackHandler {
        if (busy) return@BackHandler
        if (cancellable) onCancel() else activity?.moveTaskToBack(true)
    }

    fun wrong(text: String) {
        message = text
        pin = ""
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch { for (x in listOf(18f, -14f, 10f, -6f, 0f)) shake.animateTo(x, tween(45)) }
    }

    fun finish(newPin: String) {
        busy = true
        saving = true
        scope.launch {
            runCatching { onDone(newPin) }.onFailure {
                busy = false
                saving = false
                wrong(texts.getString(failed))
            }
        }
    }

    fun askFingerprint() {
        val a = activity ?: return
        if (busy || a.isFinishing || a.isDestroyed) return
        val cipher = runCatching { vault.biometricUnlockCipher() }.getOrNull() ?: return
        AppLock.biometricPrompt(
            a,
            title,
            intro,
            cipher,
            onError = { message = it },
        ) { unlocked -> if (vault.unlockWithBiometric(unlocked)) finish("") else message = texts.getString(R.string.lock_fingerprint_failed) }
    }
    val bioAvailable = remember { fingerprint && vault.biometricEnabled && AppLock.biometricAvailable(context) && !vault.pinRequired() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val windowInfo = LocalWindowInfo.current
    LaunchedEffect(Unit) {
        if (!bioAvailable) return@LaunchedEffect
        awaitOnScreen(lifecycle, windowInfo)
        askFingerprint()
    }

    fun next() {
        if (busy || lockout > 0) return
        when (step) {
            0 -> {
                if (pin.length < LockVault.PIN_MIN) return
                val entered = pin
                busy = true
                scope.launch {
                    val result = withContext(Dispatchers.Default) { checkPin(entered) }
                    busy = false
                    if (result == LockVault.PinResult.Ok) {
                        pin = ""
                        message = null
                        if (verifyOnly) finish(entered) else step = 1
                    } else {
                        lockout = vault.lockoutRemaining()
                        wrong(texts.getString(if (result == LockVault.PinResult.NotTried) R.string.lock_no_answer else R.string.lock_wrong_pin))
                    }
                }
            }
            1 -> {
                if (pin.length < LockVault.PIN_MIN) return
                if (pin.toSet().size == 1 || "0123456789012".contains(pin) || "9876543210987".contains(pin)) {
                    wrong(texts.getString(R.string.lock_pin_too_easy))
                    return
                }
                first = pin
                pin = ""
                message = null
                step = 2
            }
            else -> {
                if (pin != first) {
                    first = ""
                    step = 1
                    wrong(texts.getString(R.string.lock_pin_mismatch))
                    return
                }
                finish(pin)
            }
        }
    }

    PinPadScreen(
        title = title,
        message = when {
            saving -> stringResource(R.string.lock_saving)
            lockout > 0 -> stringResource(R.string.lock_too_many, ((lockout + 999) / 1000).toInt())
            message != null -> message!!
            step == 0 -> if (verifyOnly) intro else stringResource(R.string.lock_enter_current_pin)
            step == 1 -> intro
            else -> stringResource(R.string.lock_repeat_pin)
        },
        isError = !saving && (lockout > 0 || message != null),
        pin = pin,
        shake = shake.value,
        checking = busy,
        enabled = !busy && lockout == 0L,
        onDigit = { d -> if (pin.length < LockVault.PIN_MAX) { message = null; pin += d } },
        onBackspace = { pin = pin.dropLast(1) },
        onConfirm = ::next,
        showConfirm = pin.length >= LockVault.PIN_MIN,
        confirmLabel = stringResource(if (step == 2 || (step == 0 && verifyOnly)) R.string.lock_done else R.string.lock_next),
        onBiometric = if (bioAvailable) ({ askFingerprint() }) else null,
        bottom = { if (cancellable) TextButton(onClick = onCancel, enabled = !busy) { Text(stringResource(R.string.lock_cancel)) } },
    )
}

@Composable
private fun PinPadScreen(
    title: String,
    message: String,
    isError: Boolean,
    pin: String,
    shake: Float,
    checking: Boolean,
    enabled: Boolean,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit,
    showConfirm: Boolean,
    confirmLabel: String,
    onBiometric: (() -> Unit)? = null,
    bottom: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    fun digit(d: Char) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onDigit(d)
    }
    // No other app's floating window over the PIN pad, and no reading it by apps that aren't accessibility tools.
    GuardedScreen(sensitive = true)
    Surface(Modifier.fillMaxSize().blockTouches().pulseBackground(), color = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) {
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
            // Low and wide (the phone on its side): the digits next to the dots, or they would be below the edge.
            val low = maxHeight < 480.dp && maxWidth > maxHeight
            val gap = if (low) 8.dp else 12.dp
            val head: @Composable (Modifier) -> Unit = { modifier ->
                Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!low) {
                        Spacer(Modifier.height(40.dp))
                        LockBadge()
                        Spacer(Modifier.height(28.dp))
                    }
                    Text("VKNXWORKS · CTRL", style = CtrlType.Label.copy(letterSpacing = 0.18.em), color = CtrlColors.Muted)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        title,
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isError) CtrlColors.Error else CtrlColors.Muted,
                        textAlign = TextAlign.Center,
                        minLines = 2,
                        modifier = Modifier.widthIn(max = 340.dp).keepsHeight(),
                    )
                    Spacer(Modifier.height(28.dp))
                    Box(Modifier.height(20.dp).offset { IntOffset(shake.roundToInt(), 0) }, contentAlignment = Alignment.Center) {
                        if (checking) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = CtrlColors.AccentText)
                        else Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            repeat(maxOf(pin.length, LockVault.PIN_MIN)) { i ->
                                val cell = RoundedCornerShape(5.dp)
                                Box(
                                    Modifier
                                        .size(14.dp)
                                        .clip(cell)
                                        .then(
                                            if (i < pin.length) Modifier.background(CtrlColors.Accent)
                                            else Modifier.border(2.dp, CtrlColors.PinEmpty, cell),
                                        ),
                                )
                            }
                        }
                    }
                }
            }
            val keys: @Composable (Modifier) -> Unit = { modifier ->
                Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(Modifier.widthIn(max = 360.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
                        listOf("123", "456", "789").forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                row.forEach { d -> DigitKey(d.toString(), enabled, Modifier.weight(1f)) { digit(d) } }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            if (onBiometric != null) {
                                PadKey(
                                    Modifier.weight(1f),
                                    enabled = enabled,
                                    border = BorderStroke(1.dp, CtrlColors.AccentText),
                                    fill = CtrlColors.Background,
                                    onClick = onBiometric,
                                ) { Icon(Icons.Outlined.Fingerprint, stringResource(R.string.lock_use_fingerprint), Modifier.size(26.dp), tint = CtrlColors.AccentText) }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                            DigitKey("0", enabled, Modifier.weight(1f)) { digit('0') }
                            PadKey(
                                Modifier.weight(1f),
                                enabled = enabled && pin.isNotEmpty(),
                                border = null,
                                fill = CtrlColors.Background,
                                onClick = onBackspace,
                            ) { Icon(Icons.AutoMirrored.Outlined.Backspace, stringResource(R.string.lock_delete_digit), Modifier.size(24.dp), tint = CtrlColors.Muted) }
                        }
                        // PINs longer than the one saved (or while choosing one) are confirmed with this button.
                        Box(Modifier.fillMaxWidth().heightIn(min = if (low) 0.dp else 56.dp), contentAlignment = Alignment.Center) {
                            if (showConfirm) {
                                CtrlButton(confirmLabel, onClick = onConfirm, enabled = enabled, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    if (!low) Spacer(Modifier.height(8.dp))
                    bottom()
                }
            }
            if (low) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp), contentAlignment = Alignment.Center) { head(Modifier.fillMaxWidth()) }
                    Box(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        CompositionLocalProvider(LocalKeyHeight provides 56.dp) { keys(Modifier) }
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    head(Modifier)
                    Spacer(Modifier.height(40.dp))
                    keys(Modifier)
                }
            }
        }
    }
}

/** As tall as the tallest it was at this width: a long message that goes away at the first digit doesn't move the keys under your finger. */
@Composable
internal fun Modifier.keepsHeight(): Modifier {
    val was = remember { TallestAtWidth() }
    return layout { content, room ->
        val p = content.measure(room)
        layout(p.width, was.with(room.maxWidth, p.height)) { p.place(0, 0) }
    }
}

internal class TallestAtWidth {
    private var width = -1
    private var height = 0

    fun with(atWidth: Int, tall: Int): Int {
        height = if (atWidth == width) maxOf(height, tall) else tall
        width = atWidth
        return height
    }
}

/** How tall the keys are: lower when the phone is on its side. */
private val LocalKeyHeight = compositionLocalOf { 68.dp }

@Composable
private fun PadKey(
    modifier: Modifier,
    enabled: Boolean,
    border: BorderStroke?,
    fill: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .height(LocalKeyHeight.current)
            .background(fill, shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            // After the background: drawn inside the clip, it was gone once a pressed key had been disabled and enabled again.
            .clip(shape)
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun DigitKey(label: String, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    PadKey(modifier, enabled, BorderStroke(1.dp, CtrlColors.Outline), CtrlColors.Surface, onClick) {
        Text(label, style = CtrlType.Key, color = CtrlColors.OnBackground)
    }
}

package com.vknxworks.lijnctrl.ui.settings

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentDataType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDataType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.container
import com.vknxworks.lijnctrl.data.backup.ApiKeys
import com.vknxworks.lijnctrl.data.backup.KeysFile
import com.vknxworks.lijnctrl.data.backup.KeysFileException
import com.vknxworks.lijnctrl.data.backup.KeysProblem
import com.vknxworks.lijnctrl.str
import com.vknxworks.lijnctrl.ui.components.ConfirmDialog
import com.vknxworks.lijnctrl.ui.components.PillButton
import com.vknxworks.lijnctrl.ui.components.ScreenTopBar
import com.vknxworks.lijnctrl.ui.components.ctrlFieldColors
import com.vknxworks.lijnctrl.ui.lock.AppLock
import com.vknxworks.lijnctrl.ui.lock.PinRequest
import com.vknxworks.lijnctrl.ui.lock.SecureScreen
import com.vknxworks.lijnctrl.ui.nav.LocalNavigator
import com.vknxworks.lijnctrl.ui.nav.rememberEditorPage
import com.vknxworks.lijnctrl.ui.theme.CtrlShapes
import com.vknxworks.lijnctrl.ui.theme.Gutter
import com.vknxworks.lijnctrl.ui.theme.pulseBackground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * "Export API keys": the De Lijn key and the GTFS Realtime key in a file with a password ([KeysFile]). With the app
 * lock on, the PIN (or fingerprint) is asked again right before. The file is complete before Android asks where to
 * save it, so there is nothing to write when a key can't be opened.
 */
@Composable
fun ExportKeysScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    SecureScreen()
    val hasApi by c.apiKey.hasKey.collectAsStateWithLifecycle()
    val hasGtfs by c.gtfsKey.hasKey.collectAsStateWithLifecycle()

    // In memory only, never in the saved screen state Android keeps outside the app.
    val page = rememberEditorPage()
    var password by remember(page) { page.keep("password") { mutableStateOf("") } }
    var repeat by remember(page) { page.keep("repeat") { mutableStateOf("") } }
    var visible by remember(page) { page.keep("visible") { mutableStateOf(false) } }
    var busy by remember(page) { page.keep("busy") { mutableStateOf(false) } }
    var problem by remember(page) { page.keep<androidx.compose.runtime.MutableState<KeysFile.PasswordProblem?>>("problem") { mutableStateOf(null) } }
    var error by remember(page) { page.keep<androidx.compose.runtime.MutableState<Int?>>("error") { mutableStateOf(null) } }
    // The PIN was asked for this export.
    var confirming by remember(page) { page.keep("confirming") { mutableStateOf(false) } }
    // The finished, encrypted file, until it has a place.
    var file by remember(page) { page.keep<androidx.compose.runtime.MutableState<String?>>("file") { mutableStateOf(null) } }

    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val text = file
        file = null
        busy = false
        if (uri == null) return@rememberLauncherForActivityResult
        val app = context.applicationContext
        // Goes on when the app locks meanwhile: this is the encrypted file, and half of it must not stay behind.
        c.appScope.launch {
            val ok = writeKeysFile(app, uri, text)
            withContext(Dispatchers.Main) {
                if (ok) {
                    Toast.makeText(app, str(R.string.keys_exported), Toast.LENGTH_LONG).show()
                    password = ""
                    repeat = ""
                    nav.close(com.vknxworks.lijnctrl.ui.nav.ExportKeysRoute::class)
                } else {
                    error = R.string.keys_export_failed
                    Toast.makeText(app, str(R.string.keys_export_failed), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun prepare() {
        busy = true
        error = null
        scope.launch {
            val keys = withContext(Dispatchers.Default) { runCatching { c.keysToExport() }.getOrNull() }
            val text = keys?.let { withContext(Dispatchers.Default) { runCatching { KeysFile.seal(it, password) }.getOrNull() } }
            if (text == null) {
                busy = false
                error = if (keys == null) R.string.keys_cant_open else R.string.keys_export_failed
                return@launch
            }
            file = text
            AppLock.expectReturn()
            runCatching { save.launch("lijnctrl-keys-${LocalDate.now()}.json") }.onFailure {
                file = null
                busy = false
                error = R.string.keys_export_failed
            }
        }
    }

    // The PIN was right.
    LaunchedEffect(AppLock.confirmed) {
        if (!AppLock.confirmed) return@LaunchedEffect
        AppLock.confirmed = false
        if (confirming) {
            confirming = false
            prepare()
        }
    }

    fun next() {
        if (busy) return
        focus.clearFocus()
        problem = KeysFile.passwordProblem(password, repeat)
        if (problem != null) return
        error = null
        if (c.lockEnabled) {
            confirming = true
            AppLock.request = PinRequest.CONFIRM
        } else {
            prepare()
        }
    }

    KeysPage(stringResource(R.string.keys_export)) {
        Text(stringResource(R.string.keys_export_intro), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            stringResource(R.string.keys_export_in_it) + listOfNotNull(
                stringResource(R.string.keys_api).takeIf { hasApi },
                stringResource(R.string.gtfs_key).takeIf { hasGtfs },
            ).joinToString("") { "\n• $it" },
            style = MaterialTheme.typography.bodyMedium,
        )
        PasswordField(
            password,
            { password = it; problem = null },
            stringResource(R.string.keys_password_new),
            visible,
            { visible = it },
            enabled = !busy,
            error = if (problem == KeysFile.PasswordProblem.TOO_SHORT) stringResource(R.string.keys_password_short, KeysFile.MIN_PASSWORD) else null,
            note = stringResource(R.string.keys_password_short, KeysFile.MIN_PASSWORD),
            action = ImeAction.Next,
        )
        PasswordField(
            repeat,
            { repeat = it; problem = null },
            stringResource(R.string.keys_password_repeat),
            visible,
            { visible = it },
            enabled = !busy,
            error = if (problem == KeysFile.PasswordProblem.MISMATCH) stringResource(R.string.keys_password_mismatch) else null,
            action = ImeAction.Done,
            onDone = ::next,
        )
        Text(stringResource(R.string.keys_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        error?.let { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
        PillButton(
            stringResource(if (busy) R.string.keys_working else R.string.keys_save_file),
            onClick = ::next,
            enabled = !busy && password.isNotEmpty() && repeat.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Writes the finished file [text] to [uri] and reads it back. False: it isn't there. Android makes the file before
 * the app may write in it, so one that stayed empty or half is taken away again.
 */
private suspend fun writeKeysFile(context: Context, uri: Uri, text: String?): Boolean = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val bytes = text?.toByteArray(Charsets.UTF_8)
    var begun = false
    val ok = bytes != null && runCatching {
        resolver.openOutputStream(uri, "wt")?.use { begun = true; it.write(bytes) } ?: error("no file")
        resolver.openInputStream(uri)?.use { it.readNBytes(KeysFile.MAX_BYTES) }.contentEquals(bytes)
    }.getOrDefault(false)
    if (!ok) {
        // With nothing written (the app was ended while you chose a place, or the file can't be opened) only an empty file goes, never one that has something in it.
        val mine = begun || runCatching { resolver.openInputStream(uri)?.use { it.read() } == -1 }.getOrDefault(false)
        if (mine) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
    }
    ok
}

/** "Import API keys", from Settings. */
@Composable
fun ImportKeysScreen() {
    val nav = LocalNavigator.current
    ImportKeysPage(onBack = nav::back, onImported = { nav.close(com.vknxworks.lijnctrl.ui.nav.ImportKeysRoute::class) })
}

/**
 * Pick the file, type its password, see which keys it has and which it replaces, confirm. Also on the first page, where
 * a new device needs it ([firstStart]). The keys themselves are never shown. [onImported] gets what was saved.
 */
@Composable
fun ImportKeysPage(onBack: () -> Unit, firstStart: Boolean = false, onImported: (ApiKeys) -> Unit) {
    val context = LocalContext.current
    val c = context.container
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    SecureScreen()
    val hasApi by c.apiKey.hasKey.collectAsStateWithLifecycle()
    val hasGtfs by c.gtfsKey.hasKey.collectAsStateWithLifecycle()

    val page = rememberEditorPage()
    var sealed by remember(page) { page.keep<androidx.compose.runtime.MutableState<KeysFile.Sealed?>>("sealed") { mutableStateOf(null) } }
    var password by remember(page) { page.keep("password") { mutableStateOf("") } }
    var visible by remember(page) { page.keep("visible") { mutableStateOf(false) } }
    var busy by remember(page) { page.keep("busy") { mutableStateOf(false) } }
    // About the file, and about the password.
    var fileError by remember(page) { page.keep<androidx.compose.runtime.MutableState<Int?>>("fileError") { mutableStateOf(null) } }
    var error by remember(page) { page.keep<androidx.compose.runtime.MutableState<Int?>>("error") { mutableStateOf(null) } }
    var found by remember(page) { page.keep<androidx.compose.runtime.MutableState<ApiKeys?>>("found") { mutableStateOf(null) } }

    BackHandler(enabled = firstStart) { onBack() }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val read = withContext(Dispatchers.IO) { runCatching { KeysFile.parse(readKeysFile(context, uri)) } }
            sealed = read.getOrNull()
            password = ""
            error = null
            fileError = read.exceptionOrNull()?.let { messageFor((it as? KeysFileException)?.problem) }
        }
    }

    fun choose() {
        AppLock.expectReturn()
        runCatching { pick.launch(arrayOf("application/json", "text/*", "application/octet-stream")) }
    }

    fun open() {
        val f = sealed ?: return
        if (busy || password.isEmpty()) return
        focus.clearFocus()
        busy = true
        error = null
        scope.launch {
            val opened = withContext(Dispatchers.Default) { runCatching { KeysFile.open(f, password) } }
            busy = false
            found = opened.getOrNull()
            error = opened.exceptionOrNull()?.let { messageFor((it as? KeysFileException)?.problem) }
        }
    }

    KeysPage(stringResource(R.string.keys_import), onBack) {
        Text(stringResource(R.string.keys_import_intro), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (sealed == null) {
            fileError?.let { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
            PillButton(stringResource(R.string.keys_choose_file), onClick = ::choose, modifier = Modifier.fillMaxWidth())
        } else {
            PasswordField(
                password,
                { password = it; error = null },
                stringResource(R.string.keys_file_password),
                visible,
                { visible = it },
                enabled = !busy,
                error = error?.let { stringResource(it) },
                action = ImeAction.Done,
                onDone = ::open,
            )
            PillButton(
                stringResource(if (busy) R.string.keys_working else R.string.keys_open_file),
                onClick = ::open,
                enabled = !busy && password.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = ::choose, enabled = !busy) { Text(stringResource(R.string.keys_choose_other)) }
        }
    }

    found?.let { keys ->
        val api = stringResource(R.string.keys_api)
        val gtfs = stringResource(R.string.gtfs_key)
        ConfirmDialog(
            title = stringResource(R.string.keys_import_title),
            body = listOfNotNull(
                lineFor(api, keys.api != null, hasApi),
                lineFor(gtfs, keys.gtfs != null, hasGtfs),
                stringResource(R.string.keys_needs_api).takeIf { firstStart && keys.api == null },
            ).joinToString("\n\n"),
            confirm = stringResource(R.string.import_confirm),
            onDismiss = { found = null },
        ) {
            found = null
            busy = true
            // Not with this page's scope: a De Lijn key closes the first page as soon as it's saved.
            c.appScope.launch(Dispatchers.Main) {
                val saved = c.importKeys(keys)
                busy = false
                if (saved) {
                    password = ""
                    sealed = null
                    Toast.makeText(context.applicationContext, str(R.string.keys_imported), Toast.LENGTH_LONG).show()
                    onImported(keys)
                } else {
                    error = R.string.keys_import_failed
                }
            }
        }
    }
}

/** What happens to one key; null when there's nothing to say about it. */
@Composable
private fun lineFor(name: String, inFile: Boolean, here: Boolean): String? = when {
    inFile -> stringResource(if (here) R.string.keys_replaces else R.string.keys_new, name)
    here -> stringResource(R.string.keys_stays, name)
    else -> null
}

private fun messageFor(problem: KeysProblem?): Int = when (problem) {
    KeysProblem.TOO_NEW -> R.string.import_too_new
    KeysProblem.DAMAGED -> R.string.keys_damaged
    KeysProblem.WRONG_PASSWORD -> R.string.keys_wrong_password
    KeysProblem.NOT_KEYS_FILE, null -> R.string.keys_not_keys
}

private fun readKeysFile(context: Context, uri: Uri): String {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readNBytes(KeysFile.MAX_BYTES + 1) }
    if (bytes == null || bytes.size > KeysFile.MAX_BYTES) throw KeysFileException(KeysProblem.NOT_KEYS_FILE)
    return bytes.toString(Charsets.UTF_8)
}

@Composable
private fun KeysPage(title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        modifier = Modifier.pulseBackground(),
        contentWindowInsets = WindowInsets(0),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = { ScreenTopBar(title, onBack = onBack) },
    ) { padding ->
        Column(
            // (On the first page nothing around this keeps clear of the navigation bar.)
            Modifier.padding(padding).fillMaxSize().then(if (onBack != null) Modifier.navigationBarsPadding() else Modifier).imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}

/** A password: never offered to autofill, never in the saved screen state. */
@Composable
private fun PasswordField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onVisible: (Boolean) -> Unit,
    enabled: Boolean,
    error: String?,
    action: ImeAction,
    note: String? = null,
    onDone: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = action),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        trailingIcon = {
            IconButton(onClick = { onVisible(!visible) }) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    stringResource(if (visible) R.string.keys_hide_password else R.string.keys_show_password),
                )
            }
        },
        supportingText = (error ?: note)?.let { { Text(it) } },
        shape = CtrlShapes.Control,
        colors = ctrlFieldColors(),
        modifier = Modifier.fillMaxWidth().semantics { contentDataType = ContentDataType.None },
    )
}

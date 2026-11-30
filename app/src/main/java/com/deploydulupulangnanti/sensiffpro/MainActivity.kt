package com.deploydulupulangnanti.sensiffpro

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal val Ink = Color(0xFF131E34)
internal val Muted = Color(0xFF54617A)
internal val Paper = Color(0xFFF4F6FA)
internal val Line = Color(0xFFDCE2EE)
internal val Blue = Color(0xFF294BD5)
internal val Tint = Color(0xFFEBF0FF)
internal val Navy = Color(0xFF111C33)
internal val Ice = Color(0xFFB6CBFF)

private const val PrivacyUrl = "https://seandyadryan.github.io/Generator-Sensitivitas-FF-PRO/"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.light(0, 0), SystemBarStyle.light(0, 0))
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Blue,
                    onPrimary = Color.White,
                    background = Paper,
                    onBackground = Ink,
                    surface = Color.White,
                    onSurface = Ink,
                    onSurfaceVariant = Muted,
                    surfaceVariant = Tint,
                    outline = Line
                )
            ) {
                Workbench()
            }
        }
    }
}

internal enum class Section(val label: String, val symbol: Symbol) {
    Tune("Tune", Symbol.Tune),
    Profiles("Profiles", Symbol.Bookmark),
    Guide("Guide", Symbol.Guide)
}

@Composable
private fun Workbench() {
    val context = LocalContext.current
    val store = remember(context) { ProfileStore(context) }
    var profiles by remember(store) { mutableStateOf(store.read()) }
    var section by rememberSaveable { mutableStateOf(Section.Tune) }
    var screenSize by rememberSaveable { mutableStateOf(ScreenSize.Standard) }
    var style by rememberSaveable { mutableStateOf(PlayStyle.Balanced) }
    var scale by rememberSaveable { mutableIntStateOf(200) }
    var snapshot by rememberSaveable { mutableStateOf<IntArray?>(null) }
    var showingResult by rememberSaveable { mutableStateOf(false) }
    var activeProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSave by rememberSaveable { mutableStateOf(false) }
    var editSetting by rememberSaveable { mutableStateOf<Setting?>(null) }
    var deleteProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    val result = snapshot?.let { values ->
        TuningResult(
            TuningInput(ScreenSize.entries[values[0]], PlayStyle.entries[values[1]], values[2]),
            values.drop(3)
        )
    }
    val activeProfile = profiles.firstOrNull { it.id == activeProfileId }
    val scroll = rememberScrollState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun notify(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    fun record(resultToShow: TuningResult) {
        val input = resultToShow.input
        snapshot = intArrayOf(input.size.ordinal, input.style.ordinal, input.scale) +
            resultToShow.values.toIntArray()
    }

    fun openResult(resultToShow: TuningResult, profileId: String? = null) {
        record(resultToShow)
        screenSize = resultToShow.input.size
        style = resultToShow.input.style
        scale = resultToShow.input.scale
        activeProfileId = profileId
        showingResult = true
        section = Section.Tune
    }

    fun copy(resultToCopy: TuningResult) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("Sensitivity setup", resultToCopy.asText()))
        if (Build.VERSION.SDK_INT < 33) notify("Values copied")
    }

    fun persist(updated: List<Profile>) {
        store.write(updated)
        profiles = updated
    }

    Box(
        Modifier.fillMaxSize()
            .background(Paper)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 760.dp
            val showOffline = maxWidth >= 350.dp
            val onResult = showingResult && result != null && !wide && section == Section.Tune
            LaunchedEffect(section, onResult) { scroll.scrollTo(0) }
            BackHandler(section != Section.Tune || onResult) {
                if (section != Section.Tune) section = Section.Tune else showingResult = false
            }
            Column(Modifier.fillMaxSize()) {
                AppHeader(section, wide, showOffline) { section = it }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.widthIn(max = if (wide) 1100.dp else 600.dp).fillMaxWidth()
                        .padding(horizontal = if (wide) 32.dp else 18.dp, vertical = 16.dp)) {
                        when (section) {
                            Section.Tune -> {
                                val form: @Composable () -> Unit = {
                                    TuneForm(
                                        size = screenSize,
                                        style = style,
                                        scale = scale,
                                        onSize = { screenSize = it },
                                        onStyle = { style = it },
                                        onScale = { scale = it },
                                        onGenerate = {
                                            openResult(generate(TuningInput(screenSize, style, scale)))
                                            if (wide) scope.launch { scroll.scrollTo(0) }
                                        }
                                    )
                                }
                                val output: @Composable () -> Unit = {
                                    if (result == null) {
                                        EmptyResult()
                                    } else {
                                        ResultPanel(
                                            result = result,
                                            title = activeProfile?.name ?: "Your sensitivity",
                                            onBack = if (wide) null else ({ showingResult = false }),
                                            onEdit = { editSetting = it },
                                            onCopy = { copy(result) },
                                            onSave = { showSave = true }
                                        )
                                    }
                                }
                                when {
                                    wide -> Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                        Box(Modifier.weight(1.04f)) { form() }
                                        Box(Modifier.weight(1f)) { output() }
                                    }
                                    onResult -> output()
                                    else -> form()
                                }
                            }
                            Section.Profiles -> ProfilesPanel(
                                profiles = profiles,
                                wide = wide,
                                onOpen = { openResult(it.result, it.id) },
                                onDelete = { deleteProfileId = it.id },
                                onStarter = { openResult(generate(TuningInput(screenSize, it.style, scale))) }
                            )
                            Section.Guide -> GuidePanel(
                                wide = wide,
                                onPrivacy = {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, PrivacyUrl.toUri())) }
                                        .onFailure { notify("Open the privacy policy in a browser: $PrivacyUrl") }
                                }
                            )
                        }
                    }
                }
                if (!wide) BottomTabs(section) { section = it }
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(start = 12.dp, end = 12.dp, bottom = if (wide) 12.dp else 76.dp)
            )
        }
    }

    if (showSave && result != null) {
        SaveDialog(activeProfile?.name ?: "", onDismiss = { showSave = false }) { name ->
            val profile = activeProfile?.copy(name = name, result = result) ?: Profile(name, result)
            persist(listOf(profile) + profiles.filterNot { it.id == profile.id })
            activeProfileId = profile.id
            showSave = false
            notify("Profile saved")
        }
    }
    editSetting?.let { setting ->
        if (result != null) {
            SettingDialog(
                setting, result.values[setting.ordinal], result.input.scale,
                onDismiss = { editSetting = null }
            ) { value ->
                record(result.withValue(setting, value))
                editSetting = null
            }
        }
    }
    profiles.firstOrNull { it.id == deleteProfileId }?.let { profile ->
        AlertDialog(
            onDismissRequest = { deleteProfileId = null },
            title = { Text("Delete profile?") },
            text = { Text("“${profile.name}” will be removed from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    persist(profiles.filterNot { it.id == profile.id })
                    if (activeProfileId == profile.id) activeProfileId = null
                    deleteProfileId = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteProfileId = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SaveDialog(initialName: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save profile") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text("Profile name") },
                placeholder = { Text("e.g. Ranked setup") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onSave(name.trim()) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SettingDialog(
    setting: Setting,
    initialValue: Int,
    scale: Int,
    onDismiss: () -> Unit,
    onApply: (Int) -> Unit
) {
    var value by rememberSaveable { mutableIntStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(setting.label) },
        text = {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Range 0–$scale")
                    Text(value.toString(), color = Blue)
                }
                Slider(
                    value = value.toFloat(),
                    onValueChange = { value = it.roundToInt() },
                    valueRange = 0f..scale.toFloat(),
                    modifier = Modifier.semantics { contentDescription = setting.label }
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(enabled = value > 0, onClick = { value-- }) { Text("Decrease") }
                    TextButton(enabled = value < scale, onClick = { value++ }) { Text("Increase") }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onApply(value) }) { Text("Apply") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

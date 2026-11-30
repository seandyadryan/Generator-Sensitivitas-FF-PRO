package com.deploydulupulangnanti.sensiffpro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun TuneForm(
    size: ScreenSize,
    style: PlayStyle,
    scale: Int,
    onSize: (ScreenSize) -> Unit,
    onStyle: (PlayStyle) -> Unit,
    onScale: (Int) -> Unit,
    onGenerate: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TuneHero()
        SurfacePanel {
            Label("Screen size")
            Choices(ScreenSize.entries, size, { it.label }, { it.hint }, onSize)
        }
        SurfacePanel {
            Label("Play style")
            Choices(PlayStyle.entries, style, { it.label }, { it.hint }, onStyle)
        }
        SurfacePanel {
            Label("In-game slider range")
            Choices(listOf(200, 100), scale, { "0–$it" }, null, onScale)
        }
        ActionButton("Generate sensitivity", Symbol.Arrow, onGenerate, Modifier.fillMaxWidth())
        Body("Apply the suggested values manually in your game.")
    }
}

@Composable
private fun TuneHero() {
    BoxWithConstraints(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Navy)
            .defaultMinSize(minHeight = 156.dp)
    ) {
        val hasDial = maxWidth >= 315.dp
        if (hasDial) {
            Dial(Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(
                if (maxWidth >= 430.dp) 145.dp else 110.dp
            ))
        }
        Column(
            Modifier.align(Alignment.CenterStart)
                .fillMaxWidth(if (hasDial) .72f else 1f).padding(horizontal = 17.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Eyebrow("SENSITIVITY GENERATOR", Ice)
            Title("Find your\nstarting point.", Color.White)
            Body("Tune for your screen and play style.", Color(0xFFC5D2E9))
        }
    }
}

@Composable
private fun <T> Choices(
    options: List<T>,
    current: T,
    name: (T) -> String,
    hint: ((T) -> String)?,
    change: (T) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val selected = option == current
            val shape = RoundedCornerShape(8.dp)
            Column(
                Modifier.weight(1f).clip(shape)
                    .background(if (selected) Tint else Paper)
                    .border(1.dp, if (selected) Color(0xFF9EB1F2) else Line, shape)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { change(option) })
                    .defaultMinSize(minHeight = if (hint == null) 48.dp else 54.dp)
                    .padding(horizontal = 7.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                Text(
                    name(option), color = if (selected) Blue else Ink,
                    style = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
                )
                if (hint != null) {
                    Text(hint(option), color = Muted, style = TextStyle(fontSize = 10.sp, lineHeight = 13.sp))
                }
            }
        }
    }
}

@Composable
internal fun EmptyResult() {
    SurfacePanel {
        Eyebrow("OUTPUT")
        Title("Your sensitivity")
        Body("Generate a setup to see all six values here.")
        Spacer(Modifier.height(7.dp))
        Setting.entries.forEach { setting ->
            Row(
                Modifier.fillMaxWidth().defaultMinSize(minHeight = 37.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Body(setting.label)
                Body("—")
            }
        }
    }
}

@Composable
internal fun ResultPanel(
    result: TuningResult,
    title: String,
    onBack: (() -> Unit)?,
    onEdit: (Setting) -> Unit,
    onCopy: () -> Unit,
    onSave: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        if (onBack != null) {
            Row(
                Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onBack)
                    .defaultMinSize(minHeight = 48.dp).padding(end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Glyph(Symbol.Back, Blue, Modifier.size(19.dp))
                Text("Edit inputs", color = Blue, style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold))
            }
        }
        Column(
            Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(15.dp)).padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Eyebrow("SENSITIVITY SETUP", Ice)
            Title(title, Color.White)
            Body("${result.input.size.label} · ${result.input.style.label} · 0–${result.input.scale}", Ice)
        }
        SurfacePanel {
            Column {
                Setting.entries.forEachIndexed { index, setting ->
                    if (index > 0) HorizontalDivider(color = Line)
                    ResultRow(setting, result.values[index], result.input.scale) { onEdit(setting) }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            ActionButton("Copy values", Symbol.Copy, onCopy, Modifier.weight(1f), primary = false)
            ActionButton("Save profile", Symbol.Bookmark, onSave, Modifier.weight(1f))
        }
        Body("Tap a value to adjust it before applying it in-game.")
    }
}

@Composable
private fun ResultRow(setting: Setting, value: Int, scale: Int, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 50.dp).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(setting.label, color = Ink, style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold))
            Box(Modifier.fillMaxWidth().height(4.dp).background(Tint, CircleShape)) {
                Box(Modifier.fillMaxWidth(value.toFloat() / scale).height(4.dp).background(Blue, CircleShape))
            }
        }
        Text(value.toString(), color = Ink, style = TextStyle(
            fontFamily = FontFamily.Monospace, fontSize = 20.sp, fontWeight = FontWeight.Bold
        ))
        Glyph(Symbol.Edit, Blue, Modifier.size(15.dp))
    }
}

@Composable
internal fun ProfilesPanel(
    profiles: List<Profile>,
    wide: Boolean,
    onOpen: (Profile) -> Unit,
    onDelete: (Profile) -> Unit,
    onStarter: (Starter) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageHeading("Profiles", "Keep a setup for the way you play.")
        val saved: @Composable () -> Unit = {
            SurfacePanel {
                Label("Saved on this device")
                if (profiles.isEmpty()) {
                    Body("Generate a setup and save it to see it here.")
                }
                Column {
                    profiles.forEachIndexed { index, profile ->
                        if (index > 0) HorizontalDivider(color = Line)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            EntryRow(
                                label = profile.name,
                                detail = "${profile.result.input.size.label} · ${profile.result.input.style.label} · 0–${profile.result.input.scale}",
                                symbol = Symbol.Bookmark,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpen(profile) }
                            )
                            IconAction(Symbol.Trash, "Delete ${profile.name}") { onDelete(profile) }
                        }
                    }
                }
            }
        }
        val presets: @Composable () -> Unit = {
            SurfacePanel {
                Label("Starter profiles")
                Body("Open a preset and fine-tune any value.")
                Column {
                    starters.forEachIndexed { index, starter ->
                        if (index > 0) HorizontalDivider(color = Line)
                        EntryRow(starter.name, starter.note, Symbol.Tune) { onStarter(starter) }
                    }
                }
            }
        }
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                Box(Modifier.weight(1.04f)) { saved() }
                Box(Modifier.weight(1f)) { presets() }
            }
        } else {
            saved()
            presets()
        }
    }
}

@Composable
internal fun GuidePanel(wide: Boolean, onPrivacy: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageHeading("Tuning guide", "A simple routine for dialing in your settings.")
        val steps: @Composable () -> Unit = {
            SurfacePanel {
                GuideStep("01", "Match your slider range", "Check whether your game uses 0–100 or 0–200 before generating.")
                HorizontalDivider(color = Line)
                GuideStep("02", "Apply all six values", "Open your in-game sensitivity settings and enter the values manually.")
                HorizontalDivider(color = Line)
                GuideStep("03", "Adjust one value at a time", "In training mode, lower it if you overshoot or raise it if you stop short. Save the version that feels right.")
            }
        }
        val notes: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SurfacePanel {
                    Label("How values are estimated")
                    Body("The calculator adjusts a baseline by screen size and play style. If you use a different slider range, it scales the values to fit.")
                    Body("Touch response, frame rate, and how you hold your device can change how the same values feel.")
                }
                SurfacePanel {
                    EntryRow("Privacy policy", "Profiles stay on this device.", Symbol.Lock, onClick = onPrivacy)
                }
                Body("An independent utility for Free Fire. It is unaffiliated with Garena.")
            }
        }
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                Box(Modifier.weight(1.04f)) { steps() }
                Box(Modifier.weight(1f)) { notes() }
            }
        } else {
            steps()
            notes()
        }
    }
}

@Composable
private fun PageHeading(title: String, description: String) {
    Column(
        Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(15.dp)).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Title(title, Color.White)
        Body(description, Ice)
    }
}

@Composable
private fun GuideStep(number: String, title: String, description: String) {
    Row(Modifier.padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(32.dp).background(Tint, RoundedCornerShape(7.dp)), Alignment.Center) {
            Eyebrow(number)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Label(title)
            Body(description)
        }
    }
}

@Composable
private fun EntryRow(
    label: String,
    detail: String,
    symbol: Symbol,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 55.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(33.dp).background(Tint, RoundedCornerShape(8.dp)), Alignment.Center) {
            Glyph(symbol, Blue, Modifier.size(17.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(label, color = Ink, style = TextStyle(
                fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold
            ))
            Text(detail, color = Muted, style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp))
        }
        Glyph(Symbol.Arrow, Blue, Modifier.size(17.dp))
    }
}

package com.deploydulupulangnanti.sensiffpro

import java.util.UUID
import kotlin.math.roundToInt

enum class ScreenSize(val label: String, val hint: String, val adjustment: Int) {
    Compact("Compact", "Under 6.2 in", 8),
    Standard("Standard", "6.2–6.7 in", 0),
    Large("Large", "Over 6.7 in", -9)
}

enum class PlayStyle(val label: String, val hint: String) {
    Balanced("Balanced", "A little of both"),
    CloseRange("Close range", "Quick turns"),
    LongRange("Long range", "Steadier aim")
}

enum class Setting(val label: String, val base: Int, val close: Int, val long: Int, val sizeWeight: Float) {
    General("General", 172, 14, -11, 1f),
    RedDot("Red dot", 159, 12, -9, .9f),
    Scope2("2× scope", 141, 7, -6, .8f),
    Scope4("4× scope", 116, 2, -9, .7f),
    Sniper("Sniper scope", 61, 0, -8, .45f),
    FreeLook("Free look", 120, 13, -7, .75f)
}

data class TuningInput(
    val size: ScreenSize = ScreenSize.Standard,
    val style: PlayStyle = PlayStyle.Balanced,
    val scale: Int = 200
)

data class TuningResult(val input: TuningInput, val values: List<Int>) {
    init {
        require(values.size == Setting.entries.size)
        require(values.all { it in 0..input.scale })
    }

    fun withValue(setting: Setting, value: Int): TuningResult =
        copy(values = values.mapIndexed { index, previous ->
            if (index == setting.ordinal) value.coerceIn(0, input.scale) else previous
        })

    fun asText(label: String = "Sensitivity setup"): String = buildString {
        appendLine(label)
        appendLine("${input.size.label} · ${input.style.label} · 0–${input.scale}")
        Setting.entries.forEach { setting ->
            appendLine("${setting.label}: ${values[setting.ordinal]}")
        }
    }.trimEnd()
}

fun generate(input: TuningInput): TuningResult {
    require(input.scale == 100 || input.scale == 200)
    val values = Setting.entries.map { setting ->
        val styleAdjustment = when (input.style) {
            PlayStyle.Balanced -> 0
            PlayStyle.CloseRange -> setting.close
            PlayStyle.LongRange -> setting.long
        }
        val onFullScale = setting.base + styleAdjustment + input.size.adjustment * setting.sizeWeight
        (onFullScale * input.scale / 200f).roundToInt().coerceIn(0, input.scale)
    }
    return TuningResult(input, values)
}

data class Profile(val id: String, val name: String, val result: TuningResult) {
    constructor(name: String, result: TuningResult) : this(UUID.randomUUID().toString(), name, result)
}

data class Starter(val name: String, val note: String, val style: PlayStyle)

val starters = listOf(
    Starter("Everyday balance", "A middle ground for mixed fights", PlayStyle.Balanced),
    Starter("Quick turns", "More response up close", PlayStyle.CloseRange),
    Starter("Steady scope", "Slower movement for distant targets", PlayStyle.LongRange)
)

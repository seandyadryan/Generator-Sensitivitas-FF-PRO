package com.deploydulupulangnanti.sensiffpro

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

internal enum class Symbol {
    Tune, Bookmark, Guide, Arrow, Back, Copy, Edit, Device, Trash, Lock, Check
}

@Composable
internal fun Glyph(symbol: Symbol, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(22.dp)) {
        val unit = size.minDimension / 24f
        val weight = unit * 1.75f
        fun point(x: Number, y: Number) = Offset(x.toFloat() * unit, y.toFloat() * unit)
        fun line(x1: Number, y1: Number, x2: Number, y2: Number) {
            drawLine(color, point(x1, y1), point(x2, y2), weight, StrokeCap.Round)
        }
        fun trace(vararg points: Pair<Int, Int>) {
            points.asList().zipWithNext().forEach { (a, b) -> line(a.first, a.second, b.first, b.second) }
        }
        fun circle(x: Number, y: Number, radius: Float) {
            drawCircle(color, radius * unit, point(x, y), style = Stroke(weight))
        }
        fun rect(x: Int, y: Int, width: Int, height: Int) {
            drawRoundRect(color, point(x, y), Size(width * unit, height * unit),
                androidx.compose.ui.geometry.CornerRadius(2 * unit), style = Stroke(weight))
        }
        when (symbol) {
            Symbol.Tune -> {
                line(3, 7, 8, 7)
                line(13, 7, 21, 7)
                circle(10.5, 7, 2.5f)
                line(3, 17, 13, 17)
                line(18, 17, 21, 17)
                circle(15.5, 17, 2.5f)
            }
            Symbol.Bookmark -> trace(6 to 21, 6 to 4, 18 to 4, 18 to 21, 12 to 17, 6 to 21)
            Symbol.Guide -> {
                trace(4 to 5, 9 to 5, 12 to 7, 15 to 5, 20 to 5, 20 to 18, 15 to 18,
                    12 to 20, 9 to 18, 4 to 18, 4 to 5)
                line(12, 7, 12, 19)
            }
            Symbol.Arrow -> {
                line(4, 12, 19, 12)
                trace(14 to 7, 19 to 12, 14 to 17)
            }
            Symbol.Back -> {
                line(5, 12, 20, 12)
                trace(10 to 7, 5 to 12, 10 to 17)
            }
            Symbol.Copy -> {
                rect(8, 8, 12, 12)
                trace(4 to 16, 4 to 4, 16 to 4)
            }
            Symbol.Edit -> {
                trace(5 to 19, 6 to 14, 16 to 4, 20 to 8, 10 to 18, 5 to 19)
                line(14, 6, 18, 10)
            }
            Symbol.Device -> {
                rect(6, 3, 12, 18)
                line(10, 17, 14, 17)
            }
            Symbol.Trash -> {
                trace(4 to 6, 20 to 6)
                trace(7 to 6, 8 to 20, 16 to 20, 17 to 6)
                trace(9 to 6, 9 to 3, 15 to 3, 15 to 6)
            }
            Symbol.Lock -> {
                rect(5, 11, 14, 10)
                trace(8 to 11, 8 to 7, 10 to 4, 14 to 4, 16 to 7, 16 to 11)
                line(12, 15, 12, 17)
            }
            Symbol.Check -> trace(5 to 12, 10 to 17, 19 to 8)
        }
    }
}

@Composable
internal fun AppHeader(
    current: Section,
    wide: Boolean,
    showOffline: Boolean,
    onSection: (Section) -> Unit
) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Row(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 61.dp)
                .padding(horizontal = if (wide) 32.dp else 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                BrandMark()
                Text("Sensi FF", style = TextStyle(
                    color = Ink, fontSize = 23.sp, lineHeight = 26.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = (-.8).sp
                ))
                Text(
                    "PRO",
                    color = Blue,
                    style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Tint)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
            if (wide) {
                Row(
                    Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Section.entries.forEach { section ->
                        NavItem(section, current == section, vertical = false) { onSection(section) }
                    }
                }
            }
            if (showOffline) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(Modifier.size(6.dp).background(Color(0xFF22765D), CircleShape))
                    Text("Offline", color = Muted, style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium))
                }
            }
        }
        HorizontalDivider(color = Line)
    }
}

@Composable
private fun BrandMark() {
    Box(Modifier.size(37.dp).background(Color(0xFF112357), RoundedCornerShape(10.dp)), Alignment.Center) {
        Image(painterResource(R.drawable.ic_mark), null, Modifier.size(37.dp))
    }
}

@Composable
internal fun BottomTabs(current: Section, onSection: (Section) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = Line)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Section.entries.forEach { section ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    NavItem(section, current == section, vertical = true) { onSection(section) }
                }
            }
        }
    }
}

@Composable
private fun NavItem(section: Section, selected: Boolean, vertical: Boolean, onClick: () -> Unit) {
    val color = if (selected) Blue else Muted
    val shape = RoundedCornerShape(12.dp)
    val modifier = (if (vertical) Modifier.fillMaxWidth() else Modifier)
        .clip(shape)
        .background(if (selected) Tint else Color.Transparent)
        .selectable(selected = selected, onClick = onClick, role = Role.Tab)
        .defaultMinSize(minHeight = 48.dp)
        .padding(horizontal = 13.dp, vertical = 6.dp)
    val label: @Composable () -> Unit = {
        Text(section.label, color = color, style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
    }
    if (vertical) {
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)) {
            Glyph(section.symbol, color, Modifier.size(20.dp))
            label()
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Glyph(section.symbol, color, Modifier.size(19.dp))
            label()
        }
    }
}

@Composable
internal fun Eyebrow(text: String, color: Color = Blue) {
    Text(text, color = color, style = TextStyle(
        fontSize = 10.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace, letterSpacing = 1.35.sp
    ))
}

@Composable
internal fun Title(text: String, color: Color = Ink) {
    Text(text, color = color, style = TextStyle(
        fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.1).sp
    ))
}

@Composable
internal fun Body(text: String, color: Color = Muted) {
    Text(text, color = color, style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp))
}

@Composable
internal fun Label(text: String) {
    Text(text, color = Ink, style = TextStyle(fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold))
}

@Composable
internal fun SurfacePanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(15.dp)
    Column(
        modifier.fillMaxWidth().background(Color.White, shape).border(1.dp, Line, shape).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        content = content
    )
}

@Composable
internal fun ActionButton(
    label: String,
    symbol: Symbol,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true
) {
    val template: @Composable () -> Unit = {
        Glyph(symbol, if (primary) Color.White else Blue, Modifier.size(19.dp))
        Spacer(Modifier.size(7.dp))
        Text(label, style = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold))
    }
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = 50.dp),
            shape = RoundedCornerShape(11.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)
        ) { template() }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = 50.dp),
            shape = RoundedCornerShape(11.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Line),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Blue)
        ) { template() }
    }
}

@Composable
internal fun IconAction(symbol: Symbol, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Glyph(symbol, Blue, Modifier.size(19.dp))
    }
}

@Composable
internal fun Dial(modifier: Modifier) {
    Canvas(modifier) {
        val r = size.minDimension * .43f
        val center = Offset(size.width * .51f, size.height * .5f)
        fun at(angle: Double, distance: Float) = center + Offset(
            (cos(angle) * distance).toFloat(), (sin(angle) * distance).toFloat()
        )
        drawCircle(Color(0xFF213151), r * 1.16f, center, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFF182641), r, center)
        drawCircle(Color(0xFF304772), r * .68f, center, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFF283B63), r * .49f, center, style = Stroke(1.dp.toPx()))
        for (index in 0 until 32) {
            val angle = index * Math.PI / 16
            val large = index % 4 == 0
            drawLine(
                if (large) Color(0xFF829DD4) else Color(0xFF435D8B),
                at(angle, r * if (large) .78f else .88f),
                at(angle, r),
                if (large) 1.6.dp.toPx() else 1.dp.toPx(),
                StrokeCap.Round
            )
        }
        drawArc(
            color = Color(0xFF7398FF), startAngle = 207f, sweepAngle = 103f, useCenter = false,
            topLeft = center - Offset(r * 1.16f, r * 1.16f),
            size = Size(r * 2.32f, r * 2.32f),
            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawLine(Ice, center, at(-Math.PI * .28, r * .67f), 3.5.dp.toPx(), StrokeCap.Round)
        drawCircle(Ice, 4.dp.toPx(), center)
    }
}

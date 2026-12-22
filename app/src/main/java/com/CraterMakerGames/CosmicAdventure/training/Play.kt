package com.CraterMakerGames.CosmicAdventure.training

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.CraterMakerGames.CosmicAdventure.R
import com.CraterMakerGames.CosmicAdventure.ui.*

@Composable
fun PlayHub(fan: Fan, predict: () -> Unit, open: (Int) -> Unit) {
    LazyColumn(contentPadding = PagePad, verticalArrangement = Gaps) {
        item { Hero(R.drawable.sprint, "Predictor", "${fan.balance} virtual points", Icons.Rounded.Token,
            "Pick a winner", true, predict) }
        item { Heading("Tactics", "${fan.solved.size} of ${drills.size} solved") {
            open(drills.indexOfFirst { it.id !in fan.solved }.coerceAtLeast(0))
        } }
        item { LinearProgressIndicator({ fan.solved.size / drills.size.toFloat() }, Modifier.fillMaxWidth(), trackColor = Sky) }
        itemsIndexed(drills) { index, drill ->
            Panel(action = { open(index) }) {
                Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Gaps, verticalAlignment = Alignment.CenterVertically) {
                    Pitch(drill, null, Modifier.width(92.dp), true)
                    Column(Modifier.weight(1f)) {
                        Label(drill.category, 11, Bold, Blue)
                        Label(drill.title, 15, Bold, modifier = Modifier.padding(top = 4.dp))
                    }
                    if (drill.id in fan.solved) Glyph(Icons.Rounded.CheckCircle, Green, desc = "Solved")
                    else Glyph(Icons.Rounded.ChevronRight, Muted)
                }
            }
        }
    }
}

@Composable
fun Tactics(fan: Fan, index: Int, next: (Int) -> Unit) {
    val drill = drills[index]
    var choice by rememberSaveable(index) { mutableIntStateOf(-1) }
    val right = choice == drill.correctIndex
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(PagePad), verticalArrangement = Gaps) {
        Label("${index + 1} / ${drills.size}    •    ${drill.category}", 12, Bold, Blue)
        Label(drill.title, 24, Heavy)
        Label(drill.situation, 15, color = Muted)
        Pitch(drill, drill.moves.getOrNull(choice), Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Glyph(Icons.Rounded.Circle, Blue, 14)
            Label(" You    ", 12, Semi)
            Glyph(Icons.Rounded.Square, Ink, 14)
            Label(" Opponent", 12, Semi)
            Spacer(Modifier.weight(1f))
            Label(if (drill.defending) "← Defend left" else "Attack right →", 12, Bold, Blue)
        }
        drill.moves.forEachIndexed { i, move ->
            val selected = choice == i
            val color = if (selected && right) Green else Blue
            Panel(if (selected) Modifier.border(2.dp, color, Radii) else Modifier, action = {
                choice = i
                if (i == drill.correctIndex) fan.progress(drill.id)
            }) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Gaps) {
                    Box(Modifier.size(30.dp).background(if (selected) color else Sky, CircleShape), Alignment.Center) {
                        Label(('A' + i).toString(), 14, Bold, if (selected) Snow else Blue)
                    }
                    Label(move.label, 14, Semi)
                }
                if (selected) {
                    Label(if (right) "Correct decision" else "Try another move", 14, Bold, color, Modifier.padding(horizontal = 15.dp))
                    Label(move.feedback, 14, color = Muted, modifier = Modifier.padding(15.dp, 6.dp, 15.dp, 16.dp))
                }
            }
        }
        Button(onClick = { next(index + 1) }, Modifier.fillMaxWidth().height(50.dp)) {
            Text(if (index == drills.lastIndex) "Return to Play" else "Next drill")
        }
    }
}

@Composable
private fun Pitch(drill: TacticalDrill, move: TacticalMove?, modifier: Modifier, mini: Boolean = false) {
    Canvas(modifier.aspectRatio(1.7f).clip(RoundedCornerShape(if (mini) 9.dp else 19.dp))
        .semantics { contentDescription = drill.pitchDescription + (move?.label ?: "") }) {
        val w = size.width
        val h = size.height
        val stroke = w / 310
        val marking = Snow.copy(alpha = .8f)
        repeat(10) {
            drawRect(if (it % 2 == 0) Color(0xFF5ABBA2) else Color(0xFF65C5AC),
                Offset(w * it / 10, 0f), Size(w / 10 + 1, h))
        }
        val pad = w * .035f
        val rect = Size(w - 2 * pad, h - 2 * pad)
        drawRect(marking, Offset(pad, pad), rect, style = Stroke(stroke))
        drawLine(marking, Offset(w / 2, pad), Offset(w / 2, h - pad), stroke)
        drawCircle(marking, w * .09f, center, style = Stroke(stroke))
        for (x in listOf(pad, w - pad - .14f * w)) {
            drawRect(marking, Offset(x, .24f * h), Size(.14f * w, .52f * h), style = Stroke(stroke))
        }
        fun position(spot: FieldSpot) = Offset(pad + rect.width * spot.x, pad + rect.height * spot.y)
        val r = w * (if (mini) .027f else .033f)
        if (move != null) {
            val color = Color(0xFFFFEF71)
            val dash = if (move.playerRun) PathEffect.dashPathEffect(floatArrayOf(r, r / 2)) else null
            move.route.zipWithNext().forEach { (from, to) ->
                val a = position(from)
                val b = position(to)
                val d = b - a
                val unit = d / d.getDistance()
                val side = Offset(-unit.y, unit.x)
                val end = b - unit * (if (drill.players.any { it.spot == to }) r else 0f)
                drawLine(color, a, end, stroke * 3, pathEffect = dash)
                for (sign in listOf(-1f, 1f)) drawLine(color, end, end - unit * r + side * (.55f * r * sign), stroke * 3)
            }
        }
        val pen = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = r * 1.15f
            isFakeBoldText = true
            color = android.graphics.Color.WHITE
        }
        drill.players.forEach { player ->
            val p = position(player.spot)
            if (player.yours) {
                drawCircle(Snow, r + stroke, p)
                drawCircle(Blue, r, p)
            } else {
                drawRect(Ink, p - Offset(r, r), Size(2 * r, 2 * r))
            }
            if (!mini) drawContext.canvas.nativeCanvas.drawText(player.number.toString(), p.x,
                p.y - (pen.ascent() + pen.descent()) / 2, pen)
            if (player.ball) {
                val pos = p + Offset(-r, r * .8f)
                drawCircle(Ink, .56f * r, pos)
                drawCircle(Snow, .43f * r, pos)
                drawCircle(Ink, .2f * r, pos)
            }
        }
    }
}

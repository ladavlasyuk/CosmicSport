package com.CraterMakerGames.CosmicAdventure.training

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.CraterMakerGames.CosmicAdventure.R
import com.CraterMakerGames.CosmicAdventure.data.*
import com.CraterMakerGames.CosmicAdventure.ui.*

@Composable
fun Profile(fan: Fan, openPolicy: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(fan.name) }
    var choose by rememberSaveable { mutableStateOf(false) }
    var reset by rememberSaveable { mutableIntStateOf(0) }
    val focus = LocalFocusManager.current
    val favorite = FootballData.leagues.find { it.id == fan.favorite }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(PagePad), verticalArrangement = Gaps) {
        Panel {
            Box(Modifier.fillMaxWidth().height(116.dp)) {
                Image(painterResource(R.drawable.sprint), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(Color(0xE505398C), Color.Transparent))))
                Column(Modifier.align(Alignment.CenterStart).padding(18.dp)) {
                    Glyph(Icons.Rounded.AccountCircle, Snow, 37)
                    Label(fan.name.ifBlank { "Football fan" }, 23, Heavy, Snow, lines = 1)
                }
            }
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it.take(32) }, Modifier.weight(1f), singleLine = true,
                    label = { Text("Display name") }, shape = RoundedCornerShape(15.dp))
                Button(onClick = { fan.rename(name); name = fan.name; focus.clearFocus() }, enabled = name != fan.name) { Text("Save") }
            }
        }
        Panel(action = { choose = true }) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Gaps) {
                if (favorite != null) Badge(favorite.id, 38) else Glyph(Icons.Rounded.StarOutline)
                Column(Modifier.weight(1f)) {
                    Label("Favorite league", 13, Semi, Muted)
                    Label(favorite?.name ?: "Choose a league", 17, Bold)
                }
                Glyph(Icons.Rounded.ExpandMore)
            }
        }
        Panel(action = openPolicy) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Gaps) {
                Glyph(Icons.Rounded.Shield, Blue, 32)
                Label("Privacy Policy", 17, Bold, modifier = Modifier.weight(1f))
                Glyph(Icons.Rounded.ChevronRight)
            }
        }
        Heading("Your progress")
        listOf("Virtual points" to fan.balance.toString(), "Tactics solved" to "${fan.solved.size} / ${drills.size}").forEachIndexed { i, entry ->
            Panel {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Gaps) {
                    Glyph(if (i == 0) Icons.Rounded.Token else Icons.Rounded.SportsSoccer, size = 32)
                    Column(Modifier.weight(1f)) {
                        Label(entry.first, 13, Semi, Muted)
                        Label(entry.second, 19, Bold)
                    }
                    TextButton(onClick = { reset = i + 1 }) { Text("Reset") }
                }
            }
        }
    }
    if (choose) ImmersiveAlertDialog(onDismissRequest = { choose = false }, title = { Text("Favorite league") },
        text = {
            LazyColumn {
                item { TextButton({ fan.pin(0); choose = false }) { Text("No favorite") } }
                items(FootballData.leagues) { league ->
                    Row(Modifier.fillMaxWidth().clickable { fan.pin(league.id); choose = false }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Gaps) {
                        Badge(league.id, 27)
                        Label(league.name, 14, Semi, if (league == favorite) Blue else Ink)
                    }
                }
            }
        }, confirmButton = { TextButton({ choose = false }) { Text("Cancel") } })
    if (reset != 0) ImmersiveAlertDialog(onDismissRequest = { reset = 0 },
        title = { Text(if (reset == 1) "Reset points?" else "Reset tactics?") },
        text = { Text(if (reset == 1) "Restore 1,000 virtual points and clear all predictions." else "Clear your completed drills.") },
        confirmButton = { TextButton({ if (reset == 1) fan.reset() else fan.progress(null); reset = 0 }) { Text("Reset") } },
        dismissButton = { TextButton({ reset = 0 }) { Text("Cancel") } })
}

@Composable
fun Predictor(fan: Fan) {
    var match by rememberSaveable { mutableIntStateOf(0) }
    var pick by rememberSaveable { mutableIntStateOf(0) }
    var amount by rememberSaveable { mutableStateOf("100") }
    val game = pairings[match]
    val points = amount.toIntOrNull() ?: 0
    val valid = points.toLong() in 1..fan.balance
    val focus = LocalFocusManager.current
    LazyColumn(contentPadding = PagePad, verticalArrangement = Gaps) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Label("Fictional match", 18, Bold, modifier = Modifier.weight(1f))
                Glyph(Icons.Rounded.Token, size = 18)
                Label(" ${fan.balance} pts", 16, Bold, Blue)
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(Radii)) {
                Image(painterResource(R.drawable.stadium), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Box(Modifier.matchParentSize().background(Color(0xAF052F73)))
                Row(Modifier.fillMaxWidth().padding(vertical = 21.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { match = (match + pairings.lastIndex) % pairings.size }) {
                        Glyph(Icons.Rounded.ChevronLeft, Snow, desc = "Previous fixture")
                    }
                    listOf(game.home, game.away).forEachIndexed { index, club ->
                        if (index == 1) Label("VS", 18, Heavy, Snow, italic = true)
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(62.dp), Alignment.Center) {
                                Glyph(Icons.Rounded.Shield, if (index == 0) Snow else Color(0xFF75DBFF), 60)
                                Label(club.filter { it.isUpperCase() }.take(2), 17, Heavy, Ink)
                            }
                            Label(club, 14, Bold, Snow, center = true)
                        }
                    }
                    IconButton(onClick = { match = (match + 1) % pairings.size }) {
                        Glyph(Icons.Rounded.ChevronRight, Snow, desc = "Next fixture")
                    }
                }
            }
        }
        item { Segments(predictions, pick) { pick = it } }
        item {
            Panel {
                Column(Modifier.padding(16.dp), verticalArrangement = Gaps) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Gaps) {
                        OutlinedTextField(amount, { amount = it.filter(Char::isDigit).take(6) }, Modifier.weight(1f),
                            label = { Text("Points") }, isError = !valid, singleLine = true, shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        Button(onClick = { focus.clearFocus(); fan.simulate(match, pick, points) }, enabled = valid,
                            modifier = Modifier.height(52.dp)) { Text("Simulate") }
                    }
                    Label(when {
                        fan.balance == 0L -> "Reset virtual points in Profile to continue."
                        !valid -> "Enter 1 to ${fan.balance} points."
                        else -> "Virtual points only. A correct pick earns $points points. A miss costs $points."
                    }, 13, Semi, Muted)
                }
            }
        }
        if (fan.history.isNotEmpty()) item { Heading("Recent predictions") }
        items(fan.history) { round ->
            val teams = pairings[round.match]
            Panel {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Gaps) {
                    Column(Modifier.weight(1f)) {
                        Label("${teams.home}  ${round.home} – ${round.away}  ${teams.away}", 14, Bold)
                        Label(predictions[round.pick], 13, Semi, Muted)
                    }
                    val win = round.delta > 0
                    Label(if (win) "+${round.delta}" else round.delta.toString(), 16, Bold, if (win) Green else Muted)
                }
            }
        }
    }
}

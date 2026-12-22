package com.CraterMakerGames.CosmicAdventure.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.CraterMakerGames.CosmicAdventure.data.*
import com.CraterMakerGames.CosmicAdventure.training.Fan

@Composable
fun Leagues(fan: Fan, open: (Int) -> Unit) {
    LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PagePad, horizontalArrangement = Gaps, verticalArrangement = Gaps) {
        items(FootballData.leagues.sortedByDescending { it.id == fan.favorite }, key = { it.id }) { league ->
            Panel(action = { open(league.id) }) {
                Box(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(9.dp))
                        Badge(league.id, 56)
                        Box(Modifier.heightIn(min = 45.dp).padding(top = 5.dp), contentAlignment = Alignment.Center) {
                            Label(league.name.removePrefix("UEFA "), 15, Bold, center = true)
                        }
                        Label(league.country, 12, Semi, Muted)
                    }
                    Pin(fan, league, Modifier.align(Alignment.TopEnd))
                }
            }
        }
    }
}

@Composable
private fun Pin(fan: Fan, league: League, modifier: Modifier = Modifier) {
    val favorite = fan.favorite == league.id
    IconButton(onClick = { fan.pin(if (favorite) 0 else league.id) }, modifier = modifier) {
        Glyph(if (favorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            if (favorite) Blue else Muted, 22, if (favorite) "Remove favorite" else "Set favorite")
    }
}

@Composable
fun Competition(league: League, fan: Fan) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val current = FootballData.season()
    var year by rememberSaveable { mutableIntStateOf(current) }
    var menu by remember { mutableStateOf(false) }
    val season = Season(league.id, year)
    val (feed, retry) = when (page) {
        0 -> Scores.table.observe(season)
        1 -> Scores.leaders.observe(season)
        2 -> Scores.next.observe(season)
        else -> Scores.results.observe(season)
    }
    val rows = (feed as? Feed.Ready)?.items.orEmpty()
    val list = rememberLazyListState()
    LaunchedEffect(year, page) { list.scrollToItem(0) }
    LazyColumn(state = list, contentPadding = PagePad, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item {
            Panel {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Badge(league.id, 48)
                    Column(Modifier.weight(1f)) {
                        Label(league.country, 12, Semi, Muted)
                        Label(league.name, 19, Bold)
                    }
                    Pin(fan, league)
                }
            }
        }
        item { Segments(listOf("Table", "Scorers", "Next", "Results"), page) { page = it } }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    TextButton(onClick = { menu = true }) {
                        Glyph(Icons.Rounded.CalendarMonth, size = 17)
                        Label("  Season $year/${(year + 1) % 100}", 14, Bold, Blue)
                        Glyph(Icons.Rounded.ExpandMore)
                    }
                    // Keep the immersive activity in control of system bars while the menu is open.
                    BackHandler(enabled = menu) { menu = false }
                    DropdownMenu(menu, { menu = false }, properties = PopupProperties(focusable = false)) {
                        for (y in current downTo current - 6) {
                            DropdownMenuItem(text = { Text("$y/${(y + 1) % 100}") }, onClick = { menu = false; year = y })
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Tool(Icons.Rounded.Refresh, "Refresh", retry)
            }
        }
        if (rows.isEmpty()) item { FeedNotice(feed, retry, "No data available for this season") }
        else when (page) {
            0 -> {
                item { TableRow(null) }
                items(rows.size) { TableRow(rows[it] as Standing) }
            }
            1 -> items(rows.size) { Leader(rows[it] as Scorer) }
            else -> items(rows.size) { Panel { GameLine(rows[it] as Fixture, showDate = true) } }
        }
    }
}

@Composable
private fun TableRow(team: Standing?) {
    var expanded by remember(team?.teamId) { mutableStateOf(false) }
    val top = team != null && team.rank <= 3
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
        .background(if (team == null) Color.Transparent else Snow)
        .clickable(enabled = team != null) { expanded = !expanded }.padding(horizontal = 10.dp)) {
        Row(Modifier.padding(vertical = if (team == null) 3.dp else 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Label(team?.rank?.toString() ?: "#", 12, Bold, if (top) Blue else Muted, Modifier.width(25.dp), center = true)
            if (team != null) Photo(team.teamLogo, 24)
            Label(team?.teamName ?: "Club", 13, Semi, modifier = Modifier.weight(1f).padding(horizontal = 6.dp), lines = 2)
            val cells = if (team == null) listOf("P", "GD", "Pts") else listOf(team.played, team.goalDifference, team.points)
            cells.forEachIndexed { index, value ->
                Label(value.toString(), 13, if (index == 2) Bold else Semi, if (index == 2) Blue else Muted,
                    Modifier.width(34.dp), center = true)
            }
            Spacer(Modifier.width(6.dp))
            if (team != null) Glyph(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, Muted, 16)
            else Spacer(Modifier.width(16.dp))
        }
        if (team != null && expanded) {
            HorizontalDivider(color = Rule)
            Label("Won ${team.win}   •   Drawn ${team.draw}   •   Lost ${team.lose}", 13, Bold, modifier = Modifier.padding(9.dp))
            Label("Goals ${team.goalsFor} – ${team.goalsAgainst}     Form ${team.form ?: "–"}", 13, Semi, Muted,
                Modifier.padding(start = 9.dp, bottom = 12.dp))
        }
    }
}

@Composable
private fun Leader(scorer: Scorer) {
    Panel {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Label(scorer.rank.toString(), 15, Bold, if (scorer.rank <= 3) Blue else Muted, Modifier.width(21.dp), center = true)
            Photo(scorer.photo, 44, true)
            Column(Modifier.weight(1f)) {
                Label(scorer.playerName, 15, Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Photo(scorer.teamLogo, 15)
                    Label(" " + scorer.teamName, 12, Semi, Muted, lines = 1)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Label("${scorer.goals} goals", 15, Heavy, Blue)
                Label("${scorer.assists} assists", 12, Semi, Muted)
            }
        }
    }
}

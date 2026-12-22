package com.CraterMakerGames.CosmicAdventure.ui

import android.app.DatePickerDialog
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.CraterMakerGames.CosmicAdventure.R
import com.CraterMakerGames.CosmicAdventure.data.*
import com.CraterMakerGames.CosmicAdventure.training.Fan
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun LocalDate.label(pattern: String) = format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
private fun Fixture.localTime(pattern: String) = if (timestamp <= 0) "TBD" else
    Instant.ofEpochSecond(timestamp).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))

private fun Fixture.stateLabel() = when {
    statusShort == "HT" -> "HT"
    isLive -> elapsed?.let { "$it′" } ?: "LIVE"
    statusShort == "NS" -> localTime("HH:mm")
    else -> statusShort.ifBlank { "TBD" }
}

private fun List<Fixture>.ordered(favorite: Int): List<Fixture> {
    val order = (listOf(favorite) + FootballData.leagues.map { it.id }).distinct()
    return sortedWith(compareBy<Fixture>({ !it.isLive }, { order.indexOf(it.leagueId).let { i ->
        if (i < 0) order.size else i
    } }, { it.timestamp }))
}

@Composable
fun Home(date: LocalDate, fan: Fan, calendar: () -> Unit, all: () -> Unit, open: (Int) -> Unit, play: () -> Unit) {
    val (feed, retry) = Scores.day.observe(date)
    val games = remember(feed, fan.favorite) { (feed as? Feed.Ready)?.items?.ordered(fan.favorite).orEmpty().take(3) }
    LazyColumn(contentPadding = PagePad, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item { Hero(R.drawable.stadium, "Matchday", date.label("EEEE, d MMMM"), Icons.Rounded.CalendarMonth,
            "View matches", true, calendar) }
        item { Heading("Top leagues", "See all", all) }
        item {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val count = if (maxWidth >= 374.dp) 5 else 4
                val width = (maxWidth - 8.dp * (count - 1)) / count
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FootballData.leagues.sortedByDescending { it.id == fan.favorite }, key = { it.id }) { league ->
                        Column(Modifier.width(width).clip(RoundedCornerShape(17.dp)).background(Snow)
                            .border(1.dp, Rule, RoundedCornerShape(17.dp)).clickable { open(league.id) }
                            .padding(vertical = 11.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Badge(league.id, 38)
                            Spacer(Modifier.height(8.dp))
                            Label(when (league.id) {
                                39 -> "Premier"
                                2 -> "UCL"
                                3 -> "UEL"
                                94 -> "Primeira"
                                else -> league.name
                            }, if (width < 69.dp) 10 else 11, Bold, lines = 1)
                        }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Label("Today’s matches", 21, Bold, modifier = Modifier.weight(1f))
                if (games.any { it.isLive }) LiveTag()
                IconButton(onClick = retry, modifier = Modifier.size(40.dp)) {
                    Glyph(Icons.Rounded.Refresh, size = 21, desc = "Refresh matches")
                }
            }
        }
        if (games.isEmpty()) item { FeedNotice(feed, retry, "No fixtures scheduled today") }
        else {
            groups(games)
            item {
                TextButton(calendar, Modifier.fillMaxWidth()) {
                    Label("All matches", 14, Bold, Blue)
                    Glyph(Icons.Rounded.ChevronRight, size = 18)
                }
            }
        }
        item { Hero(R.drawable.tactics, "Tactics & picks", "Training ground", Icons.Rounded.SportsEsports, "Play now", action = play) }
    }
}

@Composable
private fun LiveTag() {
    Row(Modifier.background(Color(0xFFD8F8EE), CircleShape).padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).background(Green, CircleShape))
        Label(" LIVE", 10, Heavy, Green)
    }
}

@Composable
fun CalendarPage(today: LocalDate, fan: Fan, searchRequested: Boolean, consumed: () -> Unit) {
    var day by rememberSaveable(today) { mutableLongStateOf(today.toEpochDay()) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val date = LocalDate.ofEpochDay(day)
    val context = LocalContext.current
    val (feed, retry) = Scores.day.observe(date)
    val focus = remember { FocusRequester() }
    val state = rememberLazyListState()
    LaunchedEffect(searchRequested) {
        if (searchRequested) {
            day = today.toEpochDay()
            searching = true
            mode = 0
            query = ""
            consumed()
        }
    }
    LaunchedEffect(day, mode, query) {
        if (query.isBlank()) state.scrollToItem(0) else state.scrollToItem(2)
    }
    val games = remember(feed, mode, query, fan.favorite) {
        (feed as? Feed.Ready)?.items.orEmpty().filter {
            val matches = it.homeName.contains(query.trim(), true) || it.awayName.contains(query.trim(), true)
                || it.leagueName.contains(query.trim(), true)
            matches && when (mode) {
                1 -> it.isLive
                2 -> it.statusShort in setOf("NS", "TBD")
                3 -> it.isFinished
                else -> true
            }
        }.ordered(fan.favorite)
    }
    LazyColumn(state = state, contentPadding = PagePad, verticalArrangement = Gaps) {
        item {
            Panel {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { day -= 7 }) { Glyph(Icons.Rounded.ChevronLeft, desc = "Previous week") }
                    Row(Modifier.weight(1f).clickable {
                        DatePickerDialog(context, { _, y, m, d -> day = LocalDate.of(y, m + 1, d).toEpochDay() },
                            date.year, date.monthValue - 1, date.dayOfMonth).apply {
                            window?.hideSystemBars()
                            show()
                        }
                    }.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically) {
                        Glyph(Icons.Rounded.CalendarMonth, size = 19, desc = "Choose date")
                        Label(date.label("  MMMM yyyy"), 15, Bold)
                    }
                    IconButton(onClick = { day += 7 }) { Glyph(Icons.Rounded.ChevronRight, desc = "Next week") }
                }
                Row(Modifier.padding(start = 9.dp, end = 9.dp, bottom = 12.dp)) {
                    for (offset in -3L..3L) {
                        val d = date.plusDays(offset)
                        val selected = offset == 0L
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Blue else Color.Transparent).clickable { day = d.toEpochDay() }
                            .padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Label(d.label("EEE"), 11, Semi, if (selected) Snow else Muted)
                            Label(d.dayOfMonth.toString(), 17, Bold, if (selected) Snow else Ink, Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }
        }
        item { Segments(listOf("All", "Live", "Upcoming", "Results"), mode) { mode = it } }
        item {
            if (searching) LaunchedEffect(Unit) { focus.requestFocus() }
            if (searching) OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().focusRequester(focus),
                singleLine = true, placeholder = { Text("Search team or league") }, shape = CircleShape,
                trailingIcon = { IconButton(onClick = { query = ""; searching = false }) {
                    Glyph(Icons.Rounded.Close, desc = "Close search")
                } })
            else Row(verticalAlignment = Alignment.CenterVertically) {
                Label(if (today == date) "Today" else date.label("EEE, d MMM"), 20, Bold, modifier = Modifier.weight(1f))
                if (today != date) TextButton(onClick = { day = today.toEpochDay() }) { Text("Today") }
                Tool(Icons.Rounded.Search, "Search teams") { searching = true }
                Tool(Icons.Rounded.Refresh, "Refresh", retry)
            }
        }
        if (games.isEmpty()) item { FeedNotice(feed, retry) } else groups(games)
    }
}

private fun LazyListScope.groups(games: List<Fixture>) {
    games.groupBy { it.leagueId }.forEach { (id, matches) ->
        val first = matches.first()
        item {
            Panel {
                Row(Modifier.fillMaxWidth().background(Color(0xFFFDFEFF)).padding(horizontal = 15.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Badge(id, 22, first.leagueLogo)
                    Label(first.leagueName, 13, Bold, modifier = Modifier.weight(1f), lines = 2)
                    if (matches.any { it.isLive }) LiveTag()
                }
                matches.forEach {
                    HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = Rule)
                    GameLine(it)
                }
            }
        }
    }
}

@Composable
fun GameLine(game: Fixture, showDate: Boolean = false) {
    var details by remember(game.fixtureId) { mutableStateOf(false) }
    val score = if (game.homeGoals != null && game.awayGoals != null) "${game.homeGoals} – ${game.awayGoals}" else null
    val tint = if (game.isLive) Green else Ink
    Row(Modifier.fillMaxWidth().clickable { details = true }.padding(horizontal = 10.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Label(game.homeName, 13, Semi, modifier = Modifier.weight(1f), lines = 2, center = true)
        Photo(game.homeLogo, 31)
        Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (showDate) Label(game.localTime("d MMM"), 11, Semi, Muted)
            Label(score ?: game.stateLabel(), if (score == null) 15 else 18, Heavy, tint)
            if (score != null) Label(game.stateLabel(), 11, Bold, if (game.isLive) Green else Muted)
        }
        Photo(game.awayLogo, 31)
        Label(game.awayName, 13, Semi, modifier = Modifier.weight(1f), lines = 2, center = true)
    }
    if (details) ImmersiveAlertDialog(onDismissRequest = { details = false }, containerColor = Snow,
        icon = { Badge(game.leagueId, 42, game.leagueLogo) },
        title = { Label(game.leagueName, 19, Bold, center = true) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Gaps) {
                Label(game.localTime("EEE, d MMM yyyy  •  HH:mm"), 13, Semi, Muted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf(game.homeName to game.homeLogo, game.awayName to game.awayLogo).forEachIndexed { index, team ->
                        if (index == 1) Label(score ?: "vs", 22, Heavy, tint)
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Photo(team.second, 50)
                            Label(team.first, 14, Bold, modifier = Modifier.padding(top = 8.dp), center = true)
                        }
                    }
                }
                Label(game.statusLong, 14, Semi, Blue)
                game.venue?.let { Label(it, 13, Semi, Muted, center = true) }
            }
        }, confirmButton = { TextButton({ details = false }) { Text("Close") } })
}

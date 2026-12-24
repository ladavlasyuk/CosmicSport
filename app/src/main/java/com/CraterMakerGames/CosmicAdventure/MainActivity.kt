package com.CraterMakerGames.CosmicAdventure

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.CraterMakerGames.CosmicAdventure.R
import com.CraterMakerGames.CosmicAdventure.data.*
import com.CraterMakerGames.CosmicAdventure.training.*
import com.CraterMakerGames.CosmicAdventure.ui.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.hideSystemBars()
    }

    @OptIn(ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.hideSystemBars()
        setContent {
            val keyboardVisible = WindowInsets.isImeVisible
            LaunchedEffect(keyboardVisible) {
                if (!keyboardVisible) window.hideSystemBars()
            }
            MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Paper,
                surface = Snow, onSurface = Ink, onBackground = Ink, surfaceContainerHigh = Snow)) {
                val context = LocalContext.current
                Sport(remember { Fan(context.applicationContext) }) {
                    context.startActivity(Intent(context, PrivacyNoticeActivity::class.java))
                }
            }
        }
    }
}

private enum class Tab(val title: String, val icon: ImageVector, val selected: ImageVector) {
    Home("Home", Icons.Outlined.Home, Icons.Rounded.Home),
    Matches("Matches", Icons.Outlined.CalendarMonth, Icons.Rounded.CalendarMonth),
    Leagues("Leagues", Icons.Outlined.EmojiEvents, Icons.Rounded.EmojiEvents),
    Play("Play", Icons.Outlined.SportsEsports, Icons.Rounded.SportsEsports)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Sport(fan: Fan, openPolicy: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var searchRequested by rememberSaveable { mutableStateOf(false) }
    var league by rememberSaveable { mutableIntStateOf(0) }
    var drill by rememberSaveable { mutableIntStateOf(-1) }
    var profile by rememberSaveable { mutableStateOf(false) }
    var predictor by rememberSaveable { mutableStateOf(false) }
    var today by remember { mutableStateOf(FootballData.today) }
    LifecycleResumeEffect(Unit) {
        today = FootballData.today
        onPauseOrDispose {}
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            today = FootballData.today
        }
    }
    val holder = rememberSaveableStateHolder()
    val sub = profile || league != 0 || drill >= 0 || predictor
    val back = {
        when {
            profile -> {
                holder.removeState("Profile")
                profile = false
            }
            league != 0 -> league = 0
            drill >= 0 -> {
                holder.removeState("drill$drill")
                drill = -1
            }
            predictor -> predictor = false
            else -> tab = Tab.Home
        }
    }
    // Keep consuming system Back on Home so Android doesn't leave the app.
    BackHandler(onBack = back)
    // Large screens and multi-window mode can override the portrait request.
    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        Column(
            Modifier.fillMaxSize().background(Paper).safeDrawingPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Glyph(Icons.Rounded.ScreenRotation, Blue, 42)
            Label("Turn your device upright to continue", 20, Bold, center = true)
        }
        return
    }
    val title = when {
        profile -> "Profile"
        league != 0 -> "Competition"
        drill >= 0 -> "Tactics"
        predictor -> "Predictor"
        else -> tab.title
    }
    val route = when {
        league != 0 -> "league$league"
        drill >= 0 -> "drill$drill"
        else -> title
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE7F4FF), Paper, Paper)))
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
        .imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).widthIn(max = 700.dp).fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(66.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (sub) {
                    Tool(Icons.AutoMirrored.Rounded.ArrowBack, "Go back", back)
                    Spacer(Modifier.width(10.dp))
                }
                if (!sub && tab == Tab.Home) {
                    Box(Modifier.size(40.dp).clip(CircleShape), Alignment.Center) {
                        Image(painterResource(R.drawable.ic_launcher_foreground), null,
                            Modifier.requiredSize(60.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Label("Cosmic", 24, Heavy, italic = true)
                    Label(" Sport", 24, Heavy, Blue, italic = true)
                } else Label(title, 25, Heavy)
                Spacer(Modifier.weight(1f))
                if (!sub) {
                    if (tab == Tab.Home) {
                        Tool(Icons.Rounded.Search, "Search matches") {
                            holder.removeState(Tab.Matches.title)
                            tab = Tab.Matches
                            searchRequested = true
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = { profile = true }) {
                        Box(Modifier.size(40.dp).background(Blue, CircleShape), Alignment.Center) {
                            if (fan.name.isEmpty()) Glyph(Icons.Rounded.Person, Snow, 23, "Profile")
                            else Label(fan.name.take(1).uppercase(), 18, Bold, Snow)
                        }
                    }
                }
            }
            holder.SaveableStateProvider(route) {
                when {
                    profile -> Profile(fan, openPolicy)
                    league != 0 -> Competition(FootballData.leagues.first { it.id == league }, fan)
                    drill >= 0 -> Tactics(fan, drill) {
                        holder.removeState("drill$drill")
                        drill = if (it == drills.size) -1 else it
                    }
                    predictor -> Predictor(fan)
                    tab == Tab.Home -> Home(today, fan, {
                        holder.removeState(Tab.Matches.title)
                        tab = Tab.Matches
                    }, { tab = Tab.Leagues },
                        { league = it }, { tab = Tab.Play })
                    tab == Tab.Matches -> CalendarPage(today, fan, searchRequested) { searchRequested = false }
                    tab == Tab.Leagues -> Leagues(fan) { league = it }
                    else -> PlayHub(fan, { predictor = true }, { drill = it })
                }
            }
        }
        if (!sub && !WindowInsets.isImeVisible) {
            HorizontalDivider(color = Rule)
            Row(Modifier.background(Snow).fillMaxWidth().navigationBarsPadding().height(70.dp)) {
                Tab.entries.forEach { item ->
                    val active = tab == item
                    val tint = if (active) Blue else Muted
                    Column(Modifier.weight(1f).fillMaxHeight().clickable { tab = item },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Box(Modifier.size(54.dp, 32.dp).background(if (active) Sky else Color.Transparent, CircleShape),
                            Alignment.Center) { Glyph(if (active) item.selected else item.icon, tint, 24) }
                        Label(item.title, 12, if (active) Bold else Semi, tint, Modifier.padding(top = 3.dp))
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight().clickable { openPolicy() },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Box(Modifier.size(54.dp, 32.dp), Alignment.Center) { Glyph(Icons.Rounded.Shield, Muted, 24) }
                    Label("Privacy Policy", 12, Semi, Muted, Modifier.padding(top = 3.dp), lines = 1)
                }
            }
        } else Spacer(Modifier.navigationBarsPadding())
    }
}

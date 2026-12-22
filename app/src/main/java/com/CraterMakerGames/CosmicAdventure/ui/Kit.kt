package com.CraterMakerGames.CosmicAdventure.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.CraterMakerGames.CosmicAdventure.R
import com.CraterMakerGames.CosmicAdventure.data.*

val Blue = Color(0xFF096DF4)
val Sky = Color(0xFFE2F1FF)
val Paper = Color(0xFFF3F8FF)
val Ink = Color(0xFF102441)
val Muted = Color(0xFF586D88)
val Rule = Color(0xFFE2EBF6)
val Green = Color(0xFF008561)
val Snow = Color.White
val Radii = RoundedCornerShape(20.dp)
val Edge = 18.dp
val Bold = FontWeight.Bold
val Heavy = FontWeight.Black
val Semi = FontWeight.SemiBold
val PagePad = PaddingValues(start = Edge, end = Edge, bottom = 26.dp, top = 6.dp)
val Gaps = Arrangement.spacedBy(12.dp)

@Composable
fun Label(value: String, size: Int = 14, weight: FontWeight = FontWeight.Normal,
          color: Color = Ink, modifier: Modifier = Modifier, lines: Int = Int.MAX_VALUE,
          center: Boolean = false, italic: Boolean = false) {
    Text(value, modifier, color, fontSize = size.sp, fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        fontWeight = weight, letterSpacing = (if (size >= 19) -0.75 else 0.0).sp,
        textAlign = if (center) TextAlign.Center else TextAlign.Start, maxLines = lines,
        overflow = TextOverflow.Ellipsis, lineHeight = (size * 1.24).sp)
}

@Composable
fun Glyph(icon: ImageVector, tint: Color = Blue, size: Int = 22, desc: String? = null) =
    Icon(icon, desc, Modifier.size(size.dp), tint)

@Composable
fun Tool(icon: ImageVector, desc: String, action: () -> Unit) {
    IconButton(onClick = action) {
        Box(Modifier.size(40.dp).background(Snow, CircleShape).border(1.dp, Rule, CircleShape),
            Alignment.Center) { Glyph(icon, Ink, 21, desc) }
    }
}

@Composable
fun Heading(title: String, action: String? = null, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Label(title, 21, Bold, modifier = Modifier.weight(1f))
        if (action != null) Row(Modifier.clip(CircleShape).clickable(onClick = onClick).padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Label(action, 13, Bold, Blue)
            Glyph(Icons.Rounded.ChevronRight, size = 17)
        }
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, action: (() -> Unit)? = null, body: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(Radii).background(Snow).border(1.dp, Rule, Radii)
        .then(if (action != null) Modifier.clickable(onClick = action) else Modifier), content = body)
}

@Composable
fun Hero(photo: Int, title: String, kicker: String, icon: ImageVector, cta: String,
         primary: Boolean = false, action: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = if (primary) 166.dp else 134.dp)
        .clip(RoundedCornerShape(24.dp)).background(Blue).clickable(onClick = action)) {
        Image(painterResource(photo), null, Modifier.matchParentSize(),
            alignment = Alignment.CenterEnd, contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
            0f to Color(0xE5053D9D), .39f to Color(0xB40556BB), .73f to Color.Transparent)))
        Column(Modifier.align(Alignment.CenterStart).padding(horizontal = 20.dp, vertical = 17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Glyph(icon, Snow, 16)
                Label(kicker, 13, Semi, Snow)
            }
            Label(title, if (primary) 36 else 27, Heavy, Snow, Modifier.padding(top = 3.dp), italic = true)
            Spacer(Modifier.height(if (primary) 19.dp else 12.dp))
            Row(Modifier.background(Snow, CircleShape).padding(horizontal = 15.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Label(cta, 13, Bold, Blue)
                Glyph(Icons.AutoMirrored.Rounded.ArrowForward, size = 16)
            }
        }
    }
}

private val badges = mapOf(
    39 to R.drawable.league_39, 140 to R.drawable.league_140, 135 to R.drawable.league_135,
    78 to R.drawable.league_78, 61 to R.drawable.league_61, 2 to R.drawable.league_2,
    3 to R.drawable.league_3, 88 to R.drawable.league_88, 94 to R.drawable.league_94,
    203 to R.drawable.league_203
)

@Composable
fun Badge(id: Int, size: Int, url: String = "") {
    val badge = badges[id]
    if (badge != null) Image(painterResource(badge), null, Modifier.size(size.dp).then(if (id == 61) Modifier.scale(1.35f) else Modifier))
    else Photo(url, size)
}

@Composable
fun Photo(url: String, size: Int, player: Boolean = false) {
    val placeholder = painterResource(R.drawable.placeholder)
    AsyncImage(url.takeIf { it.startsWith("https://") }, null,
        Modifier.size(size.dp).then(if (player) Modifier.clip(CircleShape) else Modifier),
        placeholder = placeholder, error = placeholder, fallback = placeholder)
}

@Composable
fun Segments(entries: List<String>, index: Int, select: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(CircleShape).background(Color(0xFFE2EDFB)).padding(4.dp)) {
        entries.forEachIndexed { i, text ->
            val selected = index == i
            Label(text, 13, Bold, if (selected) Snow else Muted, Modifier.weight(1f).clip(CircleShape)
                .background(if (selected) Blue else Color.Transparent)
                .clickable { select(i) }.padding(vertical = 11.dp), center = true)
        }
    }
}

@Composable
fun FeedNotice(state: Feed<*>, retry: () -> Unit, empty: String = "No matches for this selection") {
    Panel {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (state) {
                Feed.Loading -> CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                is Feed.Failure -> {
                    Glyph(Icons.Rounded.CloudOff, Muted, 25)
                    Label(state.message, 14, Semi, Muted, center = true)
                    TextButton(onClick = retry) { Label("Try again", 14, Bold, Blue) }
                }
                else -> {
                    Glyph(Icons.Rounded.SportsSoccer, Blue, 28)
                    Label(empty, 14, Semi, Muted, center = true)
                }
            }
        }
    }
}

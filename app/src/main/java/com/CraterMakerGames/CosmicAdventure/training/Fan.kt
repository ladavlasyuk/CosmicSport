package com.CraterMakerGames.CosmicAdventure.training

import android.content.Context
import androidx.compose.runtime.*
import androidx.core.content.edit
import kotlin.math.exp
import kotlin.random.Random
import org.json.JSONArray

data class Pairing(val home: String, val away: String, val homePower: Int, val awayPower: Int)
val pairings = listOf(
    Pairing("Northline FC", "Harbor City", 73, 67),
    Pairing("Redwick United", "Summit Rovers", 66, 75),
    Pairing("Milltown SC", "Kingsgate FC", 64, 62),
    Pairing("Westhaven FC", "Rivergate Athletic", 72, 70)
)
val predictions = listOf("Home win", "Draw", "Away win")

data class Round(val match: Int, val home: Int, val away: Int, val pick: Int, val delta: Int) {
    fun json() = JSONArray(listOf(match, home, away, pick, delta))
}

fun play(index: Int, pick: Int, amount: Int, rng: Random = Random.Default): Round {
    require(pick in predictions.indices && amount in 1..999999)
    fun goals(mean: Double): Int {
        val threshold = exp(-mean)
        var product = rng.nextDouble()
        var count = 0
        while (product > threshold) {
            count++
            product *= rng.nextDouble()
        }
        return count
    }
    val game = pairings[index]
    val home = goals(game.homePower / 47.0)
    val away = goals(game.awayPower / 55.0)
    val correct = 1 - home.compareTo(away)
    return Round(index, home, away, pick, if (correct == pick) amount else -amount)
}

class Fan(context: Context) {
    private val store = context.getSharedPreferences("fan", Context.MODE_PRIVATE)
    var name by mutableStateOf(store.getString("name", "").orEmpty())
        private set
    var favorite by mutableIntStateOf(store.getInt("favorite", 39))
        private set
    var solved by mutableStateOf(store.getStringSet("solved", null).orEmpty().toSet())
        private set
    var balance by mutableLongStateOf(store.getLong("balance", 1000L))
        private set
    var history by mutableStateOf(runCatching {
        val array = JSONArray(store.getString("history", "[]"))
        List(array.length()) { i ->
            with(array.getJSONArray(i)) { Round(getInt(0), getInt(1), getInt(2), getInt(3), getInt(4)) }
        }
    }.getOrDefault(emptyList()))
        private set

    fun rename(value: String) {
        name = value.trim().take(32)
        store.edit { putString("name", name) }
    }
    fun pin(id: Int) {
        favorite = id
        store.edit { putInt("favorite", favorite) }
    }
    fun progress(id: String?) {
        solved = if (id == null) emptySet() else solved + id
        store.edit { putStringSet("solved", solved) }
    }
    fun simulate(index: Int, pick: Int, amount: Int) {
        require(amount.toLong() in 1..balance)
        val round = play(index, pick, amount)
        save(balance + round.delta, (listOf(round) + history).take(20))
    }
    fun reset() = save(1000L, emptyList())
    private fun save(points: Long, rounds: List<Round>) {
        balance = points
        history = rounds
        store.edit {
            putLong("balance", balance)
            putString("history", JSONArray(history.map { it.json() }).toString())
        }
    }
}

package com.CraterMakerGames.CosmicAdventure.data

import android.util.LruCache
import androidx.compose.runtime.*
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.*

sealed interface Feed<out T> {
    data object Loading : Feed<Nothing>
    data class Failure(val message: String) : Feed<Nothing>
    data class Ready<T>(val items: List<T>) : Feed<T>
}

/** Share in-flight requests across screens and rotations. Never cache HTTP headers. */
class FeedSource<K : Any, T>(private val ttl: Long, private val fetch: (K) -> List<T>) {
    private val cache = LruCache<K, Pair<Long, Deferred<Feed<T>>>>(8)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Synchronized
    private fun request(key: K, refresh: Boolean): Deferred<Feed<T>> {
        val now = android.os.SystemClock.elapsedRealtime()
        cache.get(key)?.let { (time, result) ->
            if (result.isActive || (!refresh && now - time < ttl)) return result
        }
        val result = scope.async {
            try {
                Feed.Ready(fetch(key))
            } catch (error: IOException) {
                val reason = error.message.orEmpty()
                Feed.Failure(if (reason.startsWith("The ") || reason.startsWith("This ") ||
                    reason.startsWith("Football service")) reason else "Check your internet connection and try again.")
            }
        }
        cache.put(key, now to result)
        return result
    }

    @Composable
    fun observe(key: K): Pair<Feed<T>, () -> Unit> {
        var refresh by remember(this, key) { mutableIntStateOf(0) }
        val state = key(this, key, refresh) {
            produceState<Feed<T>>(Feed.Loading) { value = request(key, refresh > 0).await() }
        }
        return state.value to { refresh++ }
    }
}

data class Season(val league: Int, val year: Int)

object Scores {
    val day = FeedSource<LocalDate, Fixture>(60_000, FootballData::fixtures)
    val table = FeedSource<Season, Standing>(300_000) { FootballData.standings(it.league, it.year) }
    val leaders = FeedSource<Season, Scorer>(300_000) { FootballData.scorers(it.league, it.year) }
    val next = FeedSource<Season, Fixture>(120_000) { FootballData.upcoming(it.league, it.year) }
    val results = FeedSource<Season, Fixture>(120_000) { FootballData.recent(it.league, it.year) }
}

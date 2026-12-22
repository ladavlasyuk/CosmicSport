package com.CraterMakerGames.CosmicAdventure

import com.CraterMakerGames.CosmicAdventure.data.FootballData
import com.CraterMakerGames.CosmicAdventure.training.*
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import kotlin.math.hypot
import kotlin.random.Random

class SportTest {
    @Test fun juneAndJulyBelongToDifferentSeasons() {
        assertEquals(2025, FootballData.season(LocalDate.of(2026, 6, 30)))
        assertEquals(2026, FootballData.season(LocalDate.of(2026, 7, 1)))
    }

    @Test fun allTenCompetitionsAreAvailable() {
        assertEquals(setOf(39, 140, 135, 78, 61, 2, 3, 88, 94, 203), FootballData.leagues.map { it.id }.toSet())
    }

    @Test fun identicalSimulationsRewardExactlyOneOutcome() {
        for (match in pairings.indices) repeat(50) { seed ->
            val rounds = predictions.indices.map { play(match, it, 25, Random(seed)) }
            val winner = rounds.single { it.delta > 0 }
            assertEquals(25, winner.delta)
            assertEquals(-25, rounds.sumOf { it.delta })
            when (winner.pick) {
                0 -> assertTrue(winner.home > winner.away)
                1 -> assertEquals(winner.home, winner.away)
                2 -> assertTrue(winner.home < winner.away)
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidPointsAreRejected() { play(0, 0, 0) }

    @Test fun drillsHaveOneBallAndDistinctPlayerPositions() {
        for (drill in drills) {
            assertEquals(1, drill.players.count { it.ball })
            assertTrue(drill.correctIndex in drill.moves.indices)
            assertTrue(drill.moves.all { it.route.size >= 2 })
            drill.players.forEachIndexed { index, player ->
                for (other in drill.players.drop(index + 1)) {
                    val dx = (player.spot.x - other.spot.x) * .93f
                    val dy = (player.spot.y - other.spot.y) * .518f
                    assertTrue(drill.title, hypot(dx, dy) > .066f)
                }
            }
        }
    }
}

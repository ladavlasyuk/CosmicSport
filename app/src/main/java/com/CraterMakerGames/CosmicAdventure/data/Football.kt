package com.CraterMakerGames.CosmicAdventure.data

data class League(
    val id: Int,
    val name: String,
    val country: String,
    val logo: String,
    val flag: String? = null
)

data class Fixture(
    val fixtureId: Long,
    val date: String,
    val timestamp: Long,
    val statusShort: String,
    val statusLong: String,
    val elapsed: Int?,
    val leagueId: Int,
    val leagueName: String,
    val leagueLogo: String,
    val homeId: Int,
    val homeName: String,
    val homeLogo: String,
    val awayId: Int,
    val awayName: String,
    val awayLogo: String,
    val homeGoals: Int?,
    val awayGoals: Int?,
    val venue: String?
) {
    val isLive: Boolean
        get() = when (statusShort) {
            "1H", "2H", "HT", "ET", "BT", "P", "LIVE" -> true
            else -> false
        }

    val isFinished: Boolean
        get() = when (statusShort) {
            "FT", "AET", "PEN", "AWD", "WO" -> true
            else -> false
        }
}

data class Standing(
    val rank: Int,
    val teamId: Int,
    val teamName: String,
    val teamLogo: String,
    val played: Int,
    val win: Int,
    val draw: Int,
    val lose: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val points: Int,
    val form: String?
) {
    val goalDifference: Int
        get() = goalsFor - goalsAgainst
}

data class Scorer(
    val rank: Int,
    val playerName: String,
    val teamName: String,
    val photo: String,
    val goals: Int,
    val assists: Int,
    val teamLogo: String = ""
)


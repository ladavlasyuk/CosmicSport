package com.CraterMakerGames.CosmicAdventure.data

import java.io.IOException
import java.net.URL
import java.time.LocalDate
import java.util.Random
import javax.net.ssl.HttpsURLConnection
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Blocking football service operations. Call the request methods on a worker thread. */
object FootballData {
    private const val BASE_URL = "https://v3.football.api-sports.io"
    private const val MEDIA_URL = "https://media.api-sports.io"

    private fun HttpsURLConnection.authorize() {
        val mask = Random(8245L)
        val bytes = intArrayOf(
            155, 82, 211, 207, 24, 201, 88, 82,
            66, 111, 233, 166, 130, 111, 251, 150,
            70, 33, 143, 96, 32, 186, 204, 179,
            5, 142, 222, 20, 248, 25, 105, 65
        )
        val chars = CharArray(bytes.size) { (bytes[it] xor mask.nextInt(256)).toChar() }
        try {
            setRequestProperty("x-apisports-key", chars.concatToString())
        } finally {
            chars.fill(0.toChar())
        }
    }

    val leagues: List<League> = listOf(
        league(39, "Premier League", "England", "gb"),
        league(140, "La Liga", "Spain", "es"),
        league(135, "Serie A", "Italy", "it"),
        league(78, "Bundesliga", "Germany", "de"),
        league(61, "Ligue 1", "France", "fr"),
        league(2, "UEFA Champions League", "World"),
        league(3, "UEFA Europa League", "World"),
        league(88, "Eredivisie", "Netherlands", "nl"),
        league(94, "Primeira Liga", "Portugal", "pt"),
        league(203, "Super Lig", "Turkey", "tr")
    )

    val today: LocalDate
        get() = LocalDate.now()

    fun fixtures(date: LocalDate): List<Fixture> =
        readResponse("/fixtures?date=$date", ::parseFixtures)

    fun upcoming(leagueId: Int, season: Int = season()): List<Fixture> =
        readResponse("/fixtures?league=$leagueId&season=$season&next=12", ::parseFixtures)

    fun recent(leagueId: Int, season: Int = season()): List<Fixture> =
        readResponse("/fixtures?league=$leagueId&season=$season&last=12", ::parseFixtures)

    fun standings(leagueId: Int, season: Int = season()): List<Standing> =
        readResponse("/standings?league=$leagueId&season=$season") { response ->
            if (response.length() == 0) return@readResponse emptyList()
            val groups = response.getJSONObject(0).getJSONObject("league").getJSONArray("standings")
            if (groups.length() == 0) return@readResponse emptyList()

            val standings = groups.getJSONArray(0)
            List(standings.length()) { index ->
                val row = standings.getJSONObject(index)
                val team = row.getJSONObject("team")
                val totals = row.getJSONObject("all")
                val goals = totals.getJSONObject("goals")
                Standing(
                    rank = row.getInt("rank"),
                    teamId = team.getInt("id"),
                    teamName = team.getString("name"),
                    teamLogo = team.optionalString("logo").orEmpty(),
                    played = totals.getInt("played"),
                    win = totals.getInt("win"),
                    draw = totals.getInt("draw"),
                    lose = totals.getInt("lose"),
                    goalsFor = goals.getInt("for"),
                    goalsAgainst = goals.getInt("against"),
                    points = row.getInt("points"),
                    form = row.optionalString("form")
                )
            }
        }

    fun scorers(leagueId: Int, season: Int = season()): List<Scorer> =
        readResponse("/players/topscorers?league=$leagueId&season=$season") { response ->
            List(response.length()) { index ->
                val row = response.getJSONObject(index)
                val player = row.getJSONObject("player")
                val statistics = row.getJSONArray("statistics").getJSONObject(0)
                val team = statistics.getJSONObject("team")
                val goals = statistics.getJSONObject("goals")
                Scorer(
                    rank = index + 1,
                    playerName = player.getString("name"),
                    teamName = team.getString("name"),
                    photo = player.optionalString("photo").orEmpty(),
                    goals = goals.optInt("total"),
                    assists = goals.optInt("assists"),
                    teamLogo = team.optionalString("logo").orEmpty()
                )
            }
        }

    private fun league(id: Int, name: String, country: String, countryCode: String? = null): League =
        League(
            id = id,
            name = name,
            country = country,
            logo = "$MEDIA_URL/football/leagues/$id.png",
            flag = countryCode?.let { "$MEDIA_URL/flags/$it.svg" }
        )

    fun season(date: LocalDate = today): Int {
        return if (date.monthValue >= 7) date.year else date.year - 1
    }

    private fun parseFixtures(response: JSONArray): List<Fixture> = List(response.length()) { index ->
        val row = response.getJSONObject(index)
        val fixture = row.getJSONObject("fixture")
        val status = fixture.getJSONObject("status")
        val league = row.getJSONObject("league")
        val teams = row.getJSONObject("teams")
        val home = teams.getJSONObject("home")
        val away = teams.getJSONObject("away")
        val goals = row.optJSONObject("goals")
        Fixture(
            fixtureId = fixture.getLong("id"),
            date = fixture.getString("date"),
            timestamp = fixture.getLong("timestamp"),
            statusShort = status.optionalString("short").orEmpty(),
            statusLong = status.optionalString("long").orEmpty(),
            elapsed = status.optionalInt("elapsed"),
            leagueId = league.getInt("id"),
            leagueName = league.getString("name"),
            leagueLogo = league.optionalString("logo").orEmpty(),
            homeId = home.optInt("id"),
            homeName = home.optionalString("name") ?: "TBD",
            homeLogo = home.optionalString("logo").orEmpty(),
            awayId = away.optInt("id"),
            awayName = away.optionalString("name") ?: "TBD",
            awayLogo = away.optionalString("logo").orEmpty(),
            homeGoals = goals?.optionalInt("home"),
            awayGoals = goals?.optionalInt("away"),
            venue = fixture.optJSONObject("venue")?.optionalString("name")
        )
    }

    private fun <T> readResponse(path: String, parse: (JSONArray) -> List<T>): List<T> {
        val connection = (URL("$BASE_URL$path").openConnection() as HttpsURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 30_000
            readTimeout = 30_000
            instanceFollowRedirects = false
            useCaches = false
            authorize()
        }

        try {
            val status = connection.responseCode
            if (status == HttpsURLConnection.HTTP_NO_CONTENT) return emptyList()
            if (status !in 200..299) throw IOException("Football service returned HTTP $status.")

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val payload = json.opt("errors")
            val hasErrors = when {
                payload == null || payload === JSONObject.NULL -> false
                payload is JSONArray -> payload.length() > 0
                payload is JSONObject -> payload.length() > 0
                payload is String -> payload.isNotBlank()
                else -> true
            }
            if (hasErrors) {
                val errors = json.optJSONObject("errors")
                throw IOException(when {
                    errors?.has("plan") == true -> "This date or season is outside your API plan."
                    errors?.has("requests") == true || errors?.has("rateLimit") == true ->
                        "The football data request limit has been reached."
                    else -> "The provider could not return these results."
                })
            }

            return parse(json.getJSONArray("response"))
        } catch (error: JSONException) {
            throw IOException("Football service returned invalid data.", error)
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONObject.optionalString(name: String): String? =
        if (isNull(name)) null else optString(name).takeIf { it.isNotBlank() }

    private fun JSONObject.optionalInt(name: String): Int? =
        if (isNull(name)) null else getInt(name)
}

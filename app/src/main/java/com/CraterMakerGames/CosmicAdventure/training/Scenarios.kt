package com.CraterMakerGames.CosmicAdventure.training

internal data class FieldSpot(val x: Float, val y: Float)

internal data class PitchPlayer(
    val number: Int,
    val spot: FieldSpot,
    val yours: Boolean,
    val ball: Boolean = false
)

internal data class TacticalMove(
    val label: String,
    val feedback: String,
    val route: List<FieldSpot>,
    val playerRun: Boolean = false
)

internal data class TacticalDrill(
    val id: String,
    val category: String,
    val title: String,
    val situation: String,
    val pitchDescription: String,
    val players: List<PitchPlayer>,
    val moves: List<TacticalMove>,
    val correctIndex: Int,
    val defending: Boolean = false
)

private fun spot(x: Float, y: Float) = FieldSpot(x, y)

private fun blue(number: Int, x: Float, y: Float, ball: Boolean = false) =
    PitchPlayer(number, spot(x, y), yours = true, ball = ball)

private fun opponent(number: Int, x: Float, y: Float, ball: Boolean = false) =
    PitchPlayer(number, spot(x, y), yours = false, ball = ball)

internal val drills = listOf(
    TacticalDrill(
        id = "first_press",
        category = "BUILD-UP",
        title = "Beat the first press",
        situation = "Two forwards are closing down your center backs. Your pivot is marked, but the far fullback has space.",
        pitchDescription = "Blue No. 4 has the ball. Blue No. 5 is across the back line, and blue No. 2 is free near the far touchline.",
        players = listOf(
            blue(4, .17f, .72f, ball = true), blue(5, .17f, .34f), blue(2, .37f, .15f),
            blue(6, .43f, .52f), blue(8, .56f, .34f), blue(7, .74f, .17f), blue(9, .68f, .60f),
            opponent(9, .29f, .65f), opponent(11, .33f, .41f), opponent(6, .51f, .49f),
            opponent(3, .67f, .35f), opponent(4, .75f, .72f)
        ),
        moves = listOf(
            TacticalMove(
                "Force the pass into the pivot",
                "The pass sends No. 6 into pressure from both sides. A turnover here would leave a short route to your goal.",
                listOf(spot(.17f, .72f), spot(.43f, .52f))
            ),
            TacticalMove(
                "Go around the press via No. 5",
                "No. 5 can switch the angle and find No. 2 on the far side. Two short passes take the ball outside the pressing pair.",
                listOf(spot(.17f, .72f), spot(.17f, .34f), spot(.37f, .15f))
            ),
            TacticalMove(
                "Carry into the central lane",
                "Carrying inside closes the angle to No. 5 and gives the nearest forward a chance to trap you.",
                listOf(spot(.17f, .72f), spot(.34f, .68f), spot(.45f, .60f)),
                playerRun = true
            )
        ),
        correctIndex = 1
    ),
    TacticalDrill(
        id = "counterpress",
        category = "TRANSITION",
        title = "Escape the counterpress",
        situation = "You win the ball in midfield. Three opponents close in at once, leaving the far winger free.",
        pitchDescription = "Blue No. 8 has the ball near the center circle. Blue No. 7 is wide on the far side. The opposing center back is tight to blue No. 9.",
        players = listOf(
            blue(8, .48f, .61f, ball = true), blue(7, .72f, .16f), blue(9, .77f, .53f),
            blue(6, .33f, .39f), blue(11, .68f, .85f), blue(5, .24f, .59f),
            opponent(6, .48f, .42f), opponent(8, .58f, .63f), opponent(11, .39f, .69f),
            opponent(4, .74f, .37f), opponent(3, .80f, .78f)
        ),
        moves = listOf(
            TacticalMove(
                "Play early to the far winger",
                "The diagonal releases No. 7 before the defenders can shift across. The winger can receive facing goal with room to run.",
                listOf(spot(.48f, .61f), spot(.72f, .16f))
            ),
            TacticalMove(
                "Hold the ball under pressure",
                "Shielding buys a moment, but the closing players can surround No. 8. The open wing may disappear while you wait.",
                listOf(spot(.48f, .61f), spot(.49f, .72f), spot(.52f, .69f)),
                playerRun = true
            ),
            TacticalMove(
                "Force a straight pass to No. 9",
                "The center back can step into the pass or pressure No. 9 on the first touch. The diagonal has a clearer lane.",
                listOf(spot(.48f, .61f), spot(.77f, .53f))
            )
        ),
        correctIndex = 0
    ),
    TacticalDrill(
        id = "delay_counter",
        category = "DEFENDING",
        title = "Delay the breakaway",
        situation = "The opponents break toward your goal. You are the nearest center back, with one teammate recovering behind the play.",
        pitchDescription = "Opposing No. 7 has the ball on the near side and attacks left. Blue No. 5 protects the middle, while blue No. 4 tracks back.",
        players = listOf(
            blue(5, .28f, .50f), blue(2, .23f, .25f), blue(4, .53f, .43f),
            blue(1, .05f, .50f), blue(6, .48f, .26f),
            opponent(7, .44f, .67f, ball = true), opponent(9, .37f, .34f),
            opponent(11, .48f, .86f), opponent(8, .66f, .51f)
        ),
        moves = listOf(
            TacticalMove(
                "Step out and tackle immediately",
                "A missed tackle removes you from the play. No. 7 can slip inside and send the central runner through.",
                listOf(spot(.28f, .50f), spot(.44f, .67f)),
                playerRun = true
            ),
            TacticalMove(
                "Drop diagonally and protect the middle",
                "Dropping toward goal keeps your body between the ball and the central runner. It forces the dribbler wide and gives No. 4 time to recover.",
                listOf(spot(.28f, .50f), spot(.25f, .56f), spot(.17f, .61f)),
                playerRun = true
            ),
            TacticalMove(
                "Follow the wide runner to the touchline",
                "Chasing the widest runner opens the direct lane to goal. Stay inside first and let the attack travel away from danger.",
                listOf(spot(.28f, .50f), spot(.27f, .83f), spot(.39f, .89f)),
                playerRun = true
            )
        ),
        correctIndex = 1,
        defending = true
    ),
    TacticalDrill(
        id = "cutback",
        category = "FINISHING",
        title = "Find the cutback",
        situation = "Your winger reaches the byline. Two defenders retreat toward goal while a teammate arrives unmarked at the edge of the box.",
        pitchDescription = "Blue No. 11 carries the ball near the right byline. Blue No. 8 is free behind the defenders, and blue No. 7 is marked at the far post.",
        players = listOf(
            blue(11, .94f, .82f, ball = true), blue(8, .78f, .52f), blue(7, .82f, .19f),
            blue(9, .83f, .38f), blue(2, .65f, .77f), opponent(1, .965f, .50f),
            opponent(5, .89f, .65f), opponent(4, .93f, .35f), opponent(2, .93f, .16f),
            opponent(6, .67f, .40f)
        ),
        moves = listOf(
            TacticalMove(
                "Shoot from the tight angle",
                "The goalkeeper covers the near post and the goal looks narrow from the byline. There is a clearer shot available from the middle.",
                listOf(spot(.94f, .82f), spot(1f, .56f))
            ),
            TacticalMove(
                "Lift the ball toward the far post",
                "No. 7 is marked and the high cross gives the defenders time to turn. A ground pass behind them reaches space sooner.",
                listOf(spot(.94f, .82f), spot(.965f, .49f), spot(.82f, .19f))
            ),
            TacticalMove(
                "Cut it back to No. 8",
                "The backward pass takes the retreating defenders out of the play. No. 8 can arrive facing goal for a first-time shot.",
                listOf(spot(.94f, .82f), spot(.78f, .52f))
            )
        ),
        correctIndex = 2
    )
)

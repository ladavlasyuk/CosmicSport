package com.CraterMakerGames.CosmicAdventure.entry

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.CraterMakerGames.CosmicAdventure.MainActivity

class EntryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = EntryStore(this)
        setContent {
            EntryScreen(
                settings = settings,
                showPage = ::showPage,
                enterTrail = {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            )
        }
    }
}

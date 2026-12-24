package com.CraterMakerGames.CosmicAdventure.entry

import android.app.Activity
import android.content.Intent
import android.os.Build
import com.CraterMakerGames.CosmicAdventure.R

internal fun Activity.showPage(startAddress: String) {
    val pageIntent = Intent(this, BrowserActivity::class.java).apply {
        putExtra(BrowserActivity.START_ADDRESS, startAddress)
    }
    startActivity(pageIntent)
    applyPageFade(this, closing = false)
    finish()
    applyPageFade(this, closing = true)
}

@Suppress("DEPRECATION")
private fun applyPageFade(activity: Activity, closing: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val type = if (closing) {
            Activity.OVERRIDE_TRANSITION_CLOSE
        } else {
            Activity.OVERRIDE_TRANSITION_OPEN
        }
        activity.overrideActivityTransition(
            type,
            R.anim.browser_fade_in,
            R.anim.browser_fade_out
        )
    } else {
        activity.overridePendingTransition(R.anim.browser_fade_in, R.anim.browser_fade_out)
    }
}

package com.CraterMakerGames.CosmicAdventure.entry

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

internal data class EntryTarget(val address: String, val proof: String? = null)

internal fun parseTarget(responseText: String): EntryTarget? {
    val rawText = responseText.trimStart()
    if (rawText.startsWith("{") || rawText.startsWith("[")) {
        val reader = JSONTokener(rawText)
        try {
            while (reader.nextClean() != '\u0000') {
                reader.back()
                findAddress(reader.nextValue())?.let { return EntryTarget(it) }
            }
        } catch (_: JSONException) {
            return null
        }
        return null
    }

    val segments = responseText.split('#', limit = 2)
    if (segments.size != 2 || segments.any { it.isBlank() }) return null
    return EntryTarget(segments[1], segments[0])
}

private fun findAddress(value: Any?): String? {
    when (value) {
        is JSONObject -> {
            val addressOption = (value.opt("rdstr") as? String)?.trim()
            if (addressOption != null && addressOption.toHttpUrlOrNull() != null) return addressOption
            for (key in value.keys()) {
                findAddress(value.opt(key))?.let { return it }
            }
        }
        is JSONArray -> for (index in 0 until value.length()) {
            findAddress(value.opt(index))?.let { return it }
        }
    }
    return null
}

package com.CraterMakerGames.CosmicAdventure.entry

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.entryData by preferencesDataStore(name = "cosmic_entry")

internal class EntryStore(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.entryData)
    private val proofKey = stringPreferencesKey("entry_proof")
    private val addressKey = stringPreferencesKey("entry_address")

    suspend fun resolve(fetch: suspend () -> String?): EntryRoute {
        savedAddress()?.let { return EntryRoute.Web(it) }
        val responseText = fetch()
        if (responseText.isNullOrBlank()) return EntryRoute.Retry
        val target = parseTarget(responseText) ?: return EntryRoute.Game
        saveTarget(target)
        return EntryRoute.Web(target.address)
    }

    private suspend fun savedAddress(): String? {
        val preferences = store.data.first()
        return preferences[addressKey]?.takeIf { it.isNotBlank() }
    }

    private suspend fun saveTarget(target: EntryTarget) {
        store.edit { preferences ->
            val proof = target.proof
            if (proof == null) preferences.remove(proofKey) else preferences[proofKey] = proof
            preferences[addressKey] = target.address
        }
    }
}

internal sealed interface EntryRoute {
    data class Web(val address: String) : EntryRoute
    data object Game : EntryRoute
    data object Retry : EntryRoute
}

package com.CraterMakerGames.CosmicAdventure.entry

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EntryStoreTest {
    @get:Rule val folder = TemporaryFolder()
    private val repository by lazy {
        EntryStore(PreferenceDataStoreFactory.create { folder.root.resolve("entry.preferences_pb") })
    }

    @Test fun savesDestinationAndSkipsLaterRequests() = runBlocking {
        val expected = EntryRoute.Web("https://example.org/page")
        assertEquals(expected, repository.resolve { "proof#https://example.org/page" })
        assertEquals(expected, repository.resolve { error("Request should not run again") })
    }

    @Test fun emptyResponseRequestsRetryAndOtherTextOpensApplication() = runBlocking {
        assertEquals(EntryRoute.Retry, repository.resolve { null })
        assertEquals(EntryRoute.Retry, repository.resolve { " " })
        assertEquals(EntryRoute.Game, repository.resolve { "native" })
        assertEquals(EntryRoute.Game, repository.resolve { "proof#" })
    }

    @Test fun preservesReferenceBehaviorForNonHttpDestinations() = runBlocking {
        assertEquals(EntryRoute.Web("file:///page"), repository.resolve { "proof#file:///page" })
    }
}

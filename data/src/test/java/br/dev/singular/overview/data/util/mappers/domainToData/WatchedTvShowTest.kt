package br.dev.singular.overview.data.util.mappers.domainToData

import br.dev.singular.overview.domain.model.WatchedTvShow
import org.junit.Assert.assertEquals
import org.junit.Test

class WatchedTvShowTest {

    @Test
    fun `WatchedTvShow toData should map all fields correctly`() {
        // arrange
        val domain = WatchedTvShow(
            showId = 1399L,
            updatedAt = "2026-10-31T22:08:00Z",
            watchedEpisodesBySeason = mapOf(1 to listOf(1, 2, 3))
        )

        // act
        val data = domain.toData()

        // assert
        assertEquals(domain.showId, data.showId)
        assertEquals(domain.updatedAt, data.updatedAt)
        assertEquals(domain.watchedEpisodesBySeason, data.watchedEpisodesBySeason)
    }
}

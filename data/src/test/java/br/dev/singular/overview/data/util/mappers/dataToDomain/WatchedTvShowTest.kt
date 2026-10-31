package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.WatchedTvShowData
import org.junit.Assert.assertEquals
import org.junit.Test

class WatchedTvShowTest {

    @Test
    fun `WatchedTvShowData toDomain should map all fields correctly`() {
        // arrange
        val data = WatchedTvShowData(
            showId = 1399L,
            updatedAt = "2026-10-31T22:08:00Z",
            watchedEpisodesBySeason = mapOf(1 to listOf(1, 2, 3))
        )

        // act
        val domain = data.toDomain()

        // assert
        assertEquals(data.showId, domain.showId)
        assertEquals(data.updatedAt, domain.updatedAt)
        assertEquals(data.watchedEpisodesBySeason, domain.watchedEpisodesBySeason)
    }
}

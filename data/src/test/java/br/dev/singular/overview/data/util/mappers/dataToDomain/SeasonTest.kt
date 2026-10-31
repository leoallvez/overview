package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.EpisodeDataModel
import br.dev.singular.overview.data.model.SeasonDataModel
import org.junit.Assert.assertEquals
import org.junit.Test

class SeasonTest {

    @Test
    fun `SeasonDataModel toDomain should map all fields correctly`() {
        // arrange
        val episode = EpisodeDataModel(
            id = 1205142L,
            name = "Episódio 1",
            episodeNumber = 1,
            runtime = 27,
            stillPath = "/vlFDprUHK2yNBDsbIXsFNP8ludv.jpg",
        )
        val dataModel = SeasonDataModel(
            id = 78415L,
            name = "Temporada 1",
            seasonNumber = 1,
            episodes = listOf(episode),
        )

        // act
        val domainModel = dataModel.toDomain(
            tvShowTitle = "Fleabag",
            numberOfSeasons = 2,
        )

        // assert
        assertEquals(dataModel.id, domainModel.id)
        assertEquals("Fleabag", domainModel.tvShowTitle)
        assertEquals(2, domainModel.numberOfSeasons)
        assertEquals(dataModel.name, domainModel.name)
        assertEquals(dataModel.seasonNumber, domainModel.seasonNumber)
        assertEquals(1, domainModel.episodes.size)
        assertEquals(episode.toDomain(), domainModel.episodes[0])
    }
}

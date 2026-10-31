package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.EpisodeDataModel
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeTest {

    @Test
    fun `EpisodeDataModel toDomain should map all fields correctly`() {
        // arrange
        val dataModel = EpisodeDataModel(
            id = 1205142L,
            name = "Episódio 1",
            episodeNumber = 1,
            runtime = 27,
            stillPath = "/vlFDprUHK2yNBDsbIXsFNP8ludv.jpg",
        )

        // act
        val domainModel = dataModel.toDomain()

        // assert
        assertEquals(dataModel.id, domainModel.id)
        assertEquals(dataModel.name, domainModel.name)
        assertEquals(dataModel.episodeNumber, domainModel.episodeNumber)
        assertEquals(dataModel.runtime, domainModel.runtime)
        assertEquals(dataModel.stillPath, domainModel.stillPath)
    }

    @Test
    fun `List of EpisodeDataModel toDomain should map all items correctly`() {
        // arrange
        val dataModels = listOf(
            EpisodeDataModel(
                id = 1205142L,
                name = "Episódio 1",
                episodeNumber = 1,
                runtime = 27,
                stillPath = "/still1.jpg",
            ),
            EpisodeDataModel(
                id = 1208904L,
                name = "Episódio 2",
                episodeNumber = 2,
                runtime = 26,
                stillPath = "/still2.jpg",
            ),
        )

        // act
        val domainModels = dataModels.toDomain()

        // assert
        assertEquals(2, domainModels.size)
        assertEquals(dataModels[0].toDomain(), domainModels[0])
        assertEquals(dataModels[1].toDomain(), domainModels[1])
    }
}

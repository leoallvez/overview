package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.CreditsDataModel
import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.data.model.PersonDataModel
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeDetailsDataToDomainMapperTest {

    @Test
    fun `toDomain maps EpisodeDetailsDataModel to EpisodeDetails`() {
        // arrange
        val dataModel = EpisodeDetailsDataModel(
            id = 1,
            name = "name",
            overview = "overview",
            airDate = "2023-01-01",
            runtime = 45,
            stillPath = "/still.jpg",
            voteAverage = 8.5,
            voteCount = 100,
            seasonNumber = 1,
            episodeNumber = 1,
            credits = CreditsDataModel(
                guests = listOf(PersonDataModel(id = 1, name = "guest")),
                crew = listOf(PersonDataModel(id = 2, name = "crew"))
            ),
        )
        val tvShowTitle = "tvShowTitle"
        val seasonNumber = 1
        val episodeNumber = 1

        // act
        val result = dataModel.toDomain(tvShowTitle)

        // assert
        assertEquals(dataModel.id, result.id)
        assertEquals(dataModel.name, result.episodeName)
        assertEquals(tvShowTitle, result.tvShowTitle)
        assertEquals(dataModel.overview, result.overview)
        assertEquals(dataModel.airDate, result.airDate)
        assertEquals(dataModel.runtime, result.runtime)
        assertEquals(dataModel.stillPath, result.stillPath)
        assertEquals(dataModel.voteAverage, result.voteAverage, 0.0)
        assertEquals(dataModel.credits.guests.first().name, result.credits.guests.first().name)
        assertEquals(dataModel.credits.crew.first().name, result.credits.crew.first().name)
        assertEquals(dataModel.credits.cast.isEmpty(), result.credits.cast.isEmpty())
        assertEquals(seasonNumber, result.seasonNumber)
        assertEquals(episodeNumber, result.episodeNumber)
    }
}

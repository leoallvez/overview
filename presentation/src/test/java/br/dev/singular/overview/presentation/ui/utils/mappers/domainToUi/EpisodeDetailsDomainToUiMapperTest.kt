package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.Person
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeDetailsDomainToUiMapperTest {

    @Test
    fun `toUi maps EpisodeDetails to EpisodeDetailsUiModel`() {
        // arrange
        val domainModel = EpisodeDetails(
            id = 1,
            name = "name",
            tvShowTitle = "tvShowTitle",
            overview = "overview",
            airDate = "2023-01-01",
            runtime = 45,
            stillPath = "/still.jpg",
            voteAverage = 8.5,
            voteCount = 100,
            guestStars = listOf(Person(id = 1, name = "guest", order = 1, job = "", character = "", profilePath = "")),
            crew = listOf(Person(id = 2, name = "crew", order = 2, job = "", character = "", profilePath = "")),
            seasonNumber = 1,
            episodeNumber = 1
        )
        val isWatched = true
        val hasPrevious = false
        val hasNext = true

        // act
        val result = domainModel.toUi(isWatched, hasPrevious, hasNext)

        // assert
        assertEquals(domainModel.name, result.title)
        assertEquals("tvShowTitle · S1 · E1", result.subtitle)
        assertEquals(domainModel.overview, result.overview)
        assertEquals(domainModel.airDate, result.airDate)
        assertEquals("45min", result.duration)
        assertEquals(domainModel.stillPath, result.stillPath)
        assertEquals("8.5", result.voteAverage)
        assertEquals("(100)", result.voteCount)
        assertEquals(isWatched, result.isWatched)
        assertEquals(hasPrevious, result.hasPrevious)
        assertEquals(hasNext, result.hasNext)
        org.junit.Assert.assertNull(result.previewDrawableRes)
        assertEquals(domainModel.guestStars.first().name, result.guestStars.first().name)
        assertEquals(domainModel.crew.first().name, result.crew.first().name)
    }

    @Test
    fun `toUi handles zero runtime by returning empty duration`() {
        // arrange
        val domainModel = EpisodeDetails(
            id = 1,
            name = "name",
            tvShowTitle = "tvShowTitle",
            overview = "overview",
            airDate = "2023-01-01",
            runtime = 0,
            stillPath = "/still.jpg",
            voteAverage = 8.5,
            voteCount = 100,
            guestStars = emptyList(),
            crew = emptyList(),
            seasonNumber = 1,
            episodeNumber = 1
        )

        // act
        val result = domainModel.toUi(isWatched = false, hasPrevious = false, hasNext = false)

        // assert
        assertEquals("", result.duration)
    }
}

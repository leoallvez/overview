package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.presentation.createEpisodeDetailsMock
import br.dev.singular.overview.presentation.ui.utils.DateHelper
import br.dev.singular.overview.presentation.ui.utils.mappers.buildImageFullURL
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeDetailsDomainToUiMapperTest {

    @Test
    fun `toUi maps EpisodeDetails to EpisodeDetailsUiModel`() {
        // arrange
        val domainModel = createEpisodeDetailsMock().copy(voteAverage = 7.727)
        val isWatched = true

        // act
        val result = domainModel.toUi(isWatched)

        // assert
        assertEquals(domainModel.episodeName, result.title)
        assertEquals("S1 · E1", result.subtitle)
        assertEquals(domainModel.overview, result.overview)
        assertEquals(DateHelper(domainModel.airDate).formattedDate(), result.airDate)
        assertEquals("45min", result.duration)
        assertEquals(buildImageFullURL(domainModel.stillPath), result.stillPath)
        assertEquals("7.7", result.voteAverage)
        assertEquals("(100)", result.voteCount)
        assertEquals(isWatched, result.isWatched)
        org.junit.Assert.assertNull(result.previewDrawableRes)
        assertEquals(domainModel.credits.guests.first().name, result.credits.guests.first().name)
        assertEquals(domainModel.credits.crew.first().name, result.credits.crew.first().name)
    }

    @Test
    fun `toUi handles zero runtime by returning empty duration`() {
        // arrange
        val domainModel = createEpisodeDetailsMock()
            .copy(runtime = 0)

        // act
        val result = domainModel.toUi(isWatched = false)

        // assert
        assertEquals("", result.duration)
    }
}

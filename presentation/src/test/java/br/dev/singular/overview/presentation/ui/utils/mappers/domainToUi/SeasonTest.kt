package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.presentation.createSeasonMock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeasonTest {

    @Test
    fun `Season toUi should map all fields correctly`() {
        // arrange
        val domain = createSeasonMock(seasonNumber = 2)

        // act
        val ui = domain.toUi()

        // assert
        assertEquals(domain.tvShowTitle, ui.tvShowTitle)
        assertEquals(domain.numberOfSeasons, ui.numberOfSeasons)
        assertEquals(domain.seasonNumber, ui.selectedSeason)
        assertEquals(domain.episodes.toUi(), ui.episodes)
        assertTrue(ui.watchedEpisodes.isEmpty())
        assertEquals(0f, ui.progressPercentage)
        assertFalse(ui.isEpisodesLoading)
    }
}

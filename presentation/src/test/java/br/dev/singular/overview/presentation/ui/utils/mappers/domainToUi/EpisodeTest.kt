package br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi

import br.dev.singular.overview.presentation.BuildConfig
import br.dev.singular.overview.presentation.createEpisodeMock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpisodeTest {

    @Test
    fun `Episode toUi should map all fields correctly`() {
        // arrange
        val domain = createEpisodeMock(episodeNumber = 1, runtime = 27)

        // act
        val ui = domain.toUi()

        // assert
        assertEquals(domain.name, ui.title)
        assertEquals("27min", ui.duration)
        assertEquals("${BuildConfig.POSTER_URL}${domain.stillPath}", ui.imageURL)
        assertEquals(domain.episodeNumber, ui.number)
        assertNull(ui.previewDrawableRes)
    }

    @Test
    fun `Episode toUi should map zero runtime to empty duration`() {
        // arrange
        val domain = createEpisodeMock(episodeNumber = 2, runtime = 0)

        // act
        val ui = domain.toUi()

        // assert
        assertEquals("", ui.duration)
    }

    @Test
    fun `List of Episode toUi should map all items correctly`() {
        // arrange
        val domains = listOf(
            createEpisodeMock(episodeNumber = 1, runtime = 27),
            createEpisodeMock(episodeNumber = 2, runtime = 65),
        )

        // act
        val uiModels = domains.toUi()

        // assert
        assertEquals(2, uiModels.size)
        assertEquals(domains[0].toUi(), uiModels[0])
        assertEquals("1h 5min", uiModels[1].duration)
    }
}

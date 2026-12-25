package br.dev.singular.overview.presentation.ui.utils.mappers.uiToDomain

import br.dev.singular.overview.presentation.model.EpisodeDetailsInputUiModel
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeDetailsUiToDomainMapperTest {

    @Test
    fun `toDomain maps EpisodeDetailsInputUiModel to EpisodeDetailsInput correctly`() {
        // arrange
        val uiModel = EpisodeDetailsInputUiModel(
            tvShowId = 100L,
            tvShowTitle = "Game of Thrones",
            seasonNumber = 1,
            episodeNumber = 5
        )

        // act
        val domainModel = uiModel.toDomain()

        // assert
        assertEquals(100L, domainModel.tvShowId)
        assertEquals("Game of Thrones", domainModel.tvShowTitle)
        assertEquals(1, domainModel.seasonNumber)
        assertEquals(5, domainModel.episodeNumber)
    }
}

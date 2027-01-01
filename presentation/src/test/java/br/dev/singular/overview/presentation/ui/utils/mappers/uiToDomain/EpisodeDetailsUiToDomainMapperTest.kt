package br.dev.singular.overview.presentation.ui.utils.mappers.uiToDomain

import br.dev.singular.overview.presentation.model.EpisodeInputUiModel
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeDetailsUiToDomainMapperTest {

    @Test
    fun `toDomain maps EpisodeDetailsInputUiModel to EpisodeDetailsInput correctly`() {
        // arrange
        val uiModel = EpisodeInputUiModel(
            tvShowId = 100L,
            seasonNumber = 1,
            episodeNumber = 5
        )

        // act
        val domainModel = uiModel.toDomain()

        // assert
        assertEquals(100L, domainModel.tvShowId)
        assertEquals(1, domainModel.seasonNumber)
        assertEquals(5, domainModel.episodeNumber)
    }
}

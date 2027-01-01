package br.dev.singular.overview.data.util.mappers.domainToData

import br.dev.singular.overview.domain.model.EpisodeInput
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeInputDomainToDataMapperTest {

    @Test
    fun `toData maps EpisodeInput to EpisodeInputDataModel correctly`() {
        // arrange
        val domainInput = EpisodeInput(
            tvShowId = 100L,
            seasonNumber = 1,
            episodeNumber = 5
        )

        // act
        val dataModel = domainInput.toData()

        // assert
        assertEquals(domainInput.tvShowId, dataModel.tvShowId)
        assertEquals(domainInput.seasonNumber, dataModel.seasonNumber)
        assertEquals(domainInput.episodeNumber, dataModel.episodeNumber)
    }
}

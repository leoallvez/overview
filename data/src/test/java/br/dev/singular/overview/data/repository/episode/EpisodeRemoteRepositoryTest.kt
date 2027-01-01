package br.dev.singular.overview.data.repository.episode

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.data.model.TvShowDetailsDataModel
import br.dev.singular.overview.data.network.source.DataResult
import br.dev.singular.overview.data.network.source.IEpisodeRemoteDataSource
import br.dev.singular.overview.data.network.source.IMediaRemoteDataSource
import br.dev.singular.overview.data.util.mappers.domainToData.toData
import br.dev.singular.overview.domain.model.EpisodeInput
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpisodeRemoteRepositoryTest {

    private val episodeDataSource: IEpisodeRemoteDataSource = mockk()
    private val mediaDataSource: IMediaRemoteDataSource = mockk()
    private val sut = EpisodeRemoteRepository(episodeDataSource, mediaDataSource)

    @Test
    fun `getByParam returns EpisodeDetails when remote source returns Success`() = runTest {
        // arrange
        val param = EpisodeInput(
            tvShowId = 1L,
            seasonNumber = 1,
            episodeNumber = 1
        )
        val tvShowDataModel = TvShowDetailsDataModel(
            id = 1,
            name = "tvShowTitle"
        )
        val episodeDataModel = EpisodeDetailsDataModel(
            id = 1,
            name = "name"
        )
        coEvery {
            mediaDataSource.getTvShowById(param.tvShowId)
        } returns DataResult.Success(tvShowDataModel)
        coEvery {
            episodeDataSource.getEpisodeDetails(param.toData())
        } returns DataResult.Success(episodeDataModel)

        // act
        val result = sut.getByParam(param)

        // assert
        assertEquals(episodeDataModel.id, result?.id)
        assertEquals(tvShowDataModel.betterName, result?.tvShowTitle)
    }

    @Test
    fun `getByParam returns null when remote source returns Error`() = runTest {
        // arrange
        val param = EpisodeInput(
            tvShowId = 1L,
            seasonNumber = 1,
            episodeNumber = 1
        )
        coEvery {
            mediaDataSource.getTvShowById(param.tvShowId)
        } returns DataResult.Error()
        coEvery {
            episodeDataSource.getEpisodeDetails(param.toData())
        } returns DataResult.Error()

        // act
        val result = sut.getByParam(param)

        // assert
        assertNull(result)
    }
}

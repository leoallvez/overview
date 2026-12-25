package br.dev.singular.overview.data.repository.episode

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.data.network.source.DataResult
import br.dev.singular.overview.data.network.source.IEpisodeRemoteDataSource
import br.dev.singular.overview.domain.model.EpisodeDetailsInput
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpisodeRemoteRepositoryTest {

    private val remoteDataSource: IEpisodeRemoteDataSource = mockk()
    private val repository = EpisodeRemoteRepository(remoteDataSource)

    @Test
    fun `getByParam returns EpisodeDetails when remote source returns Success`() = runTest {
        // arrange
        val param = EpisodeDetailsInput(
            tvShowId = 1L,
            tvShowTitle = "tvShowTitle",
            seasonNumber = 1,
            episodeNumber = 1
        )
        val dataModel = EpisodeDetailsDataModel(
            id = 1,
            name = "name"
        )
        coEvery {
            remoteDataSource.getEpisodeDetails(
                param.tvShowId,
                param.seasonNumber,
                param.episodeNumber
            )
        } returns DataResult.Success(dataModel)

        // act
        val result = repository.getByParam(param)

        // assert
        assertEquals(dataModel.id, result?.id)
        assertEquals(param.tvShowTitle, result?.tvShowTitle)
    }

    @Test
    fun `getByParam returns null when remote source returns Error`() = runTest {
        // arrange
        val param = EpisodeDetailsInput(
            tvShowId = 1L,
            tvShowTitle = "tvShowTitle",
            seasonNumber = 1,
            episodeNumber = 1
        )
        coEvery {
            remoteDataSource.getEpisodeDetails(
                param.tvShowId,
                param.seasonNumber,
                param.episodeNumber
            )
        } returns DataResult.Error()

        // act
        val result = repository.getByParam(param)

        // assert
        assertNull(result)
    }
}

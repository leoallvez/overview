package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.data.model.EpisodeInputDataModel
import br.dev.singular.overview.data.network.TmdbApiService
import com.haroldadmin.cnradapter.NetworkResponse
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.Headers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class EpisodeRemoteDataSourceTest {

    private val api: TmdbApiService = mockk()
    private val sut = EpisodeRemoteDataSource(api)
    private lateinit var input: EpisodeInputDataModel

    @Before
    fun setup() {
        input = EpisodeInputDataModel(tvShowId = 1L, seasonNumber = 1, episodeNumber = 1)
    }

    @Test
    fun `getEpisodeDetails returns Success when API call is successful`() = runTest {
        // arrange
        val dataModel = mockk<EpisodeDetailsDataModel>()
        coEvery {
            api.getEpisodeDetails(input.tvShowId, input.seasonNumber, input.episodeNumber)
        } returns NetworkResponse.Success(dataModel, response = mockk())

        // act
        val result = sut.getEpisodeDetails(input)

        // assert
        assertTrue(result is DataResult.Success)
        assertEquals(dataModel, (result as DataResult.Success).data)
    }

    @Test
    fun `getEpisodeDetails returns Error when API call throws ServerError`() = runTest {
        // arrange
        val response = mockk<Response<*>> {
            every { code() } returns 500
            every { headers() } returns Headers.Builder().build()
        }
        coEvery {
            api.getEpisodeDetails(input.tvShowId, input.seasonNumber, input.episodeNumber)
        } returns NetworkResponse.ServerError(body = mockk(), response = response)

        // act
        val result = sut.getEpisodeDetails(input)

        // assert
        assertTrue(result is DataResult.Error)
    }

    @Test
    fun `getEpisodeDetails returns Error when API call throws NetworkError`() = runTest {
        // arrange
        coEvery {
            api.getEpisodeDetails(input.tvShowId, input.seasonNumber, input.episodeNumber)
        } returns NetworkResponse.NetworkError(error = IOException())

        // act
        val result = sut.getEpisodeDetails(input)

        // assert
        assertTrue(result is DataResult.Error)
    }

    @Test
    fun `getEpisodeDetails returns Error when API call throws UnknownError`() = runTest {
        // arrange
        coEvery {
            api.getEpisodeDetails(input.tvShowId, input.seasonNumber, input.episodeNumber)
        } returns NetworkResponse.UnknownError(error = Throwable(), response = null)

        // act
        val result = sut.getEpisodeDetails(input)

        // assert
        assertTrue(result is DataResult.Error)
    }
}

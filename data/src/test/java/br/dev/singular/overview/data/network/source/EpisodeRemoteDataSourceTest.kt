package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.model.EpisodeDetailsDataModel
import br.dev.singular.overview.data.network.TmdbApiService
import com.haroldadmin.cnradapter.NetworkResponse
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import okhttp3.Headers
import java.io.IOException

class EpisodeRemoteDataSourceTest {

    private val api: TmdbApiService = mockk()
    private val dataSource = EpisodeRemoteDataSource(api)

    @Test
    fun `getEpisodeDetails returns Success when API call is successful`() = runTest {
        // arrange
        val tvId = 1L
        val seasonNumber = 1
        val episodeNumber = 1
        val dataModel = mockk<EpisodeDetailsDataModel>()
        coEvery {
            api.getEpisodeDetails(tvId, seasonNumber, episodeNumber)
        } returns NetworkResponse.Success(dataModel, response = mockk())

        // act
        val result = dataSource.getEpisodeDetails(tvId, seasonNumber, episodeNumber)

        // assert
        assertTrue(result is DataResult.Success)
        assertEquals(dataModel, (result as DataResult.Success).data)
    }

    @Test
    fun `getEpisodeDetails returns Error when API call throws ServerError`() = runTest {
        // arrange
        val tvId = 1L
        val seasonNumber = 1
        val episodeNumber = 1
        val response = mockk<Response<*>> {
            every { code() } returns 500
            every { headers() } returns Headers.Builder().build()
        }
        coEvery {
            api.getEpisodeDetails(tvId, seasonNumber, episodeNumber)
        } returns NetworkResponse.ServerError(body = mockk(), response = response)

        // act
        val result = dataSource.getEpisodeDetails(tvId, seasonNumber, episodeNumber)

        // assert
        assertTrue(result is DataResult.Error)
    }

    @Test
    fun `getEpisodeDetails returns Error when API call throws NetworkError`() = runTest {
        // arrange
        val tvId = 1L
        val seasonNumber = 1
        val episodeNumber = 1
        coEvery {
            api.getEpisodeDetails(tvId, seasonNumber, episodeNumber)
        } returns NetworkResponse.NetworkError(error = IOException())

        // act
        val result = dataSource.getEpisodeDetails(tvId, seasonNumber, episodeNumber)

        // assert
        assertTrue(result is DataResult.Error)
    }

    @Test
    fun `getEpisodeDetails returns Error when API call throws UnknownError`() = runTest {
        // arrange
        val tvId = 1L
        val seasonNumber = 1
        val episodeNumber = 1
        coEvery {
            api.getEpisodeDetails(tvId, seasonNumber, episodeNumber)
        } returns NetworkResponse.UnknownError(error = Throwable(), response = null)

        // act
        val result = dataSource.getEpisodeDetails(tvId, seasonNumber, episodeNumber)

        // assert
        assertTrue(result is DataResult.Error)
    }
}

package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.network.TmdbApiService
import br.dev.singular.overview.data.util.fakeSeasonDataModel
import com.haroldadmin.cnradapter.NetworkResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeasonRemoteDataSourceTest {

    private val api: TmdbApiService = mockk()
    private val sut = SeasonRemoteDataSource(api)

    @Test
    fun `getSeason should return Success when API returns success`() = runTest {
        // arrange
        val season = fakeSeasonDataModel
        coEvery { api.getTvShowSeason(tvId = 67070L, seasonNumber = 1) } returns
                NetworkResponse.Success(season, mockk())

        // act
        val result = sut.getSeason(tvShowId = 67070L, seasonNumber = 1)

        // assert
        coVerify(exactly = 1) { api.getTvShowSeason(tvId = 67070L, seasonNumber = 1) }
        assertTrue(result is DataResult.Success)
        assertEquals(season, (result as DataResult.Success).data)
    }

    @Test
    fun `getSeason should return Error when API returns error`() = runTest {
        // arrange
        coEvery { api.getTvShowSeason(tvId = 67070L, seasonNumber = 1) } returns
                NetworkResponse.UnknownError(Exception(), null)

        // act
        val result = sut.getSeason(tvShowId = 67070L, seasonNumber = 1)

        // assert
        coVerify(exactly = 1) { api.getTvShowSeason(tvId = 67070L, seasonNumber = 1) }
        assertTrue(result is DataResult.Error)
    }
}

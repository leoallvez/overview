package br.dev.singular.overview.data.repository.season

import br.dev.singular.overview.data.model.SeasonDataModel
import br.dev.singular.overview.data.model.TvShowDetailsDataModel
import br.dev.singular.overview.data.network.source.DataResult
import br.dev.singular.overview.data.network.source.IMediaRemoteDataSource
import br.dev.singular.overview.data.network.source.ISeasonRemoteDataSource
import br.dev.singular.overview.data.util.fakeSeasonDataModel
import br.dev.singular.overview.data.util.fakeTvShowDetailsDataModel
import br.dev.singular.overview.data.util.mappers.dataToDomain.toDomain
import br.dev.singular.overview.domain.model.SeasonInput
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SeasonRemoteRepositoryTest {

    @MockK(relaxed = true)
    private lateinit var seasonDataSource: ISeasonRemoteDataSource

    @MockK(relaxed = true)
    private lateinit var mediaDataSource: IMediaRemoteDataSource

    private lateinit var sut: SeasonRemoteRepository

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        sut = SeasonRemoteRepository(seasonDataSource, mediaDataSource)
    }

    @Test
    fun `getByParam should return Season domain object when both data sources succeed`() = runTest {
        // arrange
        val input = SeasonInput(tvShowId = 67070L, seasonNumber = 1)
        coEvery { mediaDataSource.getTvShowById(67070L) } returns
                DataResult.Success(fakeTvShowDetailsDataModel)
        coEvery { seasonDataSource.getSeason(67070L, 1) } returns
                DataResult.Success(fakeSeasonDataModel)

        // act
        val result = sut.getByParam(input)

        // assert
        coVerify(exactly = 1) { mediaDataSource.getTvShowById(67070L) }
        coVerify(exactly = 1) { seasonDataSource.getSeason(67070L, 1) }
        assertEquals(
            fakeSeasonDataModel.toDomain(
                tvShowTitle = fakeTvShowDetailsDataModel.betterName,
                numberOfSeasons = fakeTvShowDetailsDataModel.numberOfSeasons,
            ),
            result,
        )
    }

    @Test
    fun `getByParam should return null when season data source returns error`() = runTest {
        // arrange
        val input = SeasonInput(tvShowId = 67070L, seasonNumber = 1)
        coEvery { mediaDataSource.getTvShowById(67070L) } returns
                DataResult.Success(fakeTvShowDetailsDataModel)
        coEvery { seasonDataSource.getSeason(67070L, 1) } returns
                DataResult.Error<SeasonDataModel>()

        // act
        val result = sut.getByParam(input)

        // assert
        coVerify(exactly = 1) { mediaDataSource.getTvShowById(67070L) }
        coVerify(exactly = 1) { seasonDataSource.getSeason(67070L, 1) }
        assertNull(result)
    }

    @Test
    fun `getByParam should return null when media data source returns error`() = runTest {
        // arrange
        val input = SeasonInput(tvShowId = 67070L, seasonNumber = 1)
        coEvery { mediaDataSource.getTvShowById(67070L) } returns
                DataResult.Error<TvShowDetailsDataModel>()
        coEvery { seasonDataSource.getSeason(67070L, 1) } returns
                DataResult.Success(fakeSeasonDataModel)

        // act
        val result = sut.getByParam(input)

        // assert
        coVerify(exactly = 1) { mediaDataSource.getTvShowById(67070L) }
        coVerify(exactly = 1) { seasonDataSource.getSeason(67070L, 1) }
        assertNull(result)
    }
}

package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.Season
import br.dev.singular.overview.domain.model.SeasonInput
import br.dev.singular.overview.domain.repository.GetByParam
import br.dev.singular.overview.domain.usecase.FailType
import br.dev.singular.overview.domain.usecase.UseCaseState
import br.dev.singular.overview.domain.usecase.createSeasonMock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetSeasonUseCaseTest {

    private lateinit var sut: IGetSeasonUseCase
    private lateinit var getter: GetByParam<Season?, SeasonInput>

    @Before
    fun setup() {
        getter = mockk()
        sut = GetSeasonUseCase(getter)
    }

    @Test
    fun `invoke should return success with season`() = runTest {
        // arrange
        val season = createSeasonMock()
        val input = SeasonInput(tvShowId = 67070L, seasonNumber = 1)
        coEvery { getter.getByParam(input) } returns season

        // act
        val result = sut.invoke(tvShowId = 67070L, seasonNumber = 1)

        // assert
        coVerify(exactly = 1) { getter.getByParam(input) }
        assertEquals(UseCaseState.Success(season), result)
    }

    @Test
    fun `invoke should return success with null`() = runTest {
        // arrange
        val input = SeasonInput(tvShowId = 67070L, seasonNumber = 1)
        coEvery { getter.getByParam(input) } returns null

        // act
        val result = sut.invoke(tvShowId = 67070L, seasonNumber = 1)

        // assert
        coVerify(exactly = 1) { getter.getByParam(input) }
        assertEquals(UseCaseState.Success(null), result)
    }

    @Test
    fun `invoke should return Failure when getter throws exception`() = runTest {
        // arrange
        val expectedException = RuntimeException("Getter failed")
        coEvery { getter.getByParam(any()) } throws expectedException

        // act
        val result = sut.invoke(tvShowId = 67070L, seasonNumber = 1)

        // assert
        assertTrue(result is UseCaseState.Failure)
        val failure = result as UseCaseState.Failure
        assertEquals(expectedException, (failure.type as FailType.Exception).throwable)
    }
}

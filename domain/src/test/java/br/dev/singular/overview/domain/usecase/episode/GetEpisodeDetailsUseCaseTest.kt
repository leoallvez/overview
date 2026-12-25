package br.dev.singular.overview.domain.usecase.episode

import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.EpisodeDetailsInput
import br.dev.singular.overview.domain.repository.GetByParam
import br.dev.singular.overview.domain.usecase.FailType
import br.dev.singular.overview.domain.usecase.UseCaseState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetEpisodeDetailsUseCaseTest {

    private val getter: GetByParam<EpisodeDetails?, EpisodeDetailsInput> = mockk()
    private val useCase = GetEpisodeDetailsUseCase(getter)

    @Test
    fun `invoke returns Success with EpisodeDetails`() = runTest {
        // arrange
        val input = EpisodeDetailsInput(1L, "Title", 1, 1)
        val episodeDetails = mockk<EpisodeDetails>()
        coEvery { getter.getByParam(input) } returns episodeDetails

        // act
        val result = useCase(input)

        // assert
        assertTrue(result is UseCaseState.Success)
        assertEquals(episodeDetails, (result as UseCaseState.Success).data)
    }

    @Test
    fun `invoke returns Failure when exception is thrown`() = runTest {
        // arrange
        val input = EpisodeDetailsInput(1L, "Title", 1, 1)
        val exception = Exception("Network error")
        coEvery { getter.getByParam(input) } throws exception

        // act
        val result = useCase(input)

        // assert
        assertTrue(result is UseCaseState.Failure)
        val failure = result as UseCaseState.Failure
        assertTrue(failure.type is FailType.Exception)
        assertEquals(exception, (failure.type as FailType.Exception).throwable)
    }
}

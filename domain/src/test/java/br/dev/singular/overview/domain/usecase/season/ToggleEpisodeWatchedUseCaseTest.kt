package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.EpisodeInput
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.repository.ObserveByParam
import br.dev.singular.overview.domain.repository.Update
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ToggleEpisodeWatchedUseCaseTest {
    private val observer: ObserveByParam<WatchedTvShow?, Long> = mockk(relaxed = true)
    private val updater: Update<WatchedTvShow> = mockk(relaxed = true)
    private lateinit var sut: IToggleEpisodeWatchedUseCase

    @Before
    fun setUp() {
        sut = ToggleEpisodeWatchedUseCase(observer = observer, updater = updater)
    }

    @Test
    fun `when no cache exists, it should create new WatchedTvShow and add episode`() = runTest {
        // arrange
        every { observer.observeByParam(1) } returns flowOf(null)
        val captured = slot<WatchedTvShow>()

        // act
        sut.invoke(EpisodeInput(1, 1, 1))

        // assert
        coVerify { updater.update(capture(captured)) }
        assertEquals(1, captured.captured.showId)
        assertEquals(listOf(1), captured.captured.watchedEpisodesBySeason[1])
    }

    @Test
    fun `when episode is already watched, it should remove it`() = runTest {
        // arrange
        val current = WatchedTvShow(
            showId = 1,
            updatedAt = System.currentTimeMillis().toString(),
            watchedEpisodesBySeason = mapOf(1 to listOf(1, 2))
        )
        every { observer.observeByParam(1) } returns flowOf(current)
        val captured = slot<WatchedTvShow>()

        // act
        sut.invoke(EpisodeInput(1, 1, 2))

        // assert
        coVerify { updater.update(capture(captured)) }
        assertEquals(listOf(1), captured.captured.watchedEpisodesBySeason[1])
    }
}


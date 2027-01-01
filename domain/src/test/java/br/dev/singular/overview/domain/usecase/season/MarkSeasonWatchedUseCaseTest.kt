package br.dev.singular.overview.domain.usecase.season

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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MarkSeasonWatchedUseCaseTest {
    private val observer: ObserveByParam<WatchedTvShow?, Long> = mockk(relaxed = true)
    private val updater: Update<WatchedTvShow> = mockk(relaxed = true)
    private lateinit var sut: IMarkSeasonWatchedUseCase

    @Before
    fun setUp() {
        sut = MarkSeasonWatchedUseCase(observer = observer, updater = updater)
    }

    @Test
    fun `when season is partially watched, it should mark all episodes as watched`() = runTest {
        // arrange
        val current = WatchedTvShow(
            showId = 1,
            updatedAt = System.currentTimeMillis().toString(),
            watchedEpisodesBySeason = mapOf(1 to listOf(1, 2))
        )
        every { observer.observeByParam(1) } returns flowOf(current)
        val captured = slot<WatchedTvShow>()

        // act
        sut.invoke(1, 1, listOf(1, 2, 3, 4))

        // assert
        coVerify { updater.update(capture(captured)) }
        assertEquals(listOf(1, 2, 3, 4), captured.captured.watchedEpisodesBySeason[1])
    }

    @Test
    fun `when all season episodes are already watched, it should unmark all episodes for that season`() =
        runTest {
            // arrange
            val current = WatchedTvShow(
                showId = 1,
                updatedAt = System.currentTimeMillis().toString(),
                watchedEpisodesBySeason = mapOf(1 to listOf(1, 2, 3, 4))
            )
            every { observer.observeByParam(1) } returns flowOf(current)
            val captured = slot<WatchedTvShow>()

            // act
            sut.invoke(1, 1, listOf(1, 2, 3, 4))

            // assert
            coVerify { updater.update(capture(captured)) }
            assertTrue(captured.captured.watchedEpisodesBySeason[1]?.isEmpty() == true)
        }
}

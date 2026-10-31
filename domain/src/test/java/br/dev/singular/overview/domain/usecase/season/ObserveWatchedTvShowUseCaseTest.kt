package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.repository.ObserveByParam
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ObserveWatchedTvShowUseCaseTest {

    private val observer: ObserveByParam<WatchedTvShow?, Long> = mockk()
    private lateinit var sut: IObserveWatchedTvShowUseCase

    @Before
    fun setUp() {
        sut = ObserveWatchedTvShowUseCase(observer)
    }

    @Test
    fun `invoke should return flow from observer`() = runTest {
        // arrange
        val showId = 1L
        val mockTvShow = WatchedTvShow(
            showId = showId,
            updatedAt = "2023-10-10",
            watchedEpisodesBySeason = mapOf(1 to listOf(1, 2))
        )
        every { observer.observeByParam(showId) } returns flowOf(mockTvShow)

        // act
        val result = sut(showId).toList()

        // assert
        assertEquals(listOf(mockTvShow), result)
        @Suppress("UnusedProperty")
        verify(exactly = 1) { observer.observeByParam(showId) }
    }

    @Test
    fun `invoke should return null when observer emits null`() = runTest {
        // arrange
        val showId = 2L
        every { observer.observeByParam(showId) } returns flowOf(null)

        // act
        val result = sut(showId).toList()

        // assert
        assertEquals(listOf(null), result)
        @Suppress("UnusedProperty")
        verify(exactly = 1) { observer.observeByParam(showId) }
    }
}

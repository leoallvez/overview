package br.dev.singular.overview.data.repository.media

import br.dev.singular.overview.data.model.WatchedTvShowData
import br.dev.singular.overview.data.network.source.IAuthRemoteDataSource
import br.dev.singular.overview.data.network.source.IWatchedTvShowRemoteDataSource
import br.dev.singular.overview.data.util.fakeUserDataModel
import br.dev.singular.overview.data.util.mappers.dataToDomain.toDomain
import br.dev.singular.overview.domain.model.WatchedTvShow
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.verify
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class WatchedTvShowRepositoryTest {

    @MockK(relaxed = true)
    private lateinit var authDataSource: IAuthRemoteDataSource

    @MockK(relaxed = true)
    private lateinit var remoteDataSource: IWatchedTvShowRemoteDataSource

    private lateinit var sut: WatchedTvShowRepository

    private val sampleData = WatchedTvShowData(
        showId = 67070L,
        updatedAt = "1734912000000",
        watchedEpisodesBySeason = mapOf(1 to listOf(1, 2))
    )

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        every { authDataSource.currentUser() } returns fakeUserDataModel
        sut = WatchedTvShowRepository(
            authDataSource = authDataSource,
            remoteDataSource = remoteDataSource
        )
    }

    @Test
    fun `update should save remotely when user is signed in`() = runTest {
        // arrange
        val domain = sampleData.toDomain()

        // act
        sut.update(domain)

        // assert
        verify(exactly = 1) { remoteDataSource.save("uid", sampleData) }
    }

    @Test
    fun `update should throw and persist nothing when there is no session`() {
        // arrange
        every { authDataSource.currentUser() } returns null

        // act & assert
        assertThrows(IllegalStateException::class.java) {
            runTest { sut.update(sampleData.toDomain()) }
        }
        verify(exactly = 0) { remoteDataSource.save(any(), any()) }
    }

    @Test
    fun `observeByParam should emit remote data mapped to domain when signed in`() = runTest {
        // arrange
        every { authDataSource.observe() } returns flowOf(fakeUserDataModel)
        every { remoteDataSource.observe("uid", 67070L) } returns flowOf(sampleData)

        // act
        val result = sut.observeByParam(67070L).toList()

        // assert
        assertEquals(listOf(sampleData.toDomain()), result)
    }

    @Test
    fun `observeByParam should emit null when remote emits null`() = runTest {
        // arrange
        every { authDataSource.observe() } returns flowOf(fakeUserDataModel)
        every { remoteDataSource.observe("uid", 67070L) } returns flowOf(null)

        // act
        val result = sut.observeByParam(67070L).toList()

        // assert
        assertEquals(listOf<WatchedTvShow?>(null), result)
    }

    @Test
    fun `observeByParam should emit null without observing remote when there is no session`() =
        runTest {
            // arrange
            every { authDataSource.observe() } returns flowOf(null)

            // act
            val result = sut.observeByParam(67070L).toList()

            // assert
            assertEquals(listOf<WatchedTvShow?>(null), result)
            verify(exactly = 0) { remoteDataSource.observe(any(), any()) }
        }

    @Test
    fun `observeByParam should follow session changes`() = runTest {
        // arrange
        every { authDataSource.observe() } returns flowOf(fakeUserDataModel, null)
        every { remoteDataSource.observe("uid", 67070L) } returns flowOf(sampleData)

        // act
        val result = sut.observeByParam(67070L).toList()

        // assert
        assertEquals(null, result.last())
    }

    @Test
    fun `observeByParam should not listen again when the same user is emitted twice`() = runTest {
        // arrange
        every { authDataSource.observe() } returns flowOf(fakeUserDataModel, fakeUserDataModel)
        every { remoteDataSource.observe("uid", 67070L) } returns flowOf(sampleData)

        // act
        sut.observeByParam(67070L).toList()

        // assert
        verify(exactly = 1) { remoteDataSource.observe("uid", 67070L) }
    }

    @Test
    fun `observeByParam should emit null when remote fails`() = runTest {
        // arrange
        every { authDataSource.observe() } returns flowOf(fakeUserDataModel)
        every { remoteDataSource.observe("uid", 67070L) } returns flow {
            throw IllegalStateException("permission denied")
        }

        // act
        val result = sut.observeByParam(67070L).toList()

        // assert
        assertEquals(listOf<WatchedTvShow?>(null), result)
    }
}

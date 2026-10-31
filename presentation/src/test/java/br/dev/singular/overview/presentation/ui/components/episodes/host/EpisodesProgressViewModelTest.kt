package br.dev.singular.overview.presentation.ui.components.episodes.host

import br.dev.singular.overview.domain.model.User
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.createUserMock
import br.dev.singular.overview.presentation.model.EpisodesProgressUiModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.amshove.kluent.shouldBeEqualTo
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodesProgressViewModelTest {

    private val sessionUseCase: IUserSessionUseCase = mockk()
    private val observeWatchedTvShowUseCase: IObserveWatchedTvShowUseCase = mockk()
    private val session = MutableStateFlow<User?>(createUserMock())
    private val watchedTvShow = MutableStateFlow<WatchedTvShow?>(null)
    private lateinit var sut: IEpisodesProgressViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        every { sessionUseCase.observe() } returns session
        every { observeWatchedTvShowUseCase(any()) } returns watchedTvShow
        sut = createSut()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState should start as NotStarted when the user is signed in`() = runTest {
        // arrange
        sut = createSut()

        // act
        sut.load(showId = 1L, totalEpisodes = 10)
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.NotStarted
    }

    @Test
    fun `uiState should start as SignedOut when the user is signed out`() = runTest {
        // arrange
        session.value = null

        // act
        sut = createSut()
        sut.load(showId = 1L, totalEpisodes = 10)
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.SignedOut
    }

    @Test
    fun `uiState should emit SignedOut when observing the session fails`() = runTest {
        // arrange
        every { sessionUseCase.observe() } returns flow { throw IllegalStateException() }

        // act
        sut = createSut()
        sut.load(showId = 1L, totalEpisodes = 10)
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.SignedOut
    }

    @Test
    fun `uiState should emit SignedOut when the user signs out`() = runTest {
        // act
        sut = createSut()
        sut.load(showId = 1L, totalEpisodes = 10)
        session.value = null
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.SignedOut
    }

    @Test
    fun `uiState should emit NotStarted when the user signs in`() = runTest {
        // arrange
        session.value = null
        sut = createSut()

        // act
        sut.load(showId = 1L, totalEpisodes = 10)
        session.value = createUserMock()
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.NotStarted
    }

    @Test
    fun `load should emit InProgress when user has partially watched the show`() = runTest {
        // arrange
        sut = createSut()
        watchedTvShow.value = WatchedTvShow(
            showId = 1L,
            updatedAt = "",
            watchedEpisodesBySeason = mapOf(
                1 to listOf(1, 2, 3, 4, 5),
                2 to listOf(1, 2, 3, 4, 5)
            )
        )

        // act
        sut.load(showId = 1L, totalEpisodes = 50)
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.InProgress(progress = 0.2f)
    }

    @Test
    fun `load should emit Completed when user has watched all episodes`() = runTest {
        // arrange
        sut = createSut()
        watchedTvShow.value = WatchedTvShow(
            showId = 1L,
            updatedAt = "",
            watchedEpisodesBySeason = mapOf(
                1 to (1..10).toList()
            )
        )

        // act
        sut.load(showId = 1L, totalEpisodes = 10)
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.Completed
    }

    @Test
    fun `load should emit NotStarted when watched list is empty`() = runTest {
        // arrange
        sut = createSut()
        watchedTvShow.value = WatchedTvShow(
            showId = 1L,
            updatedAt = "",
            watchedEpisodesBySeason = emptyMap()
        )

        // act
        sut.load(showId = 1L, totalEpisodes = 10)
        advanceUntilIdle()

        // assert
        sut.uiState.value shouldBeEqualTo EpisodesProgressUiModel.NotStarted
    }

    private fun createSut() = EpisodesProgressViewModel(
        sessionUseCase = sessionUseCase,
        watchedUseCase = observeWatchedTvShowUseCase
    )
}

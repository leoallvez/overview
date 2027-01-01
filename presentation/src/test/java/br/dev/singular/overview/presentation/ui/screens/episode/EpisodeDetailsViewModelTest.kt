package br.dev.singular.overview.presentation.ui.screens.episode

import androidx.lifecycle.SavedStateHandle
import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.EpisodeInput
import br.dev.singular.overview.domain.usecase.UseCaseState
import br.dev.singular.overview.domain.usecase.episode.IGetEpisodeDetailsUseCase
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.IToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.ui.navigation.Destination
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.EpisodeDetailsIntent
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodeDetailsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val getEpisodeDetailsUseCase: IGetEpisodeDetailsUseCase = mockk()
    private val sessionUseCase: IUserSessionUseCase = mockk()
    private val observeWatchedTvShowUseCase: IObserveWatchedTvShowUseCase = mockk()
    private val toggleEpisodeWatchedUseCase: IToggleEpisodeWatchedUseCase = mockk()

    private val tvId = 1L
    private val seasonNum = 1
    private val epNum = 1

    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var sut: EpisodeDetailsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { sessionUseCase.observe() } returns flowOf(null)
        savedStateHandle = SavedStateHandle(
            mapOf(
                Destination.ID_PARAM to tvId,
                Destination.SEASON_NUMBER_PARAM to seasonNum,
                Destination.EPISODE_NUMBER_PARAM to epNum,
            ),
        )
        sut = EpisodeDetailsViewModel(
            savedStateHandle,
            dispatcher,
            getEpisodeDetailsUseCase,
            sessionUseCase,
            observeWatchedTvShowUseCase,
            toggleEpisodeWatchedUseCase,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Load intent fetches season and episode details and updates uiState`() =
        runTest(dispatcher) {
            // arrange
            val episode = mockk<EpisodeDetails>(relaxed = true) {
                every { episodeName } returns "Ep Name"
                every { runtime } returns 45
                every { credits.guests } returns emptyList()
                every { credits.crew } returns emptyList()
            }

            coEvery {
                getEpisodeDetailsUseCase(EpisodeInput(tvId, seasonNum, epNum))
            } returns UseCaseState.Success(episode)

            // act
            sut.handleIntent(EpisodeDetailsIntent.Load)
            dispatcher.scheduler.advanceUntilIdle()

            // assert
            val state = sut.uiState.value
            assertTrue(state is UiState.Success)
            val data = (state as UiState.Success).data
            assertEquals("Ep Name", data?.title)
        }

    @Test
    fun `ToggleWatched intent sets loginRequired when user is null`() = runTest(dispatcher) {
        // arrange
        every { sessionUseCase.observe() } returns flowOf(null)

        val episode = mockk<EpisodeDetails>(relaxed = true) {
            every { episodeName } returns "Ep Name"
            every { runtime } returns 45
            every { credits.guests } returns emptyList()
            every { credits.crew } returns emptyList()
        }
        coEvery {
            getEpisodeDetailsUseCase(EpisodeInput(tvId, seasonNum, epNum))
        } returns UseCaseState.Success(episode)

        sut.handleIntent(EpisodeDetailsIntent.Load)
        dispatcher.scheduler.advanceUntilIdle()

        // act
        sut.handleIntent(EpisodeDetailsIntent.ToggleWatched)
        dispatcher.scheduler.advanceUntilIdle()

        // assert
        assertTrue(sut.loginRequired.value)
    }

    @Test
    fun `ToggleWatched intent toggles watched status when user is logged in`() =
        runTest(dispatcher) {
            // arrange
            val user = mockk<br.dev.singular.overview.domain.model.User>(relaxed = true)
            every { sessionUseCase.observe() } returns flowOf(user)
            coEvery { toggleEpisodeWatchedUseCase(any()) } returns mockk()

            val episode = mockk<EpisodeDetails>(relaxed = true) {
                every { episodeName } returns "Ep Name"
                every { runtime } returns 45
                every { credits.guests } returns emptyList()
                every { credits.crew } returns emptyList()
            }
            coEvery {
                getEpisodeDetailsUseCase(EpisodeInput(tvId, seasonNum, epNum))
            } returns UseCaseState.Success(episode)

            sut.handleIntent(EpisodeDetailsIntent.Load)
            dispatcher.scheduler.advanceUntilIdle()

            // act
            sut.handleIntent(EpisodeDetailsIntent.ToggleWatched)
            dispatcher.scheduler.advanceUntilIdle()

            // assert
            coVerify { toggleEpisodeWatchedUseCase(EpisodeInput(tvId, seasonNum, epNum)) }
        }
}

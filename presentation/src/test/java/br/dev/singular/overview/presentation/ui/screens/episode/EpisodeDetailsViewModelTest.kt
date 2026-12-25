package br.dev.singular.overview.presentation.ui.screens.episode

import br.dev.singular.overview.domain.model.EpisodeDetails
import br.dev.singular.overview.domain.model.EpisodeDetailsInput
import br.dev.singular.overview.domain.model.Season
import br.dev.singular.overview.domain.usecase.episode.IGetEpisodeDetailsUseCase
import br.dev.singular.overview.domain.usecase.season.IGetSeasonUseCase
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.IToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.model.EpisodeDetailsInputUiModel
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.EpisodeDetailsIntent
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.domain.usecase.UseCaseState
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
    private val getSeasonUseCase: IGetSeasonUseCase = mockk()
    private val sessionUseCase: IUserSessionUseCase = mockk()
    private val observeWatchedTvShowUseCase: IObserveWatchedTvShowUseCase = mockk()
    private val toggleEpisodeWatchedUseCase: IToggleEpisodeWatchedUseCase = mockk()

    private lateinit var viewModel: EpisodeDetailsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { sessionUseCase.observe() } returns flowOf(null)
        viewModel = EpisodeDetailsViewModel(
            dispatcher,
            getEpisodeDetailsUseCase,
            getSeasonUseCase,
            sessionUseCase,
            observeWatchedTvShowUseCase,
            toggleEpisodeWatchedUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Load intent fetches season and episode details and updates uiState`() = runTest(dispatcher) {
        // arrange
        val tvId = 1L
        val seasonNum = 1
        val epNum = 1
        val season = mockk<Season> {
            every { tvShowTitle } returns "Title"
            every { episodes } returns listOf(mockk(), mockk())
        }
        val episode = mockk<EpisodeDetails>(relaxed = true) {
            every { name } returns "Ep Name"
            every { runtime } returns 45
            every { guestStars } returns emptyList()
            every { crew } returns emptyList()
        }

        coEvery { getSeasonUseCase(tvId, seasonNum) } returns UseCaseState.Success(season)
        coEvery {
            getEpisodeDetailsUseCase(EpisodeDetailsInput(tvId, "Title", seasonNum, epNum))
        } returns UseCaseState.Success(episode)

        // act
        viewModel.handleIntent(
            EpisodeDetailsIntent.Load(
                EpisodeDetailsInputUiModel(tvId, "", seasonNum, epNum)
            )
        )
        dispatcher.scheduler.advanceUntilIdle()

        // assert
        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
        val data = (state as UiState.Success).data
        assertEquals("Ep Name", data?.title)
        assertEquals(true, data?.hasNext)
        assertEquals(false, data?.hasPrevious)
    }

    @Test
    fun `ToggleWatched intent sets loginRequired when user is null`() = runTest(dispatcher) {
        // arrange
        every { sessionUseCase.observe() } returns flowOf(null)

        // act
        viewModel.handleIntent(EpisodeDetailsIntent.ToggleWatched)
        dispatcher.scheduler.advanceUntilIdle()

        // assert
        assertTrue(viewModel.loginRequired.value)
    }

    @Test
    fun `ToggleWatched intent toggles watched status when user is logged in`() = runTest(dispatcher) {
        // arrange
        val user = mockk<br.dev.singular.overview.domain.model.User>(relaxed = true)
        every { sessionUseCase.observe() } returns flowOf(user)
        coEvery { toggleEpisodeWatchedUseCase(any(), any(), any()) } returns mockk()

        // set up initial state
        val tvId = 1L
        val seasonNum = 1
        val epNum = 1
        val season = mockk<Season>(relaxed = true) {
            every { tvShowTitle } returns "Title"
            every { episodes } returns listOf(mockk(), mockk())
        }
        val episode = mockk<EpisodeDetails>(relaxed = true) {
            every { name } returns "Ep Name"
            every { runtime } returns 45
            every { guestStars } returns emptyList()
            every { crew } returns emptyList()
        }
        coEvery { getSeasonUseCase(tvId, seasonNum) } returns UseCaseState.Success(season)
        coEvery {
            getEpisodeDetailsUseCase(EpisodeDetailsInput(tvId, "Title", seasonNum, epNum))
        } returns UseCaseState.Success(episode)

        viewModel.handleIntent(EpisodeDetailsIntent.Load(EpisodeDetailsInputUiModel(tvId, "", seasonNum, epNum)))
        dispatcher.scheduler.advanceUntilIdle()

        // act
        viewModel.handleIntent(EpisodeDetailsIntent.ToggleWatched)
        dispatcher.scheduler.advanceUntilIdle()

        // assert
        coVerify { toggleEpisodeWatchedUseCase(tvId, seasonNum, epNum) }
    }
}

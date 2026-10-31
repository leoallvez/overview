package br.dev.singular.overview.presentation.ui.screens.seasons

import br.dev.singular.overview.domain.model.Season
import br.dev.singular.overview.domain.model.User
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.usecase.FailType
import br.dev.singular.overview.domain.usecase.UseCaseState
import br.dev.singular.overview.domain.usecase.season.IGetSeasonUseCase
import br.dev.singular.overview.domain.usecase.season.IMarkSeasonWatchedUseCase
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.IToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.createEpisodeMock
import br.dev.singular.overview.presentation.createSeasonMock
import br.dev.singular.overview.presentation.createUserMock
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.screens.seasons.interaction.SeasonsIntent
import br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi.toUi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.amshove.kluent.shouldBeEqualTo
import org.amshove.kluent.shouldBeInstanceOf
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SeasonsViewModelTest {

    private val getSeasonUseCase: IGetSeasonUseCase = mockk()
    private val sessionUseCase: IUserSessionUseCase = mockk()
    private val observeWatchedTvShowUseCase: IObserveWatchedTvShowUseCase = mockk(relaxed = true)
    private val toggleEpisodeWatchedUseCase: IToggleEpisodeWatchedUseCase = mockk(relaxed = true)
    private val markSeasonWatchedUseCase: IMarkSeasonWatchedUseCase = mockk(relaxed = true)

    private val session = MutableStateFlow<User?>(createUserMock())

    private lateinit var sut: SeasonsViewModel

    @Before
    fun setup() {
        every { sessionUseCase.observe() } returns session
        sut = SeasonsViewModel(
            dispatcher = UnconfinedTestDispatcher(),
            getSeasonUseCase = getSeasonUseCase,
            sessionUseCase = sessionUseCase,
            observeWatchedTvShowUseCase = observeWatchedTvShowUseCase,
            toggleEpisodeWatchedUseCase = toggleEpisodeWatchedUseCase,
            markSeasonWatchedUseCase = markSeasonWatchedUseCase,
        )
    }

    @Test
    fun `initial uiState should be Loading`() {
        // assert
        sut.uiState.value shouldBeInstanceOf UiState.Loading::class
    }

    @Test
    fun `Load intent should update uiState to Success when useCase returns data`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1)
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)

        // act
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // assert
        sut.uiState.value shouldBeInstanceOf UiState.Success::class
        (sut.uiState.value as UiState.Success).data?.tvShowTitle shouldBeEqualTo season.toUi().tvShowTitle
        coVerify(exactly = 1) { getSeasonUseCase(tvShowId, 1) }
    }

    @Test
    fun `Load intent should update uiState to Error when useCase fails`() = runTest {
        // arrange
        val tvShowId = 67070L
        coEvery {
            getSeasonUseCase(
                tvShowId,
                1
            )
        } returns UseCaseState.Failure(FailType.NothingFound)

        // act
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // assert
        sut.uiState.value shouldBeInstanceOf UiState.Error::class
    }

    @Test
    fun `Load intent should update uiState data to null when useCase returns null`() = runTest {
        // arrange
        val tvShowId = 67070L
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(null)

        // act
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // assert
        sut.uiState.value shouldBeInstanceOf UiState.Success::class
        (sut.uiState.value as UiState.Success).data shouldBeEqualTo null
    }

    @Test
    fun `SelectSeason intent should show episodes loading then update uiState with selected season`() =
        runTest {
            // arrange
            val tvShowId = 67070L
            val season1 = createSeasonMock(seasonNumber = 1)
            val season2 = createSeasonMock(seasonNumber = 2)
            val season2Deferred = CompletableDeferred<UseCaseState<Season?>>()
            coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season1)
            coEvery { getSeasonUseCase(tvShowId, 2) } coAnswers { season2Deferred.await() }
            sut.handleIntent(SeasonsIntent.Load(tvShowId))

            // act
            sut.handleIntent(SeasonsIntent.SelectSeason(2))

            // assert
            val loadingState = (sut.uiState.value as UiState.Success).data
            loadingState?.selectedSeason shouldBeEqualTo 2
            loadingState?.isEpisodesLoading shouldBeEqualTo true

            // act
            season2Deferred.complete(UseCaseState.Success(season2))

            // assert
            val loadedState = (sut.uiState.value as UiState.Success).data
            loadedState?.selectedSeason shouldBeEqualTo season2.toUi().selectedSeason
        }

    @Test
    fun `SelectSeason intent should update uiState to Error when useCase fails`() = runTest {
        // arrange
        val tvShowId = 67070L
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(createSeasonMock(1))
        coEvery {
            getSeasonUseCase(
                tvShowId,
                2
            )
        } returns UseCaseState.Failure(FailType.NothingFound)
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // act
        sut.handleIntent(SeasonsIntent.SelectSeason(2))

        // assert
        sut.uiState.value shouldBeInstanceOf UiState.Error::class
    }

    @Test
    fun `Refresh intent should reload data for the loaded tvShowId`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(1)
        coEvery { getSeasonUseCase(tvShowId, 1) } returnsMany listOf(
            UseCaseState.Failure(FailType.NothingFound),
            UseCaseState.Success(season),
        )
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // act
        sut.handleIntent(SeasonsIntent.Refresh)

        // assert
        sut.uiState.value shouldBeInstanceOf UiState.Success::class
        (sut.uiState.value as UiState.Success).data?.tvShowTitle shouldBeEqualTo season.toUi().tvShowTitle
        coVerify(exactly = 2) { getSeasonUseCase(tvShowId, 1) }
    }

    @Test
    fun `ToggleEpisodeWatched intent should update loginRequired to true when user is not logged in`() =
        runTest {
            // arrange
            every { sessionUseCase.observe() } returns flowOf(null)

            // act
            sut.handleIntent(SeasonsIntent.ToggleEpisodeWatched(1))

            // assert
            sut.loginRequired.value shouldBeEqualTo true
        }

    @Test
    fun `MarkSeasonWatched intent should update loginRequired to true when user is not logged in`() =
        runTest {
            // arrange
            every { sessionUseCase.observe() } returns flowOf(null)

            // act
            sut.handleIntent(SeasonsIntent.MarkSeasonWatched)

            // assert
            sut.loginRequired.value shouldBeEqualTo true
        }

    @Test
    fun `DismissLoginAlert intent should update loginRequired to false`() = runTest {
        // arrange
        every { sessionUseCase.observe() } returns flowOf(null)
        sut.handleIntent(SeasonsIntent.MarkSeasonWatched)
        sut.loginRequired.value shouldBeEqualTo true

        // act
        sut.handleIntent(SeasonsIntent.DismissLoginAlert)

        // assert
        sut.loginRequired.value shouldBeEqualTo false
    }

    @Test
    fun `Load intent should apply watched episodes when user is signed in`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1)
        val watched = WatchedTvShow(
            showId = tvShowId,
            updatedAt = "2026-01-01",
            watchedEpisodesBySeason = mapOf(1 to listOf(1))
        )
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
        every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(watched)

        // act
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // assert
        val data = (sut.uiState.value as UiState.Success).data
        data?.watchedEpisodes shouldBeEqualTo listOf(1)
        data?.progressPercentage shouldBeEqualTo 1f
        data?.isAllWatched shouldBeEqualTo true
    }

    @Test
    fun `uiState should clear watched episodes when user signs out`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1)
        val watched = WatchedTvShow(
            showId = tvShowId,
            updatedAt = "2026-01-01",
            watchedEpisodesBySeason = mapOf(1 to listOf(1))
        )
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
        every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(watched)
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // act
        session.value = null

        // assert
        val data = (sut.uiState.value as UiState.Success).data
        data?.watchedEpisodes shouldBeEqualTo emptyList()
        data?.progressPercentage shouldBeEqualTo 0f
        data?.isAllWatched shouldBeEqualTo false
    }

    @Test
    fun `Load intent should not observe watched episodes when user is signed out`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1)
        session.value = null
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)

        // act
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // assert
        val data = (sut.uiState.value as UiState.Success).data
        data?.watchedEpisodes shouldBeEqualTo emptyList()
        data?.progressPercentage shouldBeEqualTo 0f
        verify(exactly = 0) { observeWatchedTvShowUseCase(any()) }
    }

    @Test
    fun `uiState should restore watched episodes when user signs back in`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1)
        val watched = WatchedTvShow(
            showId = tvShowId,
            updatedAt = "2026-01-01",
            watchedEpisodesBySeason = mapOf(1 to listOf(1))
        )
        session.value = null
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
        every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(watched)
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // act
        session.value = createUserMock()

        // assert
        val data = (sut.uiState.value as UiState.Success).data
        data?.watchedEpisodes shouldBeEqualTo listOf(1)
        data?.progressPercentage shouldBeEqualTo 1f
    }

    @Test
    fun `uiState should clear watched episodes when observing session fails`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1)
        val watched = WatchedTvShow(
            showId = tvShowId,
            updatedAt = "2026-01-01",
            watchedEpisodesBySeason = mapOf(1 to listOf(1))
        )
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
        every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(watched)
        every { sessionUseCase.observe() } returns flow {
            emit(createUserMock())
            throw IllegalStateException()
        }

        // act
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // assert
        val data = (sut.uiState.value as UiState.Success).data
        data?.watchedEpisodes shouldBeEqualTo emptyList()
        data?.progressPercentage shouldBeEqualTo 0f
    }

    @Test
    fun `ToggleEpisodeWatched intent should emit Episode watchedNotice when marking unwatched episode`() =
        runTest {
            // arrange
            val tvShowId = 67070L
            val season = createSeasonMock(seasonNumber = 2).copy(
                episodes = listOf(createEpisodeMock(1), createEpisodeMock(2), createEpisodeMock(3))
            )
            val watched = WatchedTvShow(
                showId = tvShowId,
                updatedAt = "2026-01-01",
                watchedEpisodesBySeason = mapOf(2 to listOf(1))
            )
            coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
            every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(watched)
            sut.handleIntent(SeasonsIntent.Load(tvShowId))

            // act
            sut.handleIntent(SeasonsIntent.ToggleEpisodeWatched(2))

            // assert
            sut.watchedNotice.value shouldBeEqualTo SeasonsWatchedNotice.EpisodeItem(
                episodeNumber = 2,
                watchedCount = 2,
                totalCount = 3,
                seasonNumber = 2
            )
        }

    @Test
    fun `ToggleEpisodeWatched intent should not emit watchedNotice when unmarking watched episode`() =
        runTest {
            // arrange
            val tvShowId = 67070L
            val season = createSeasonMock(seasonNumber = 1)
            val watched = WatchedTvShow(
                showId = tvShowId,
                updatedAt = "2026-01-01",
                watchedEpisodesBySeason = mapOf(1 to listOf(1))
            )
            coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
            every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(watched)
            sut.handleIntent(SeasonsIntent.Load(tvShowId))

            // act
            sut.handleIntent(SeasonsIntent.ToggleEpisodeWatched(1))

            // assert
            sut.watchedNotice.value shouldBeEqualTo null
        }

    @Test
    fun `MarkSeasonWatched intent should emit Season watchedNotice when marking season`() =
        runTest {
            // arrange
            val tvShowId = 67070L
            val season = createSeasonMock(seasonNumber = 1).copy(
                episodes = listOf(createEpisodeMock(1), createEpisodeMock(2))
            )
            coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
            every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(null)
            sut.handleIntent(SeasonsIntent.Load(tvShowId))

            // act
            sut.handleIntent(SeasonsIntent.MarkSeasonWatched)

            // assert
            sut.watchedNotice.value shouldBeEqualTo SeasonsWatchedNotice.Season(
                seasonNumber = 1,
                totalCount = 2
            )
        }

    @Test
    fun `MarkSeasonWatched intent should not emit watchedNotice when unmarking fully watched season`() =
        runTest {
            // arrange
            val tvShowId = 67070L
            val season = createSeasonMock(seasonNumber = 1)
            val watched = WatchedTvShow(
                showId = tvShowId,
                updatedAt = "2026-01-01",
                watchedEpisodesBySeason = mapOf(1 to listOf(1))
            )
            coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
            every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(watched)
            sut.handleIntent(SeasonsIntent.Load(tvShowId))

            // act
            sut.handleIntent(SeasonsIntent.MarkSeasonWatched)

            // assert
            sut.watchedNotice.value shouldBeEqualTo null
        }

    @Test
    fun `MarkSeasonWatched intent should do nothing when season has no episodes`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1).copy(episodes = emptyList())
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
        every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(null)
        sut.handleIntent(SeasonsIntent.Load(tvShowId))

        // act
        sut.handleIntent(SeasonsIntent.MarkSeasonWatched)

        // assert
        coVerify(exactly = 0) { markSeasonWatchedUseCase(any(), any(), any()) }
        sut.watchedNotice.value shouldBeEqualTo null
    }

    @Test
    fun `DismissWatchedNotice intent should reset watchedNotice to null`() = runTest {
        // arrange
        val tvShowId = 67070L
        val season = createSeasonMock(seasonNumber = 1)
        coEvery { getSeasonUseCase(tvShowId, 1) } returns UseCaseState.Success(season)
        every { observeWatchedTvShowUseCase(tvShowId) } returns flowOf(null)
        sut.handleIntent(SeasonsIntent.Load(tvShowId))
        sut.handleIntent(SeasonsIntent.MarkSeasonWatched)

        // act
        sut.handleIntent(SeasonsIntent.DismissWatchedNotice)

        // assert
        sut.watchedNotice.value shouldBeEqualTo null
    }
}

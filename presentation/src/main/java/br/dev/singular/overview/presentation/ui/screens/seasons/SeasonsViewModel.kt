package br.dev.singular.overview.presentation.ui.screens.seasons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.dev.singular.overview.domain.model.EpisodeInput
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.usecase.season.IGetSeasonUseCase
import br.dev.singular.overview.domain.usecase.season.IMarkSeasonWatchedUseCase
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.IToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.dataOrNull
import br.dev.singular.overview.presentation.mapSuccess
import br.dev.singular.overview.presentation.model.SeasonUiModel
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.screens.seasons.interaction.SeasonsIntent
import br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi.toUi
import br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi.toUiStateNullable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SeasonsViewModel @Inject constructor(
    private val dispatcher: CoroutineDispatcher,
    private val getSeasonUseCase: IGetSeasonUseCase,
    private val sessionUseCase: IUserSessionUseCase,
    private val observeWatchedTvShowUseCase: IObserveWatchedTvShowUseCase,
    private val toggleEpisodeWatchedUseCase: IToggleEpisodeWatchedUseCase,
    private val markSeasonWatchedUseCase: IMarkSeasonWatchedUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<SeasonUiModel?>>(UiState.Loading())
    val uiState: StateFlow<UiState<SeasonUiModel?>> = _uiState.asStateFlow()

    private val _loginRequired = MutableStateFlow(false)
    val loginRequired: StateFlow<Boolean> = _loginRequired.asStateFlow()

    private val _watchedNotice = MutableStateFlow<SeasonsWatchedNotice?>(null)
    val watchedNotice: StateFlow<SeasonsWatchedNotice?> = _watchedNotice.asStateFlow()

    private var tvShowId: Long = 0L
    private var currentWatched: WatchedTvShow? = null
    private var observeJob: Job? = null

    fun handleIntent(intent: SeasonsIntent) {
        viewModelScope.launch(dispatcher) {
            when (intent) {
                is SeasonsIntent.Load -> onLoad(intent.tvShowId)
                is SeasonsIntent.SelectSeason -> onSelectSeason(intent.seasonNumber)
                is SeasonsIntent.Refresh -> onLoad(tvShowId)
                is SeasonsIntent.ToggleEpisodeWatched -> onToggleEpisodeWatched(intent.episodeNumber)
                is SeasonsIntent.MarkSeasonWatched -> onMarkSeasonWatched()
                is SeasonsIntent.DismissLoginAlert -> _loginRequired.update { false }
                is SeasonsIntent.DismissWatchedNotice -> _watchedNotice.update { null }
            }
        }
    }

    private suspend fun onToggleEpisodeWatched(episodeNumber: Int) {
        val user = sessionUseCase.observe().first()
        if (user == null) {
            _loginRequired.update { true }
            return
        }

        val state = uiState.value.dataOrNull ?: return
        val wasWatched = state.watchedEpisodes.contains(episodeNumber)
        toggleEpisodeWatchedUseCase(
            EpisodeInput(
                tvShowId = tvShowId,
                seasonNumber = state.selectedSeason,
                episodeNumber = episodeNumber
            )
        )
        notifyEpisodeWatched(state, episodeNumber, wasWatched)
    }

    private suspend fun onMarkSeasonWatched() {
        val user = sessionUseCase.observe().first()
        if (user == null) {
            _loginRequired.update { true }
            return
        }

        val state = uiState.value.dataOrNull ?: return
        if (state.episodes.isEmpty()) return

        val episodes = state.episodes.map { it.number }
        markSeasonWatchedUseCase(tvShowId, state.selectedSeason, episodes)
        notifySeasonWatched(state)
    }

    private fun notifyEpisodeWatched(
        state: SeasonUiModel,
        episodeNumber: Int,
        wasWatched: Boolean
    ) {
        if (wasWatched) return

        _watchedNotice.update {
            SeasonsWatchedNotice.EpisodeItem(
                episodeNumber = episodeNumber,
                watchedCount = state.watchedEpisodes.size + 1,
                totalCount = state.episodes.size,
                seasonNumber = state.selectedSeason
            )
        }
    }

    private fun notifySeasonWatched(state: SeasonUiModel) {
        if (state.isAllWatched) return

        _watchedNotice.update {
            SeasonsWatchedNotice.Season(
                seasonNumber = state.selectedSeason,
                totalCount = state.episodes.size
            )
        }
    }

    private suspend fun onLoad(id: Long) {
        if (tvShowId != id) {
            currentWatched = null
        }
        tvShowId = id
        _uiState.update { UiState.Loading() }
        val result = getSeasonUseCase(id, INITIAL_SEASON)
            .toUiStateNullable { it.toUi().applyWatchedState(currentWatched) }
        _uiState.update { result }
        startObservingWatched()
    }

    private suspend fun onSelectSeason(seasonNumber: Int) {
        _uiState.update { state ->
            state.mapSuccess { it?.copy(selectedSeason = seasonNumber, isEpisodesLoading = true) }
        }
        val result = getSeasonUseCase(tvShowId, seasonNumber)
            .toUiStateNullable { it.toUi().applyWatchedState(currentWatched) }
        _uiState.update { result }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun startObservingWatched() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch(dispatcher) {
            sessionUseCase.observe()
                .map { user -> user != null }
                .distinctUntilChanged()
                .flatMapLatest { isSignedIn ->
                    if (isSignedIn) {
                        observeWatchedTvShowUseCase(tvShowId)
                    } else {
                        flowOf(null)
                    }
                }
                .catch {
                    Timber.e(it)
                    emit(null)
                }
                .collect(::onWatchedDataChanged)
        }
    }

    private fun onWatchedDataChanged(watched: WatchedTvShow?) {
        currentWatched = watched
        _uiState.update { state ->
            state.mapSuccess { uiModel ->
                uiModel?.applyWatchedState(watched)
            }
        }
    }

    private fun SeasonUiModel.applyWatchedState(watched: WatchedTvShow?): SeasonUiModel {
        val watchedInSeason = watched?.geEpisodes(selectedSeason) ?: emptyList()
        val progress = calculateProgressPercentage(
            watchedCount = watchedInSeason.size,
            totalCount = episodes.size
        )

        return copy(
            watchedEpisodes = watchedInSeason.toImmutableList(),
            progressPercentage = progress
        )
    }

    private fun calculateProgressPercentage(watchedCount: Int, totalCount: Int): Float {
        if (totalCount <= 0) return 0f
        return (watchedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    }

    private companion object {
        const val INITIAL_SEASON = 1
    }
}

package br.dev.singular.overview.presentation.ui.screens.episode

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.usecase.episode.IGetEpisodeDetailsUseCase
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.IToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.dataOrNull
import br.dev.singular.overview.presentation.model.EpisodeDetailsUiModel
import br.dev.singular.overview.presentation.model.EpisodeInputUiModel
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.navigation.Destination
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.EpisodeDetailsIntent
import br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi.isEpisodeWatched
import br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi.toUi
import br.dev.singular.overview.presentation.ui.utils.mappers.domainToUi.toUiStateNullable
import br.dev.singular.overview.presentation.ui.utils.mappers.uiToDomain.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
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
class EpisodeDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val dispatcher: CoroutineDispatcher,
    private val getEpisodeDetailsUseCase: IGetEpisodeDetailsUseCase,
    private val sessionUseCase: IUserSessionUseCase,
    private val observeWatchedTvShowUseCase: IObserveWatchedTvShowUseCase,
    private val toggleEpisodeWatchedUseCase: IToggleEpisodeWatchedUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<EpisodeDetailsUiModel?>>(UiState.Loading())
    val uiState: StateFlow<UiState<EpisodeDetailsUiModel?>> = _uiState.asStateFlow()

    private val _loginRequired = MutableStateFlow(value = false)
    val loginRequired: StateFlow<Boolean> = _loginRequired.asStateFlow()

    private val _watchedNotice = MutableStateFlow<SeasonsWatchedNotice?>(null)
    val watchedNotice: StateFlow<SeasonsWatchedNotice?> = _watchedNotice.asStateFlow()

    private val input: EpisodeInputUiModel by lazy {
        EpisodeInputUiModel(
            tvShowId = savedStateHandle.get<Long>(Destination.ID_PARAM) ?: 0L,
            seasonNumber = savedStateHandle.get<Int>(Destination.SEASON_NUMBER_PARAM) ?: 0,
            episodeNumber = savedStateHandle.get<Int>(Destination.EPISODE_NUMBER_PARAM) ?: 0,
        )
    }

    private var currentWatched: WatchedTvShow? = null

    private var observeJob: Job? = null

    fun handleIntent(intent: EpisodeDetailsIntent) {
        viewModelScope.launch(dispatcher) {
            when (intent) {
                is EpisodeDetailsIntent.Load -> onLoad()
                is EpisodeDetailsIntent.Refresh -> onLoad()
                is EpisodeDetailsIntent.ToggleWatched -> onToggleWatched()
                is EpisodeDetailsIntent.DismissLoginAlert -> _loginRequired.update { false }
                is EpisodeDetailsIntent.DismissWatchedNotice -> _watchedNotice.update { null }
            }
        }
    }

    private suspend fun onLoad() {
        _uiState.update { UiState.Loading() }

        val domainInput = input.toDomain()
        val result = getEpisodeDetailsUseCase(domainInput).toUiStateNullable { episode ->
            episode.toUi(watchedTvShow = currentWatched, input = input)
        }
        _uiState.update { result }
        startObservingWatched()
    }

    private suspend fun onToggleWatched() {
        val user = sessionUseCase.observe().first()
        if (user == null) {
            _loginRequired.update { true }
            return
        }

        val state = uiState.value.dataOrNull ?: return
        val wasWatched = state.isWatched
        toggleEpisodeWatchedUseCase(input.toDomain())

        if (!wasWatched) {
            _watchedNotice.update {
                val watchedCount = currentWatched?.geEpisodes(input.seasonNumber)?.size ?: 0
                SeasonsWatchedNotice.EpisodeDetails(
                    episodeNumber = input.episodeNumber,
                    watchedCount = watchedCount + 1,
                    seasonNumber = input.seasonNumber,
                )
            }
        }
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
                        observeWatchedTvShowUseCase(input.tvShowId)
                    } else {
                        flowOf(null)
                    }
                }
                .catch {
                    Timber.e(it)
                    emit(null)
                }
                .collect { watched ->
                    currentWatched = watched
                    _uiState.update { state ->
                        val data = state.dataOrNull ?: return@update state
                        val isWatched = watched.isEpisodeWatched(input)
                        UiState.Success(data.copy(isWatched = isWatched))
                    }
                }
        }
    }

}

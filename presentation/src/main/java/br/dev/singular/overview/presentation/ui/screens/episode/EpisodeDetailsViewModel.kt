package br.dev.singular.overview.presentation.ui.screens.episode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.usecase.episode.IGetEpisodeDetailsUseCase
import br.dev.singular.overview.domain.usecase.season.IGetSeasonUseCase
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.season.IToggleEpisodeWatchedUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.UiState
import br.dev.singular.overview.presentation.dataOrNull
import br.dev.singular.overview.presentation.model.EpisodeDetailsInputUiModel
import br.dev.singular.overview.presentation.model.EpisodeDetailsUiModel
import br.dev.singular.overview.presentation.model.SeasonsWatchedNotice
import br.dev.singular.overview.presentation.ui.screens.episode.interaction.EpisodeDetailsIntent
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
    private val dispatcher: CoroutineDispatcher,
    private val getEpisodeDetailsUseCase: IGetEpisodeDetailsUseCase,
    private val getSeasonUseCase: IGetSeasonUseCase,
    private val sessionUseCase: IUserSessionUseCase,
    private val observeWatchedTvShowUseCase: IObserveWatchedTvShowUseCase,
    private val toggleEpisodeWatchedUseCase: IToggleEpisodeWatchedUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<EpisodeDetailsUiModel?>>(UiState.Loading())
    val uiState: StateFlow<UiState<EpisodeDetailsUiModel?>> = _uiState.asStateFlow()

    private val _loginRequired = MutableStateFlow(false)
    val loginRequired: StateFlow<Boolean> = _loginRequired.asStateFlow()

    private val _watchedNotice = MutableStateFlow<SeasonsWatchedNotice?>(null)
    val watchedNotice: StateFlow<SeasonsWatchedNotice?> = _watchedNotice.asStateFlow()

    private var tvShowId: Long = 0L
    private var tvShowTitle: String = ""
    private var seasonNumber: Int = 0
    private var episodeNumber: Int = 0
    private var totalEpisodesInSeason: Int = 0

    private var currentWatched: WatchedTvShow? = null
    private var observeJob: Job? = null

    fun handleIntent(intent: EpisodeDetailsIntent) {
        viewModelScope.launch(dispatcher) {
            when (intent) {
                is EpisodeDetailsIntent.Load -> onLoad(intent.input)
                is EpisodeDetailsIntent.Refresh -> onLoad(
                    EpisodeDetailsInputUiModel(
                        tvShowId = tvShowId,
                        tvShowTitle = tvShowTitle,
                        seasonNumber = seasonNumber,
                        episodeNumber = episodeNumber,
                    )
                )
                is EpisodeDetailsIntent.ToggleWatched -> onToggleWatched()
                is EpisodeDetailsIntent.NextEpisode -> onNavigateEpisode(1)
                is EpisodeDetailsIntent.PreviousEpisode -> onNavigateEpisode(-1)
                is EpisodeDetailsIntent.DismissLoginAlert -> _loginRequired.update { false }
                is EpisodeDetailsIntent.DismissWatchedNotice -> _watchedNotice.update { null }
            }
        }
    }

    private suspend fun onLoad(input: EpisodeDetailsInputUiModel) {
        if (tvShowId != input.tvShowId) {
            currentWatched = null
        }
        tvShowId = input.tvShowId
        seasonNumber = input.seasonNumber
        episodeNumber = input.episodeNumber

        _uiState.update { UiState.Loading() }

        // Fetch Season to know total episodes for Previous/Next logic
        val seasonState = getSeasonUseCase(tvShowId, seasonNumber)
        val season = (seasonState as? br.dev.singular.overview.domain.usecase.UseCaseState.Success)?.data
        totalEpisodesInSeason = season?.episodes?.size ?: 0
        tvShowTitle = input.tvShowTitle.ifEmpty { season?.tvShowTitle ?: "" }

        val domainInput = input.copy(tvShowTitle = tvShowTitle).toDomain()

        val result = getEpisodeDetailsUseCase(domainInput).toUiStateNullable { episode ->
            val isWatched = currentWatched?.geEpisodes(seasonNumber)?.contains(episodeNumber) == true
            episode.toUi(
                isWatched = isWatched,
                hasPrevious = episodeNumber > 1,
                hasNext = episodeNumber < totalEpisodesInSeason
            )
        }
        _uiState.update { result }
        startObservingWatched()
    }

    private suspend fun onNavigateEpisode(offset: Int) {
        val newEpisode = episodeNumber + offset
        if (newEpisode in 1..totalEpisodesInSeason) {
            onLoad(
                EpisodeDetailsInputUiModel(
                    tvShowId = tvShowId,
                    tvShowTitle = tvShowTitle,
                    seasonNumber = seasonNumber,
                    episodeNumber = newEpisode,
                )
            )
        }
    }

    private suspend fun onToggleWatched() {
        val user = sessionUseCase.observe().first()
        if (user == null) {
            _loginRequired.update { true }
            return
        }

        val state = uiState.value.dataOrNull ?: return
        val wasWatched = state.isWatched
        toggleEpisodeWatchedUseCase(tvShowId, seasonNumber, episodeNumber)

        if (!wasWatched) {
            _watchedNotice.update {
                val watchedCount = currentWatched?.geEpisodes(seasonNumber)?.size ?: 0
                SeasonsWatchedNotice.Episode(
                    episodeNumber = episodeNumber,
                    watchedCount = watchedCount + 1,
                    totalCount = totalEpisodesInSeason,
                    seasonNumber = seasonNumber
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
                        observeWatchedTvShowUseCase(tvShowId)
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
                        val isWatched = watched?.geEpisodes(seasonNumber)?.contains(episodeNumber) == true
                        UiState.Success(data.copy(isWatched = isWatched))
                    }
                }
        }
    }
}

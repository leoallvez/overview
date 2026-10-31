package br.dev.singular.overview.presentation.ui.components.episodes.host

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.usecase.season.IObserveWatchedTvShowUseCase
import br.dev.singular.overview.domain.usecase.user.IUserSessionUseCase
import br.dev.singular.overview.presentation.model.EpisodesProgressUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import timber.log.Timber
import javax.inject.Inject

interface IEpisodesProgressViewModel {
    val uiState: StateFlow<EpisodesProgressUiModel>
    fun load(showId: Long, totalEpisodes: Int)
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EpisodesProgressViewModel @Inject constructor(
    sessionUseCase: IUserSessionUseCase,
    watchedUseCase: IObserveWatchedTvShowUseCase,
) : ViewModel(), IEpisodesProgressViewModel {

    private data class LoadParams(val showId: Long, val totalEpisodes: Int)

    private val loadParams = MutableStateFlow<LoadParams?>(null)

    private val isSignedInFlow = sessionUseCase.observe()
        .map { user -> user != null }
        .catch {
            Timber.e(it)
            emit(false)
        }
        .distinctUntilChanged()

    override val uiState: StateFlow<EpisodesProgressUiModel> = combine(
        isSignedInFlow,
        loadParams
    ) { isSignedIn, params ->
        isSignedIn to params
    }.flatMapLatest { (isSignedIn, params) ->

        if (!isSignedIn) {
            return@flatMapLatest flowOf(EpisodesProgressUiModel.SignedOut)
        }

        if (params == null || params.showId <= 0L) {
            return@flatMapLatest flowOf(EpisodesProgressUiModel.Loading)
        }

        watchedUseCase(params.showId)
            .map { watched -> calculateUiState(watchedTvShow = watched, params.totalEpisodes) }
            .catch {
                Timber.e(it)
                emit(EpisodesProgressUiModel.SignedOut)
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = EpisodesProgressUiModel.Loading
    )

    override fun load(showId: Long, totalEpisodes: Int) {
        val newParams = LoadParams(showId, totalEpisodes)
        if (loadParams.value != newParams) {
            loadParams.update { newParams }
        }
    }

    private fun calculateUiState(
        watchedTvShow: WatchedTvShow?,
        totalEpisodes: Int
    ): EpisodesProgressUiModel {

        if (watchedTvShow == null) return EpisodesProgressUiModel.NotStarted

        val totalWatchedCount = watchedTvShow.watchedEpisodesBySeason.values.sumOf { episodes ->
            episodes.distinct().size
        }

        if (totalWatchedCount <= 0 || totalEpisodes <= 0) {
            return EpisodesProgressUiModel.NotStarted
        }

        if (totalWatchedCount >= totalEpisodes) {
            return EpisodesProgressUiModel.Completed
        }

        val progress = (totalWatchedCount.toFloat() / totalEpisodes.toFloat()).coerceIn(0f, 1f)
        return EpisodesProgressUiModel.InProgress(progress = progress)
    }
}

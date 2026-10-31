package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.EpisodeInput
import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.repository.ObserveByParam
import br.dev.singular.overview.domain.repository.Update
import kotlinx.coroutines.flow.first

interface IToggleEpisodeWatchedUseCase {
    suspend operator fun invoke(input: EpisodeInput)
}

class ToggleEpisodeWatchedUseCase(
    private val observer: ObserveByParam<WatchedTvShow?, Long>,
    private val updater: Update<WatchedTvShow>
) : IToggleEpisodeWatchedUseCase {

    override suspend fun invoke(input: EpisodeInput) {
        val current = getCurrentOrDefault(input.tvShowId)
        val updated = toggleEpisode(current, input)
        updater.update(updated)
    }

    private suspend fun getCurrentOrDefault(showId: Long): WatchedTvShow {
        return observer.observeByParam(showId).first() ?: WatchedTvShow(
            showId = showId,
            updatedAt = System.currentTimeMillis().toString(),
            watchedEpisodesBySeason = emptyMap()
        )
    }

    private fun toggleEpisode(
        current: WatchedTvShow,
        input: EpisodeInput
    ): WatchedTvShow {
        val currentEpisodes = current.watchedEpisodesBySeason[input.seasonNumber] ?: emptyList()
        val updatedEpisodes = if (currentEpisodes.contains(input.episodeNumber)) {
            currentEpisodes - input.episodeNumber
        } else {
            currentEpisodes + input.episodeNumber
        }

        val updatedMap = current.watchedEpisodesBySeason + (input.seasonNumber to updatedEpisodes)

        return current.copy(
            updatedAt = System.currentTimeMillis().toString(),
            watchedEpisodesBySeason = updatedMap
        )
    }
}

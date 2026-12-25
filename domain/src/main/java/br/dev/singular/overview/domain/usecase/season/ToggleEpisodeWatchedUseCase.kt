package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.repository.ObserveByParam
import br.dev.singular.overview.domain.repository.Update
import kotlinx.coroutines.flow.first

interface IToggleEpisodeWatchedUseCase {
    suspend operator fun invoke(showId: Long, seasonNumber: Int, episodeNumber: Int)
}

class ToggleEpisodeWatchedUseCase(
    private val observer: ObserveByParam<WatchedTvShow?, Long>,
    private val updater: Update<WatchedTvShow>
) : IToggleEpisodeWatchedUseCase {

    override suspend fun invoke(showId: Long, seasonNumber: Int, episodeNumber: Int) {
        val current = getCurrentOrDefault(showId)
        val updated = toggleEpisode(current, seasonNumber, episodeNumber)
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
        seasonNumber: Int,
        episodeNumber: Int
    ): WatchedTvShow {
        val currentEpisodes = current.watchedEpisodesBySeason[seasonNumber] ?: emptyList()
        val updatedEpisodes = if (currentEpisodes.contains(episodeNumber)) {
            currentEpisodes - episodeNumber
        } else {
            currentEpisodes + episodeNumber
        }

        val updatedMap = current.watchedEpisodesBySeason + (seasonNumber to updatedEpisodes)

        return current.copy(
            updatedAt = System.currentTimeMillis().toString(),
            watchedEpisodesBySeason = updatedMap
        )
    }
}

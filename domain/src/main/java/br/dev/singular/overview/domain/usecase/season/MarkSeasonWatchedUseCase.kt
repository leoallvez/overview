package br.dev.singular.overview.domain.usecase.season

import br.dev.singular.overview.domain.model.WatchedTvShow
import br.dev.singular.overview.domain.repository.ObserveByParam
import br.dev.singular.overview.domain.repository.Update
import kotlinx.coroutines.flow.first

interface IMarkSeasonWatchedUseCase {
    suspend operator fun invoke(showId: Long, seasonNumber: Int, episodeNumbers: List<Int>)
}

class MarkSeasonWatchedUseCase(
    private val observer: ObserveByParam<WatchedTvShow?, Long>,
    private val updater: Update<WatchedTvShow>
) : IMarkSeasonWatchedUseCase {

    override suspend fun invoke(showId: Long, seasonNumber: Int, episodeNumbers: List<Int>) {
        val current = getCurrentOrDefault(showId)
        val updated = markSeasonEpisodes(current, seasonNumber, episodeNumbers)
        updater.update(updated)
    }

    private suspend fun getCurrentOrDefault(showId: Long): WatchedTvShow {
        return observer.observeByParam(showId).first() ?: WatchedTvShow(
            showId = showId,
            updatedAt = System.currentTimeMillis().toString(),
            watchedEpisodesBySeason = emptyMap()
        )
    }

    private fun markSeasonEpisodes(
        current: WatchedTvShow,
        seasonNumber: Int,
        episodeNumbers: List<Int>
    ): WatchedTvShow {
        if (episodeNumbers.isEmpty()) return current

        val currentEpisodes = current.watchedEpisodesBySeason[seasonNumber] ?: emptyList()
        val isAllWatched = currentEpisodes.containsAll(episodeNumbers)

        val updatedEpisodes = if (isAllWatched) {
            currentEpisodes - episodeNumbers.toSet()
        } else {
            (currentEpisodes + episodeNumbers).distinct()
        }

        val updatedMap = current.watchedEpisodesBySeason + (seasonNumber to updatedEpisodes)

        return current.copy(
            updatedAt = System.currentTimeMillis().toString(),
            watchedEpisodesBySeason = updatedMap
        )
    }
}

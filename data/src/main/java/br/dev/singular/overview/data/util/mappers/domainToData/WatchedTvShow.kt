package br.dev.singular.overview.data.util.mappers.domainToData

import br.dev.singular.overview.data.model.WatchedTvShowData
import br.dev.singular.overview.domain.model.WatchedTvShow

internal fun WatchedTvShow.toData() = WatchedTvShowData(
    showId = showId,
    updatedAt = updatedAt,
    watchedEpisodesBySeason = watchedEpisodesBySeason
)

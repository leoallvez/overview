package br.dev.singular.overview.data.util.mappers.dataToDomain

import br.dev.singular.overview.data.model.WatchedTvShowData
import br.dev.singular.overview.domain.model.WatchedTvShow

internal fun WatchedTvShowData.toDomain() = WatchedTvShow(
    showId = showId,
    updatedAt = updatedAt,
    watchedEpisodesBySeason = watchedEpisodesBySeason
)
